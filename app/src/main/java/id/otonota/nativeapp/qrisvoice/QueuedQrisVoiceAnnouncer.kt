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
    private val shouldBoostVolume: suspend () -> Boolean = { false },
) : QrisVoiceAnnouncer {

    private val queue = Channel<String>(Channel.UNLIMITED)
    private val wakeLockLock = Any()
    private var activeAnnouncements = 0
    private var volumeBoosted = false

    init {
        scope.launch {
            for (text in queue) {
                try {
                    ensureVolumeBoostedIfEnabled()
                    speakWithAudioFocus(text)
                } finally {
                    if (releaseWakeLockIfIdle()) {
                        restoreVolumeIfBoosted()
                    }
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

    private suspend fun ensureVolumeBoostedIfEnabled() {
        if (volumeBoosted) return
        val enabled = try {
            shouldBoostVolume()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
        if (!enabled) return

        try {
            speechEngine.boostMediaVolume()
            volumeBoosted = true
        } catch (_: Exception) {
            // Speak at current volume if system stream adjustment fails.
        }
    }

    private fun releaseWakeLockIfIdle(): Boolean = synchronized(wakeLockLock) {
        if (activeAnnouncements > 0) {
            activeAnnouncements -= 1
            if (activeAnnouncements == 0) {
                speechEngine.releaseSpeechWakeLock()
                return@synchronized true
            }
        }
        false
    }

    private fun restoreVolumeIfBoosted() {
        if (!volumeBoosted) return
        volumeBoosted = false
        try {
            speechEngine.restoreMediaVolume()
        } catch (_: Exception) {
            // Best-effort restore; queue must remain alive.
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
