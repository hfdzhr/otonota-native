package id.otonota.nativeapp.qrisvoice

/** System boundary for Android Text-to-Speech and transient media audio focus. */
interface VoiceSpeechEngine {
    fun requestTransientAudioFocus(): Boolean
    fun abandonAudioFocus()
    suspend fun speak(text: String)
    fun acquireSpeechWakeLock() = Unit
    fun releaseSpeechWakeLock() = Unit
    fun boostMediaVolume() = Unit
    fun restoreMediaVolume() = Unit
}
