package id.otonota.nativeapp.permission

/**
 * Which Bluetooth permissions the app has to ask the cashier for, per API level.
 *
 * Android 12 (API 31) split Bluetooth access into runtime permissions:
 * `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN`. On API 30 and below, `BLUETOOTH` and
 * `BLUETOOTH_ADMIN` are normal permissions granted at install time, and the app
 * never scans for devices itself — it only opens an RFCOMM socket to the
 * Printer Tersimpan — so there is nothing to request at runtime.
 *
 * See `docs/adr/0002-bluetooth-permissions.md`.
 *
 * This object deliberately avoids Android imports so the decision stays a pure
 * JVM unit under test; callers pass `Build.VERSION.SDK_INT` in.
 */
object BluetoothPermissionPolicy {

    /** `Build.VERSION_CODES.S`, written out to keep this file free of Android imports. */
    const val ANDROID_12_API_LEVEL = 31

    const val BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT"
    const val BLUETOOTH_SCAN = "android.permission.BLUETOOTH_SCAN"

    /**
     * The runtime permissions to request on [sdkInt].
     *
     * - API 31 and above: [BLUETOOTH_CONNECT] and [BLUETOOTH_SCAN]. Scan is
     *   included even though the app never discovers devices, because opening an
     *   RFCOMM socket cancels any discovery in progress and that still needs it.
     * - API 30 and below: an empty list, because `BLUETOOTH` and `BLUETOOTH_ADMIN`
     *   are granted at install time and nothing is ever scanned.
     */
    fun requiredPermissions(sdkInt: Int): List<String> {
        return if (sdkInt >= ANDROID_12_API_LEVEL) {
            listOf(BLUETOOTH_CONNECT, BLUETOOTH_SCAN)
        } else {
            emptyList()
        }
    }
}
