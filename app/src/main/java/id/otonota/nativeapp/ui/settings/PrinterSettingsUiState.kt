package id.otonota.nativeapp.ui.settings

import id.otonota.nativeapp.domain.SavedPrinter

enum class PairedDevicesStatus {
    LOADING,
    PERMISSION_REQUIRED,
    BLUETOOTH_UNAVAILABLE,
    BLUETOOTH_DISABLED,
    READY,
}

data class PrinterSettingsUiState(
    val savedPrinter: SavedPrinter? = null,
    val devicesStatus: PairedDevicesStatus = PairedDevicesStatus.LOADING,
    val pairedDevices: List<SavedPrinter> = emptyList(),
)
