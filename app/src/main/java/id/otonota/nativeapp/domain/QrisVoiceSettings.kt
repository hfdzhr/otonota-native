package id.otonota.nativeapp.domain

/** Local preferences for QRIS voice announcements. */
data class QrisVoiceSettings(
    val enabled: Boolean = false,
    val autoBoostVolume: Boolean = false,
)
