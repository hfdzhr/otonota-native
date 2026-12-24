package id.otonota.nativeapp.qrisvoice

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import id.otonota.nativeapp.domain.IndonesianVoiceStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Android Text-to-Speech and transient media audio focus adapter.
 *
 * Uses [AudioAttributes.USAGE_MEDIA] with [AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK]
 * so announcements play on the media stream and temporarily duck other audio.
 */
class AndroidVoiceSpeechEngine(context: Context) : VoiceSpeechEngine {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private val initMutex = Mutex()
    private val volumeLock = Any()
    private val utteranceCounter = AtomicLong(0L)
    private val pendingUtterances = ConcurrentHashMap<String, (Result<Unit>) -> Unit>()

    @Volatile
    private var textToSpeech: TextToSpeech? = null

    @Volatile
    private var speechWakeLock: PowerManager.WakeLock? = null

    private var savedMediaVolume: Int? = null

    private val speechAudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(speechAudioAttributes)
        .setOnAudioFocusChangeListener { /* Transient speech focus; no manual pause needed. */ }
        .build()

    override fun requestTransientAudioFocus(): Boolean {
        val manager = audioManager ?: return false
        return manager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    override fun abandonAudioFocus() {
        audioManager?.abandonAudioFocusRequest(focusRequest)
    }

    override fun acquireSpeechWakeLock() {
        speechWakeLock.releaseSafely()
        speechWakeLock = appContext.acquirePartialWakeLock(WAKE_LOCK_TAG, WAKE_LOCK_TIMEOUT_MS)
    }

    override fun releaseSpeechWakeLock() {
        speechWakeLock.releaseSafely()
        speechWakeLock = null
    }

    override fun boostMediaVolume() {
        val manager = audioManager ?: return
        synchronized(volumeLock) {
            if (savedMediaVolume != null) return
            val current = manager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            if (current >= max) return
            try {
                manager.setStreamVolume(AudioManager.STREAM_MUSIC, max, 0)
                savedMediaVolume = current
            } catch (_: SecurityException) {
                // Device DND policy can disallow stream volume overrides.
            }
        }
    }

    override fun restoreMediaVolume() {
        val manager = audioManager ?: return
        val previous = synchronized(volumeLock) {
            val volume = savedMediaVolume
            savedMediaVolume = null
            volume
        } ?: return
        try {
            manager.setStreamVolume(AudioManager.STREAM_MUSIC, previous, 0)
        } catch (_: SecurityException) {
            // Best-effort restore.
        }
    }

    override suspend fun speak(text: String) {
        val tts = ensureInitialized()
            ?: throw IllegalStateException("TextToSpeech engine unavailable")
        ensureIndonesianLocale(tts)
        val utteranceId = "otonota_qris_${utteranceCounter.incrementAndGet()}"

        withTimeout(UTTERANCE_TIMEOUT_MS) {
            suspendCancellableCoroutine<Unit> { continuation ->
                pendingUtterances[utteranceId] = { result ->
                    if (continuation.isActive) {
                        result.fold(
                            onSuccess = { continuation.resume(Unit) },
                            onFailure = { continuation.resumeWithException(it) },
                        )
                    }
                }
                continuation.invokeOnCancellation {
                    pendingUtterances.remove(utteranceId)
                }

                val enqueueStatus = tts.speak(text, TextToSpeech.QUEUE_ADD, null, utteranceId)
                if (enqueueStatus != TextToSpeech.SUCCESS) {
                    pendingUtterances.remove(utteranceId)?.invoke(
                        Result.failure(IllegalStateException("TextToSpeech.speak failed: $enqueueStatus")),
                    )
                }
            }
        }
    }

    suspend fun checkIndonesianVoiceStatus(): IndonesianVoiceStatus {
        val tts = ensureInitialized() ?: return IndonesianVoiceStatus.ENGINE_UNAVAILABLE
        return if (ensureIndonesianLocale(tts)) {
            IndonesianVoiceStatus.READY
        } else {
            IndonesianVoiceStatus.MISSING_DATA
        }
    }

    private fun ensureIndonesianLocale(tts: TextToSpeech): Boolean {
        val availability = tts.isLanguageAvailable(INDONESIAN_LOCALE)
        val available = availability >= TextToSpeech.LANG_AVAILABLE
        if (available && tts.voice?.locale != INDONESIAN_LOCALE) {
            tts.language = INDONESIAN_LOCALE
        }
        return available
    }

    fun isMediaVolumeZero(): Boolean {
        val manager = audioManager ?: return false
        return manager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
    }

    private suspend fun ensureInitialized(): TextToSpeech? {
        textToSpeech?.let { return it }
        return initMutex.withLock {
            textToSpeech?.let { return@withLock it }
            withContext(Dispatchers.Main.immediate) {
                val initResult = CompletableDeferred<Int>()
                var instance: TextToSpeech? = null
                instance = TextToSpeech(appContext) { status ->
                    initResult.complete(status)
                }
                val status = withTimeoutOrNull(INIT_TIMEOUT_MS) { initResult.await() }
                if (status != TextToSpeech.SUCCESS) {
                    instance.shutdown()
                    return@withContext null
                }

                instance.setAudioAttributes(speechAudioAttributes)
                if (instance.isLanguageAvailable(INDONESIAN_LOCALE) >= TextToSpeech.LANG_AVAILABLE) {
                    instance.language = INDONESIAN_LOCALE
                }
                instance.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId != null) {
                                pendingUtterances.remove(utteranceId)?.invoke(Result.success(Unit))
                            }
                        }

                        @Deprecated("Deprecated in API 21")
                        override fun onError(utteranceId: String?) {
                            if (utteranceId != null) {
                                pendingUtterances.remove(utteranceId)?.invoke(
                                    Result.failure(IllegalStateException("TextToSpeech utterance failed")),
                                )
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (utteranceId != null) {
                                pendingUtterances.remove(utteranceId)?.invoke(
                                    Result.failure(IllegalStateException("TextToSpeech error: $errorCode")),
                                )
                            }
                        }

                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            if (utteranceId != null) {
                                pendingUtterances.remove(utteranceId)?.invoke(Result.success(Unit))
                            }
                        }
                    },
                )
                textToSpeech = instance
                instance
            }
        }
    }

    companion object {
        private val INDONESIAN_LOCALE: Locale = Locale.forLanguageTag("id-ID")
        private const val INIT_TIMEOUT_MS = 5_000L
        private const val UTTERANCE_TIMEOUT_MS = 30_000L
        private const val WAKE_LOCK_TIMEOUT_MS = UTTERANCE_TIMEOUT_MS + 5_000L
        private const val WAKE_LOCK_TAG = "otonota:qris_tts"
    }
}
