package id.otonota.nativeapp.qrisvoice

import android.content.Context
import android.os.PowerManager

internal fun Context.acquirePartialWakeLock(tag: String, timeoutMs: Long): PowerManager.WakeLock? {
    val powerManager = getSystemService(PowerManager::class.java) ?: return null
    return powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, tag).apply {
        setReferenceCounted(false)
        acquire(timeoutMs)
    }
}

internal fun PowerManager.WakeLock?.releaseSafely() {
    if (this != null && isHeld) {
        release()
    }
}
