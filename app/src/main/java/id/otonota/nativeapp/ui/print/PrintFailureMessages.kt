package id.otonota.nativeapp.ui.print

import androidx.annotation.StringRes
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PrintFailureReason

/**
 * Maps [PrintFailureReason] to readable Indonesian string resources.
 *
 * This function is deliberately pure and unit-testable without Android runtime.
 * The caller (typically a ViewModel or Composable) obtains a context when needed
 * to resolve string references.
 */
@StringRes
fun PrintFailureReason.messageRes(): Int {
    return when (this) {
        PrintFailureReason.PRINTER_NOT_SELECTED -> R.string.printer_not_selected
        PrintFailureReason.PERMISSION_DENIED -> R.string.bluetooth_permission_denied
        PrintFailureReason.TIMEOUT -> R.string.printer_timeout
        PrintFailureReason.IO_ERROR -> R.string.printer_io_error
    }
}
