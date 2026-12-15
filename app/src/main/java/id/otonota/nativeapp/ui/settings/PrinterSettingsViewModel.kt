package id.otonota.nativeapp.ui.settings

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.printer.PairedDevicesResult
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PrinterSettingsEvent {
    data class Message(@param:StringRes val messageRes: Int) : PrinterSettingsEvent
}

class PrinterSettingsViewModel(
    private val printerStore: PrinterStore,
    private val pairedPrinterSource: PairedPrinterSource,
    private val shopProfileStore: ShopProfileStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrinterSettingsUiState())
    val uiState: StateFlow<PrinterSettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<PrinterSettingsEvent>(Channel.BUFFERED)
    val events: Flow<PrinterSettingsEvent> = _events.receiveAsFlow()

    private var shopNameDirty = false

    init {
        viewModelScope.launch {
            printerStore.savedPrinter.collect { printer ->
                _uiState.update { it.copy(savedPrinter = printer) }
            }
        }
        viewModelScope.launch {
            shopProfileStore.profile.collect { profile ->
                _uiState.update { state ->
                    state.copy(
                        savedShopName = profile.shopName,
                        shopNameInput = if (shopNameDirty) state.shopNameInput else profile.shopName,
                    )
                }
            }
        }
    }

    fun updateShopName(value: String) {
        shopNameDirty = true
        _uiState.update { it.copy(shopNameInput = value) }
    }

    fun saveShopName() {
        val state = _uiState.value
        val trimmed = state.shopNameInput.trim()
        if (state.isSavingShopName || trimmed.isEmpty() || trimmed == state.savedShopName) return

        _uiState.update { it.copy(isSavingShopName = true) }
        viewModelScope.launch {
            try {
                shopProfileStore.save(ShopProfile(shopName = trimmed))
                shopNameDirty = false
                _uiState.update { it.copy(shopNameInput = trimmed, savedShopName = trimmed) }
                _events.send(PrinterSettingsEvent.Message(R.string.shop_profile_saved))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.send(PrinterSettingsEvent.Message(R.string.shop_profile_save_failed))
            } finally {
                _uiState.update { it.copy(isSavingShopName = false) }
            }
        }
    }

    fun onPermissionStatusChanged(status: BluetoothPermissionStatus) {
        if (status == BluetoothPermissionStatus.DENIED) {
            setDevicesState(PairedDevicesStatus.PERMISSION_REQUIRED)
            return
        }
        refreshPairedDevices()
    }

    fun refreshPairedDevices() {
        when (val result = pairedPrinterSource.readPairedPrinters()) {
            is PairedDevicesResult.Success -> setDevicesState(
                status = PairedDevicesStatus.READY,
                devices = result.devices,
            )

            PairedDevicesResult.BluetoothUnavailable ->
                setDevicesState(PairedDevicesStatus.BLUETOOTH_UNAVAILABLE)

            PairedDevicesResult.BluetoothDisabled ->
                setDevicesState(PairedDevicesStatus.BLUETOOTH_DISABLED)

            PairedDevicesResult.PermissionDenied ->
                setDevicesState(PairedDevicesStatus.PERMISSION_REQUIRED)
        }
    }

    fun selectPrinter(printer: SavedPrinter) {
        viewModelScope.launch {
            printerStore.save(printer)
        }
    }

    private fun setDevicesState(
        status: PairedDevicesStatus,
        devices: List<SavedPrinter> = emptyList(),
    ) {
        _uiState.update {
            it.copy(
                devicesStatus = status,
                pairedDevices = devices,
            )
        }
    }

    companion object {
        fun factory(
            printerStore: PrinterStore,
            pairedPrinterSource: PairedPrinterSource,
            shopProfileStore: ShopProfileStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(PrinterSettingsViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return PrinterSettingsViewModel(
                    printerStore = printerStore,
                    pairedPrinterSource = pairedPrinterSource,
                    shopProfileStore = shopProfileStore,
                ) as T
            }
        }
    }
}
