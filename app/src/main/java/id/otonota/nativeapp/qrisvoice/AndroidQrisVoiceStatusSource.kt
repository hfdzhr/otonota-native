package id.otonota.nativeapp.qrisvoice

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import id.otonota.nativeapp.domain.QrisVoiceEnvironment

class AndroidQrisVoiceStatusSource(
    context: Context,
    private val speechEngine: AndroidVoiceSpeechEngine,
) : QrisVoiceStatusSource {

    private val appContext = context.applicationContext
    private val listenerComponent = ComponentName(
        appContext,
        BaleMerchantNotificationListenerService::class.java,
    )

    override suspend fun checkEnvironment(): QrisVoiceEnvironment = QrisVoiceEnvironment(
        voiceStatus = speechEngine.checkIndonesianVoiceStatus(),
        isMediaVolumeZero = speechEngine.isMediaVolumeZero(),
        hasNotificationAccess = isNotificationAccessGranted(),
    )

    private fun isNotificationAccessGranted(): Boolean {
        val manager = appContext.getSystemService(NotificationManager::class.java) ?: return false
        return manager.isNotificationListenerAccessGranted(listenerComponent)
    }
}
