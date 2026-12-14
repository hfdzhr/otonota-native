package id.otonota.nativeapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.printer.PairedDevicesResult
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.store.PrinterStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PrinterSettingsViewModel(
    private val printerStore: PrinterStore,
    private val pairedPrinterSource: PairedPrinterSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrinterSettingsUiState())
    val uiState: StateFlow<PrinterSettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            printerStore.savedPrinter.collect { printer ->
                _uiState.update { it.copy(savedPrinter = printer) }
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
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(PrinterSettingsViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return PrinterSettingsViewModel(printerStore, pairedPrinterSource) as T
            }
        }
    }
}
