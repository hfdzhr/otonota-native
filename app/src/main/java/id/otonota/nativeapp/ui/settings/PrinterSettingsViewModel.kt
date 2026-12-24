package id.otonota.nativeapp.ui.settings

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.DisplayScale
import id.otonota.nativeapp.domain.IndonesianVoiceStatus
import id.otonota.nativeapp.domain.QrisVoiceAnnouncer
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.printer.PairedDevicesResult
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.qrisvoice.QrisVoiceStatusSource
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.QrisVoiceStore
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
    private val qrisVoiceStore: QrisVoiceStore,
    private val qrisVoiceStatusSource: QrisVoiceStatusSource,
    private val qrisVoiceAnnouncer: QrisVoiceAnnouncer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrinterSettingsUiState())
    val uiState: StateFlow<PrinterSettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<PrinterSettingsEvent>(Channel.BUFFERED)
    val events: Flow<PrinterSettingsEvent> = _events.receiveAsFlow()

    private var shopNameDirty = false
    private var shopAddressDirty = false
    private var bankDirty = false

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
                        savedShopAddress = profile.shopAddress,
                        shopAddressInput = if (shopAddressDirty) state.shopAddressInput else profile.shopAddress,
                        savedBankName = profile.bankName,
                        bankNameInput = if (bankDirty) state.bankNameInput else profile.bankName,
                        savedBankAccount = profile.bankAccount,
                        bankAccountInput = if (bankDirty) state.bankAccountInput else profile.bankAccount,
                        savedBankHolder = profile.bankHolder,
                        bankHolderInput = if (bankDirty) state.bankHolderInput else profile.bankHolder,
                        displayScale = profile.displayScale,
                    )
                }
            }
        }
        viewModelScope.launch {
            qrisVoiceStore.settings.collect { settings ->
                _uiState.update {
                    it.copy(
                        qrisVoiceEnabled = settings.enabled,
                        qrisVoiceAutoBoost = settings.autoBoostVolume,
                    )
                }
            }
        }
        viewModelScope.launch {
            qrisVoiceStore.diagnosticEntries.collect { entries ->
                _uiState.update { it.copy(qrisDiagnostics = entries) }
            }
        }
        refreshQrisVoiceEnvironment()
    }

    fun updateShopName(value: String) {
        shopNameDirty = true
        _uiState.update { it.copy(shopNameInput = value) }
    }

    fun updateShopAddress(value: String) {
        shopAddressDirty = true
        _uiState.update { it.copy(shopAddressInput = value) }
    }

    fun updateBankName(value: String) {
        bankDirty = true
        _uiState.update { it.copy(bankNameInput = value) }
    }

    fun updateBankAccount(value: String) {
        bankDirty = true
        _uiState.update { it.copy(bankAccountInput = value.filter(Char::isDigit).take(24)) }
    }

    fun updateBankHolder(value: String) {
        bankDirty = true
        _uiState.update { it.copy(bankHolderInput = value) }
    }

    fun saveShopName() {
        val state = _uiState.value
        val trimmedName = state.shopNameInput.trim()
        val trimmedAddress = state.shopAddressInput.trim()
        if (state.isSavingShopName || trimmedName.isEmpty()) return
        if (trimmedName == state.savedShopName && trimmedAddress == state.savedShopAddress) return

        _uiState.update { it.copy(isSavingShopName = true) }
        viewModelScope.launch {
            try {
                val updated = ShopProfile(
                    shopName = trimmedName,
                    shopAddress = trimmedAddress,
                    bankName = state.savedBankName,
                    bankAccount = state.savedBankAccount,
                    bankHolder = state.savedBankHolder,
                    displayScale = state.displayScale,
                )
                shopProfileStore.save(updated)
                shopNameDirty = false
                shopAddressDirty = false
                _uiState.update {
                    it.copy(
                        shopNameInput = trimmedName,
                        savedShopName = trimmedName,
                        shopAddressInput = trimmedAddress,
                        savedShopAddress = trimmedAddress,
                    )
                }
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

    fun saveBankInfo() {
        val state = _uiState.value
        val bank = state.bankNameInput.trim()
        val account = state.bankAccountInput.trim()
        val holder = state.bankHolderInput.trim()
        if (state.isSavingBankInfo) return
        if (bank.isEmpty() || account.isEmpty()) {
            _events.trySend(PrinterSettingsEvent.Message(R.string.bank_save_invalid))
            return
        }

        _uiState.update { it.copy(isSavingBankInfo = true) }
        viewModelScope.launch {
            try {
                val updated = ShopProfile(
                    shopName = state.savedShopName.ifBlank { "Bengkel OtoNota" },
                    shopAddress = state.savedShopAddress,
                    bankName = bank,
                    bankAccount = account,
                    bankHolder = holder,
                    displayScale = state.displayScale,
                )
                shopProfileStore.save(updated)
                bankDirty = false
                _uiState.update {
                    it.copy(
                        bankNameInput = bank,
                        savedBankName = bank,
                        bankAccountInput = account,
                        savedBankAccount = account,
                        bankHolderInput = holder,
                        savedBankHolder = holder,
                    )
                }
                _events.send(PrinterSettingsEvent.Message(R.string.bank_saved))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.send(PrinterSettingsEvent.Message(R.string.shop_profile_save_failed))
            } finally {
                _uiState.update { it.copy(isSavingBankInfo = false) }
            }
        }
    }

    fun setDisplayScale(scale: DisplayScale) {
        val state = _uiState.value
        if (state.displayScale == scale) return
        _uiState.update { it.copy(displayScale = scale) }
        viewModelScope.launch {
            try {
                shopProfileStore.save(
                    ShopProfile(
                        shopName = state.savedShopName.ifBlank { "Bengkel OtoNota" },
                        shopAddress = state.savedShopAddress,
                        bankName = state.savedBankName,
                        bankAccount = state.savedBankAccount,
                        bankHolder = state.savedBankHolder,
                        displayScale = scale,
                    ),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep UI responsive even if write fails.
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

    fun setQrisVoiceEnabled(enabled: Boolean) {
        updateQrisVoiceToggle(
            read = { it.qrisVoiceEnabled },
            write = { state, value -> state.copy(qrisVoiceEnabled = value) },
            persist = { qrisVoiceStore.setEnabled(it) },
            value = enabled,
        )
    }

    fun setQrisVoiceAutoBoost(enabled: Boolean) {
        updateQrisVoiceToggle(
            read = { it.qrisVoiceAutoBoost },
            write = { state, value -> state.copy(qrisVoiceAutoBoost = value) },
            persist = { qrisVoiceStore.setAutoBoostVolume(it) },
            value = enabled,
        )
    }

    private fun updateQrisVoiceToggle(
        read: (PrinterSettingsUiState) -> Boolean,
        write: (PrinterSettingsUiState, Boolean) -> PrinterSettingsUiState,
        persist: suspend (Boolean) -> Unit,
        value: Boolean,
    ) {
        val previous = read(_uiState.value)
        _uiState.update { write(it, value) }
        viewModelScope.launch {
            try {
                persist(value)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { write(it, previous) }
                _events.send(PrinterSettingsEvent.Message(R.string.qris_voice_save_failed))
            }
        }
    }

    fun refreshQrisVoiceEnvironment() {
        viewModelScope.launch {
            fetchAndApplyQrisVoiceEnvironment()
        }
    }

    fun clearQrisDiagnostics() {
        viewModelScope.launch {
            try {
                qrisVoiceStore.clearDiagnostics()
                _events.send(PrinterSettingsEvent.Message(R.string.qris_voice_diagnostics_cleared))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.send(PrinterSettingsEvent.Message(R.string.qris_voice_save_failed))
            }
        }
    }

    fun testQrisVoice() {
        viewModelScope.launch {
            val state = fetchAndApplyQrisVoiceEnvironment()
            if (state.qrisVoiceStatus == IndonesianVoiceStatus.ENGINE_UNAVAILABLE) {
                _events.send(PrinterSettingsEvent.Message(R.string.qris_voice_tts_unavailable))
                return@launch
            }
            if (state.isMediaVolumeZero) {
                _events.send(PrinterSettingsEvent.Message(R.string.qris_voice_volume_zero_toast))
            }
            qrisVoiceAnnouncer.enqueueAmount(TEST_QRIS_AMOUNT_RUPIAH)
        }
    }

    private suspend fun fetchAndApplyQrisVoiceEnvironment(): PrinterSettingsUiState {
        return try {
            val environment = qrisVoiceStatusSource.checkEnvironment()
            _uiState.update {
                it.copy(
                    qrisVoiceStatus = environment.voiceStatus,
                    isMediaVolumeZero = environment.isMediaVolumeZero,
                    hasNotificationAccess = environment.hasNotificationAccess,
                )
            }
            _uiState.value
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _uiState.update {
                it.copy(qrisVoiceStatus = IndonesianVoiceStatus.ENGINE_UNAVAILABLE)
            }
            _uiState.value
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
        private const val TEST_QRIS_AMOUNT_RUPIAH = 55_000L

        fun factory(
            printerStore: PrinterStore,
            pairedPrinterSource: PairedPrinterSource,
            shopProfileStore: ShopProfileStore,
            qrisVoiceStore: QrisVoiceStore,
            qrisVoiceStatusSource: QrisVoiceStatusSource,
            qrisVoiceAnnouncer: QrisVoiceAnnouncer,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(PrinterSettingsViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return PrinterSettingsViewModel(
                    printerStore = printerStore,
                    pairedPrinterSource = pairedPrinterSource,
                    shopProfileStore = shopProfileStore,
                    qrisVoiceStore = qrisVoiceStore,
                    qrisVoiceStatusSource = qrisVoiceStatusSource,
                    qrisVoiceAnnouncer = qrisVoiceAnnouncer,
                ) as T
            }
        }
    }
}
