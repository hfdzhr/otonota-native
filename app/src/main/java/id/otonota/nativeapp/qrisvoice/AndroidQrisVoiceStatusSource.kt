package id.otonota.nativeapp.qrisvoice

import id.otonota.nativeapp.domain.QrisVoiceEnvironment

class AndroidQrisVoiceStatusSource(
    private val speechEngine: AndroidVoiceSpeechEngine,
) : QrisVoiceStatusSource {

    override suspend fun checkEnvironment(): QrisVoiceEnvironment = QrisVoiceEnvironment(
        voiceStatus = speechEngine.checkIndonesianVoiceStatus(),
        isMediaVolumeZero = speechEngine.isMediaVolumeZero(),
    )
}
