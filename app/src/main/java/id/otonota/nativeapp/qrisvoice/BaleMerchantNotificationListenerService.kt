package id.otonota.nativeapp.qrisvoice

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import id.otonota.nativeapp.OtoNotaApplication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Listens for Android status bar notifications from balé merchant BTN and
 * hands candidate payment events to [QrisPaymentNotificationCoordinator].
 */
class BaleMerchantNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        val notification = statusBarNotification.notification ?: return
        val extras = notification.extras
        val event = IncomingNotificationEvent(
            packageName = statusBarNotification.packageName,
            title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
            text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
            bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty(),
            isOngoing = statusBarNotification.isOngoing ||
                (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0,
            isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0,
        )
        if (event.packageName != QrisPaymentNotificationCoordinator.BALE_MERCHANT_PACKAGE) return

        val app = applicationContext as? OtoNotaApplication ?: return
        val wakeLock = acquirePartialWakeLock(WAKE_LOCK_TAG, HANDOFF_WAKE_LOCK_TIMEOUT_MS)
        serviceScope.launch {
            try {
                app.qrisNotificationCoordinator.onNotification(event)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep the listener service alive if reading settings fails.
            } finally {
                wakeLock.releaseSafely()
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val WAKE_LOCK_TAG = "otonota:qris_listener"
        private const val HANDOFF_WAKE_LOCK_TIMEOUT_MS = 5_000L
    }
}
