package id.otonota.nativeapp.permission

import androidx.annotation.StringRes
import id.otonota.nativeapp.R

/**
 * The state of the Bluetooth permissions the print path needs.
 */
enum class BluetoothPermissionStatus {

    /** Every permission the print path needs is granted. */
    GRANTED,

    /** At least one required permission was refused, so printing cannot start yet. */
    DENIED,

    /** API 30 and below: the Bluetooth permissions are install time, nothing to ask. */
    NOT_REQUIRED,
}

/**
 * The message to show the cashier for this status, or `null` when there is
 * nothing to say and no message should be shown.
 */
@StringRes
fun BluetoothPermissionStatus.messageRes(): Int? {
    return when (this) {
        BluetoothPermissionStatus.GRANTED -> null
        BluetoothPermissionStatus.NOT_REQUIRED -> null
        BluetoothPermissionStatus.DENIED -> R.string.bluetooth_permission_denied
    }
}
