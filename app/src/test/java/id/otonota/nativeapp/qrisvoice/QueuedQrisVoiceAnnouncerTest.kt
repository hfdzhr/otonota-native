package id.otonota.nativeapp.qrisvoice

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QueuedQrisVoiceAnnouncerTest {

    @Test
    fun `repeated announcements speak sequentially without overlap and release audio focus`() = runTest(UnconfinedTestDispatcher()) {
        val engine = FakeVoiceSpeechEngine()
        val announcer = QueuedQrisVoiceAnnouncer(
            speechEngine = engine,
            scope = backgroundScope,
        )

        announcer.enqueueAmount(55_000L)
        announcer.enqueueAmount(120_000L)

        assertEquals(
            listOf("Pembayaran QRIS masuk, lima puluh lima ribu rupiah"),
            engine.spokenTexts,
        )
        assertEquals(1, engine.focusRequests)
        assertEquals(0, engine.focusAbandons)

        engine.completeNext()

        assertEquals(
            listOf(
                "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                "Pembayaran QRIS masuk, seratus dua puluh ribu rupiah",
            ),
            engine.spokenTexts,
        )
        assertEquals(2, engine.focusRequests)
        assertEquals(1, engine.focusAbandons)

        engine.completeNext()

        assertFalse(engine.overlapped)
        assertEquals(2, engine.focusAbandons)
    }

    @Test
    fun `failure on one utterance still releases audio focus and continues queue`() = runTest(UnconfinedTestDispatcher()) {
        val engine = FakeVoiceSpeechEngine(failFirst = true)
        val announcer = QueuedQrisVoiceAnnouncer(
            speechEngine = engine,
            scope = backgroundScope,
        )

        announcer.enqueueAmount(10_000L)
        announcer.enqueueAmount(25_000L)
        engine.completeNext()

        assertEquals(
            listOf(
                "Pembayaran QRIS masuk, sepuluh ribu rupiah",
                "Pembayaran QRIS masuk, dua puluh lima ribu rupiah",
            ),
            engine.spokenTexts,
        )
        assertEquals(2, engine.focusRequests)
        assertEquals(2, engine.focusAbandons)
    }

    @Test
    fun `when auto boost is enabled raises volume before speaking and restores once queue finishes`() = runTest(UnconfinedTestDispatcher()) {
        val engine = FakeVoiceSpeechEngine()
        val announcer = QueuedQrisVoiceAnnouncer(
            speechEngine = engine,
            shouldBoostVolume = { true },
            scope = backgroundScope,
        )

        announcer.enqueueAmount(55_000L)
        announcer.enqueueAmount(120_000L)

        assertEquals(
            listOf(
                "boost",
                "speak:Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
            ),
            engine.events,
        )

        engine.completeNext()

        assertEquals(
            listOf(
                "boost",
                "speak:Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                "speak:Pembayaran QRIS masuk, seratus dua puluh ribu rupiah",
            ),
            engine.events,
        )

        engine.completeNext()

        assertEquals(
            listOf(
                "boost",
                "speak:Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                "speak:Pembayaran QRIS masuk, seratus dua puluh ribu rupiah",
                "restore",
            ),
            engine.events,
        )
    }

    @Test
    fun `when auto boost is disabled leaves system volume untouched`() = runTest(UnconfinedTestDispatcher()) {
        val engine = FakeVoiceSpeechEngine()
        val announcer = QueuedQrisVoiceAnnouncer(
            speechEngine = engine,
            shouldBoostVolume = { false },
            scope = backgroundScope,
        )

        announcer.enqueueAmount(25_000L)
        engine.completeNext()

        assertEquals(
            listOf("speak:Pembayaran QRIS masuk, dua puluh lima ribu rupiah"),
            engine.events,
        )
    }

    @Test
    fun `when utterance fails with auto boost enabled volume is still restored`() = runTest(UnconfinedTestDispatcher()) {
        val engine = FakeVoiceSpeechEngine(failFirst = true)
        val announcer = QueuedQrisVoiceAnnouncer(
            speechEngine = engine,
            shouldBoostVolume = { true },
            scope = backgroundScope,
        )

        announcer.enqueueAmount(10_000L)

        assertEquals(
            listOf(
                "boost",
                "speak:Pembayaran QRIS masuk, sepuluh ribu rupiah",
                "restore",
            ),
            engine.events,
        )
    }

    private class FakeVoiceSpeechEngine(
        private var failFirst: Boolean = false,
    ) : VoiceSpeechEngine {
        val spokenTexts = mutableListOf<String>()
        val events = mutableListOf<String>()
        var focusRequests = 0
        var focusAbandons = 0
        var overlapped = false
        private var speaking = false
        private val pending = ArrayDeque<CompletableDeferred<Unit>>()

        override fun requestTransientAudioFocus(): Boolean {
            focusRequests += 1
            return true
        }

        override fun abandonAudioFocus() {
            focusAbandons += 1
        }

        override fun boostMediaVolume() {
            events += "boost"
        }

        override fun restoreMediaVolume() {
            events += "restore"
        }

        override suspend fun speak(text: String) {
            if (speaking) overlapped = true
            speaking = true
            spokenTexts += text
            events += "speak:$text"
            if (failFirst) {
                failFirst = false
                speaking = false
                throw IllegalStateException("TTS engine error")
            }
            val gate = CompletableDeferred<Unit>()
            pending += gate
            try {
                gate.await()
            } finally {
                speaking = false
            }
        }

        fun completeNext() {
            pending.removeFirst().complete(Unit)
        }
    }
}
