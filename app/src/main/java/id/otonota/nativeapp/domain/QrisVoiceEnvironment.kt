package id.otonota.nativeapp.domain

enum class IndonesianVoiceStatus {
    CHECKING,
    READY,
    MISSING_DATA,
    ENGINE_UNAVAILABLE,
}

data class QrisVoiceEnvironment(
    val voiceStatus: IndonesianVoiceStatus = IndonesianVoiceStatus.CHECKING,
    val isMediaVolumeZero: Boolean = false,
    val hasNotificationAccess: Boolean = false,
)
