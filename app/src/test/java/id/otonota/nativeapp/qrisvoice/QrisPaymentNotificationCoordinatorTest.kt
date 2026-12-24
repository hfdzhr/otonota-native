package id.otonota.nativeapp.qrisvoice

import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisNotificationDiagnosticResult
import id.otonota.nativeapp.domain.QrisNotificationIgnoreReason
import id.otonota.nativeapp.domain.QrisVoiceSettings
import id.otonota.nativeapp.store.QrisVoiceStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QrisPaymentNotificationCoordinatorTest {

    @Test
    fun `valid bale merchant payment notification speaks Indonesian amount when enabled`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
            )

            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Anda menerima pembayaran sebesar Rp 55.000",
                ),
            )
            speechEngine.completeAll()

            assertEquals(
                listOf("Pembayaran QRIS masuk, lima puluh lima ribu rupiah"),
                speechEngine.spokenTexts,
            )
        }

    @Test
    fun `disabled feature ignores valid bale merchant payment notification`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = false)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
            )

            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Anda menerima pembayaran Rp 55.000",
                ),
            )
            speechEngine.completeAll()

            assertEquals(emptyList<String>(), speechEngine.spokenTexts)
        }

    @Test
    fun `non bale merchant packages ongoing and group summary notifications are ignored`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
            )

            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.whatsapp",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 55.000",
                ),
            )
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 25.000",
                    isOngoing = true,
                ),
            )
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 35.000",
                    isGroupSummary = true,
                ),
            )
            speechEngine.completeAll()

            assertEquals(emptyList<String>(), speechEngine.spokenTexts)
        }

    @Test
    fun `promo settlement failed and general info notifications are ignored`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
            )

            val nonPayments = listOf(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Promo Spesial QRIS",
                    text = "Dapatkan cashback Rp 50.000 hari ini",
                ),
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pencairan Dana Berhasil",
                    text = "Dana sebesar Rp 500.000 telah dicairkan ke rekening",
                ),
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Settlement QRIS Sukses",
                    text = "Total Rp 1.250.000 masuk ke rekening",
                ),
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Gagal",
                    text = "Transaksi Rp 75.000 dibatalkan pelanggan",
                ),
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Info Saldo Merchant",
                    text = "Saldo Anda saat ini Rp 2.000.000",
                ),
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Transaksi tanpa nominal valid",
                ),
            )

            nonPayments.forEach { coordinator.onNotification(it) }
            speechEngine.completeAll()

            assertEquals(emptyList<String>(), speechEngine.spokenTexts)
        }

    @Test
    fun `payment details in bigText or accompanied by balance info are accepted`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
            )

            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Dana Masuk QRIS",
                    text = "Lihat rincian transaksi",
                    bigText = "Anda menerima pembayaran sebesar Rp 15.000. Saldo Anda kini Rp 500.000",
                ),
            )
            speechEngine.completeAll()

            assertEquals(
                listOf("Pembayaran QRIS masuk, lima belas ribu rupiah"),
                speechEngine.spokenTexts,
            )
        }

    @Test
    fun `rupiah parser handles dot comma separators and decimal cents without multiplying`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
            )

            val cases = listOf(
                "Pembayaran QRIS masuk Rp 55.000,00.",
                "Pembayaran QRIS masuk Rp55.000,-",
                "Pembayaran QRIS masuk Rp 55,000",
                "Pembayaran QRIS masuk Rp 55,000.00",
                "Pembayaran QRIS masuk IDR 1.250.000,00",
                "Pembayaran QRIS masuk Rp. 1,250,000.50",
                "Pembayaran QRIS masuk Rp 500,00",
                "Pembayaran QRIS masuk Rp 0,00",
            )

            cases.forEachIndexed { index, body ->
                coordinator.onNotification(
                    IncomingNotificationEvent(
                        packageName = "com.btnto.merchant",
                        title = "Notifikasi #$index",
                        text = body,
                    ),
                )
            }
            speechEngine.completeAll()

            assertEquals(
                listOf(
                    "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                    "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                    "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                    "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                    "Pembayaran QRIS masuk, satu juta dua ratus lima puluh ribu rupiah",
                    "Pembayaran QRIS masuk, satu juta dua ratus lima puluh ribu rupiah",
                    "Pembayaran QRIS masuk, lima ratus rupiah",
                ),
                speechEngine.spokenTexts,
            )
        }

    @Test
    fun `identical notification within deduplication window is spoken once and allowed after window`() =
        runTest(UnconfinedTestDispatcher()) {
            var currentTime = 1_000L
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
                nowMillis = { currentTime },
            )
            val duplicateEvent = IncomingNotificationEvent(
                packageName = "com.btnto.merchant",
                title = "Pembayaran QRIS Masuk",
                text = "Anda menerima pembayaran sebesar Rp 35.000",
            )

            coordinator.onNotification(duplicateEvent)
            currentTime = 9_500L
            coordinator.onNotification(duplicateEvent)
            currentTime = 11_000L
            coordinator.onNotification(duplicateEvent)
            speechEngine.completeAll()

            assertEquals(
                listOf(
                    "Pembayaran QRIS masuk, tiga puluh lima ribu rupiah",
                    "Pembayaran QRIS masuk, tiga puluh lima ribu rupiah",
                ),
                speechEngine.spokenTexts,
            )
        }

    @Test
    fun `back to back distinct payments hold wake lock until queue finishes and speak without overlap`() =
        runTest(UnconfinedTestDispatcher()) {
            var currentTime = 1_000L
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
                nowMillis = { currentTime },
            )

            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 55.000 dari Andi",
                ),
            )
            currentTime = 1_500L
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 55.000 dari Budi",
                ),
            )

            assertEquals(true, speechEngine.wakeLockHeld)
            assertEquals(
                listOf("Pembayaran QRIS masuk, lima puluh lima ribu rupiah"),
                speechEngine.spokenTexts,
            )

            speechEngine.completeNext()

            assertEquals(true, speechEngine.wakeLockHeld)
            assertEquals(
                listOf(
                    "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                    "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
                ),
                speechEngine.spokenTexts,
            )
            speechEngine.completeNext()
            assertEquals(false, speechEngine.overlapped)
            assertEquals(false, speechEngine.wakeLockHeld)
        }

    @Test
    fun `incoming payment boosts and restores volume when auto boost is enabled`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = FakeQrisVoiceStore(enabled = true, autoBoostVolume = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(
                    speechEngine = speechEngine,
                    shouldBoostVolume = { store.settings.first().autoBoostVolume },
                    scope = backgroundScope,
                ),
            )

            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 55.000",
                ),
            )

            assertEquals(listOf("boost", "speak:Pembayaran QRIS masuk, lima puluh lima ribu rupiah"), speechEngine.events)

            speechEngine.completeNext()

            assertEquals(
                listOf("boost", "speak:Pembayaran QRIS masuk, lima puluh lima ribu rupiah", "restore"),
                speechEngine.events,
            )
        }

    @Test
    fun `records spoken and ignored diagnostics for bale merchant when enabled and skips others`() =
        runTest(UnconfinedTestDispatcher()) {
            var currentTime = 1_000L
            val store = FakeQrisVoiceStore(enabled = true)
            val speechEngine = FakeVoiceSpeechEngine()
            val coordinator = QrisPaymentNotificationCoordinator(
                qrisVoiceStore = store,
                announcer = QueuedQrisVoiceAnnouncer(speechEngine, backgroundScope),
                nowMillis = { currentTime },
            )

            // Non-bale package must not be recorded
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.whatsapp",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 10.000",
                ),
            )
            // Disabled state must not be recorded
            store.setEnabled(false)
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Pembayaran diterima Rp 10.000",
                ),
            )
            store.setEnabled(true)

            // Enabled bale merchant events covering spoken and each ignore reason
            currentTime = 2_000L
            val valid = IncomingNotificationEvent(
                packageName = "com.btnto.merchant",
                title = "Pembayaran QRIS Masuk",
                text = "Anda menerima pembayaran sebesar Rp 1.000",
            )
            coordinator.onNotification(valid)

            currentTime = 3_000L
            coordinator.onNotification(valid) // duplicate

            currentTime = 4_000L
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Promo QRIS",
                    text = "Dapatkan cashback Rp 5.000",
                ),
            )

            currentTime = 5_000L
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Info Saldo",
                    text = "Saldo Anda Rp 500.000",
                ),
            )

            currentTime = 6_000L
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Pembayaran QRIS Masuk",
                    text = "Nominal belum tertera",
                ),
            )

            currentTime = 7_000L
            coordinator.onNotification(
                IncomingNotificationEvent(
                    packageName = "com.btnto.merchant",
                    title = "Ringkasan",
                    text = "2 transaksi masuk Rp 20.000",
                    isGroupSummary = true,
                ),
            )

            speechEngine.completeAll()

            assertEquals(5, store.diagnostics.value.size)
            assertEquals(
                listOf(
                    QrisNotificationDiagnostic(
                        receivedAtMillis = 7_000L,
                        title = "Ringkasan",
                        text = "2 transaksi masuk Rp 20.000",
                        result = QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.GROUP_SUMMARY),
                    ),
                    QrisNotificationDiagnostic(
                        receivedAtMillis = 6_000L,
                        title = "Pembayaran QRIS Masuk",
                        text = "Nominal belum tertera",
                        result = QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.AMOUNT_NOT_FOUND),
                    ),
                    QrisNotificationDiagnostic(
                        receivedAtMillis = 5_000L,
                        title = "Info Saldo",
                        text = "Saldo Anda Rp 500.000",
                        result = QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.NOT_INCOMING_PAYMENT),
                    ),
                    QrisNotificationDiagnostic(
                        receivedAtMillis = 4_000L,
                        title = "Promo QRIS",
                        text = "Dapatkan cashback Rp 5.000",
                        result = QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.EXCLUDED_KEYWORD),
                    ),
                    QrisNotificationDiagnostic(
                        receivedAtMillis = 3_000L,
                        title = "Pembayaran QRIS Masuk",
                        text = "Anda menerima pembayaran sebesar Rp 1.000",
                        result = QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.DUPLICATE),
                    ),
                ),
                store.diagnostics.value,
            )

            // Verify spoken entry was also recorded before being evicted by the 6th entry
            store.clearDiagnostics()
            currentTime = 20_000L
            coordinator.onNotification(valid)
            speechEngine.completeAll()

            assertEquals(
                listOf(
                    QrisNotificationDiagnostic(
                        receivedAtMillis = 20_000L,
                        title = "Pembayaran QRIS Masuk",
                        text = "Anda menerima pembayaran sebesar Rp 1.000",
                        result = QrisNotificationDiagnosticResult.Spoken(1_000L),
                    ),
                ),
                store.diagnostics.value,
            )
        }

    private class FakeQrisVoiceStore(
        enabled: Boolean,
        autoBoostVolume: Boolean = false,
    ) : QrisVoiceStore {
        val current = MutableStateFlow(QrisVoiceSettings(enabled = enabled, autoBoostVolume = autoBoostVolume))
        val diagnostics = MutableStateFlow<List<QrisNotificationDiagnostic>>(emptyList())
        override val settings = current
        override val diagnosticEntries = diagnostics

        override suspend fun setEnabled(enabled: Boolean) {
            current.value = current.value.copy(enabled = enabled)
        }

        override suspend fun setAutoBoostVolume(enabled: Boolean) {
            current.value = current.value.copy(autoBoostVolume = enabled)
        }

        override suspend fun recordDiagnostic(entry: QrisNotificationDiagnostic) {
            diagnostics.value = (listOf(entry) + diagnostics.value).take(QrisVoiceStore.MAX_DIAGNOSTIC_ENTRIES)
        }

        override suspend fun clearDiagnostics() {
            diagnostics.value = emptyList()
        }
    }

    private class FakeVoiceSpeechEngine : VoiceSpeechEngine {
        val spokenTexts = mutableListOf<String>()
        val events = mutableListOf<String>()
        var overlapped = false
        var wakeLockHeld = false
        private var speaking = false
        private val pending = ArrayDeque<CompletableDeferred<Unit>>()

        override fun requestTransientAudioFocus(): Boolean = true

        override fun abandonAudioFocus() = Unit

        override fun acquireSpeechWakeLock() {
            wakeLockHeld = true
        }

        override fun releaseSpeechWakeLock() {
            wakeLockHeld = false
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
            val gate = CompletableDeferred<Unit>()
            pending += gate
            try {
                gate.await()
            } finally {
                speaking = false
            }
        }

        fun completeNext() {
            pending.removeFirstOrNull()?.complete(Unit)
        }

        fun completeAll() {
            while (pending.isNotEmpty()) {
                pending.removeFirst().complete(Unit)
            }
        }
    }
}
