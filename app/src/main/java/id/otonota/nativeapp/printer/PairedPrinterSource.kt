package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.SavedPrinter

sealed interface PairedDevicesResult {
    data class Success(val devices: List<SavedPrinter>) : PairedDevicesResult
    data object BluetoothUnavailable : PairedDevicesResult
    data object BluetoothDisabled : PairedDevicesResult
    data object PermissionDenied : PairedDevicesResult
}

/** Reads Bluetooth printers that have already been paired in Android settings. */
interface PairedPrinterSource {
    fun readPairedPrinters(): PairedDevicesResult
}
