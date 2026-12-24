package id.otonota.nativeapp.qrisvoice

import id.otonota.nativeapp.domain.QrisVoiceAnnouncer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/**
 * Serializes QRIS voice announcements onto a single FIFO queue so back-to-back
 * test or payment calls never cut each other off.
 */
class QueuedQrisVoiceAnnouncer(
    private val speechEngine: VoiceSpeechEngine,
    scope: CoroutineScope,
) : QrisVoiceAnnouncer {

    private val queue = Channel<String>(Channel.UNLIMITED)
    private val wakeLockLock = Any()
    private var activeAnnouncements = 0

    init {
        scope.launch {
            for (text in queue) {
                try {
                    speakWithAudioFocus(text)
                } finally {
                    releaseWakeLockIfIdle()
                }
            }
        }
    }

    override fun enqueueAmount(amount: Long) {
        acquireWakeLockForAnnouncement()
        val result = queue.trySend(IndonesianNumberWords.qrisPaymentAnnouncement(amount))
        if (result.isFailure) {
            releaseWakeLockIfIdle()
        }
    }

    private fun acquireWakeLockForAnnouncement() {
        synchronized(wakeLockLock) {
            speechEngine.acquireSpeechWakeLock()
            activeAnnouncements += 1
        }
    }

    private fun releaseWakeLockIfIdle() {
        synchronized(wakeLockLock) {
            if (activeAnnouncements > 0) {
                activeAnnouncements -= 1
                if (activeAnnouncements == 0) {
                    speechEngine.releaseSpeechWakeLock()
                }
            }
        }
    }

    private suspend fun speakWithAudioFocus(text: String) {
        val focusAcquired = speechEngine.requestTransientAudioFocus()
        try {
            speechEngine.speak(text)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Keep the queue alive for subsequent announcements if one utterance fails.
        } finally {
            if (focusAcquired) {
                speechEngine.abandonAudioFocus()
            }
        }
    }
}
