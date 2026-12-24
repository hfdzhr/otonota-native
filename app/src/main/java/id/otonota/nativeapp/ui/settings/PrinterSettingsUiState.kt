package id.otonota.nativeapp.ui.settings

import id.otonota.nativeapp.domain.DisplayScale
import id.otonota.nativeapp.domain.IndonesianVoiceStatus
import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.SavedPrinter

enum class PairedDevicesStatus {
    LOADING,
    PERMISSION_REQUIRED,
    BLUETOOTH_UNAVAILABLE,
    BLUETOOTH_DISABLED,
    READY,
}

data class PrinterSettingsUiState(
    val shopNameInput: String = "",
    val savedShopName: String = "",
    val shopAddressInput: String = "",
    val savedShopAddress: String = "",
    val isSavingShopName: Boolean = false,
    val bankNameInput: String = "",
    val savedBankName: String = "",
    val bankAccountInput: String = "",
    val savedBankAccount: String = "",
    val bankHolderInput: String = "",
    val savedBankHolder: String = "",
    val isSavingBankInfo: Boolean = false,
    val displayScale: DisplayScale = DisplayScale.STANDARD,
    val savedPrinter: SavedPrinter? = null,
    val devicesStatus: PairedDevicesStatus = PairedDevicesStatus.LOADING,
    val pairedDevices: List<SavedPrinter> = emptyList(),
    val qrisVoiceEnabled: Boolean = false,
    val qrisVoiceAutoBoost: Boolean = false,
    val qrisVoiceStatus: IndonesianVoiceStatus = IndonesianVoiceStatus.CHECKING,
    val isMediaVolumeZero: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val qrisDiagnostics: List<QrisNotificationDiagnostic> = emptyList(),
) {
    val canSaveShopName: Boolean
        get() = !isSavingShopName && shopNameInput.trim().let { name ->
            name.isNotEmpty() && (name != savedShopName || shopAddressInput.trim() != savedShopAddress)
        }

    val canSaveBankInfo: Boolean
        get() = !isSavingBankInfo &&
            bankNameInput.trim().isNotEmpty() &&
            bankAccountInput.trim().isNotEmpty() &&
            (
                bankNameInput.trim() != savedBankName ||
                    bankAccountInput.trim() != savedBankAccount ||
                    bankHolderInput.trim() != savedBankHolder
                )
}
