package id.otonota.nativeapp.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import id.otonota.nativeapp.ui.print.messageRes
import id.otonota.nativeapp.util.PlateNumberFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

sealed interface CashierEvent {
    data class Error(val messageRes: Int) : CashierEvent
    data class Printed(val total: Long) : CashierEvent
}

/**
 * Holds the receipt being built on the cashier screen. Cart mutations are pure
 * list transforms so they can be unit tested without Android.
 */
class CashierViewModel(
    catalogStore: CatalogStore,
    shopProfileStore: ShopProfileStore,
    printerStore: PrinterStore,
    private val receiptPrinter: ReceiptPrinter,
    private val receiptRepository: ReceiptRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CashierUiState())
    val uiState: StateFlow<CashierUiState> = _uiState.asStateFlow()
    private val _events = Channel<CashierEvent>(Channel.BUFFERED)
    val events: Flow<CashierEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            catalogStore.catalog.collect { catalog ->
                _uiState.update { it.copy(catalog = catalog) }
            }
        }
        viewModelScope.launch {
            shopProfileStore.profile.collect { profile ->
                _uiState.update { it.copy(shopName = profile.shopName) }
            }
        }
        viewModelScope.launch {
            printerStore.savedPrinter.collect { printer ->
                _uiState.update { it.copy(printerName = printer?.name) }
            }
        }
    }

    companion object {
        fun factory(
            catalogStore: CatalogStore,
            shopProfileStore: ShopProfileStore,
            printerStore: PrinterStore,
            receiptPrinter: ReceiptPrinter,
            receiptRepository: ReceiptRepository? = null,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(CashierViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return CashierViewModel(
                    catalogStore, shopProfileStore, printerStore, receiptPrinter, receiptRepository,
                ) as T
            }
        }
    }

    fun validatePrint(): Boolean {
        val state = _uiState.value
        val error = when {
            state.isEmpty -> R.string.print_empty_cart
            !PlateNumberFormatter.isValid(state.plateNumber.trim()) -> R.string.print_invalid_plate
            else -> null
        }
        if (error != null) {
            _events.trySend(CashierEvent.Error(error))
        }
        return error == null
    }

    fun print() {
        if (_uiState.value.isPrinting || !validatePrint()) return
        val state = _uiState.value
        val receipt = Receipt(
            id = UUID.randomUUID().toString(),
            createdAt = LocalDateTime.now(),
            items = state.lines.map { ReceiptItem(it.item.name, it.item.price, it.quantity) },
            totalAmount = state.total,
            customerName = state.customerName.trim().ifEmpty { null },
            plateNumber = state.plateNumber.trim().ifEmpty { null },
            vehicleModel = state.bikeModel.trim().ifEmpty { null },
        )
        _uiState.update { it.copy(isPrinting = true) }
        viewModelScope.launch {
            try {
                when (val result = receiptPrinter.print(receipt)) {
                    PrintResult.Success -> {
                        try {
                            receiptRepository?.save(receipt)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            // Receipt already printed; still reset cart and open Success screen.
                        }
                        _uiState.update {
                            it.copy(lines = emptyList(), plateNumber = "", bikeModel = "", customerName = "")
                        }
                        _events.send(CashierEvent.Printed(receipt.totalAmount))
                    }
                    is PrintResult.Failure -> _events.send(CashierEvent.Error(result.reason.messageRes()))
                }
            } finally {
                _uiState.update { it.copy(isPrinting = false) }
            }
        }
    }

    /** Tapping a service tile adds one unit, or bumps an existing line. */
    fun addItem(item: CatalogItem) {
        _uiState.update { state ->
            val existing = state.lines.firstOrNull { it.item.id == item.id }
            val lines = if (existing == null) {
                state.lines + CartLine(item, quantity = 1)
            } else {
                state.lines.map {
                    if (it.item.id == item.id) it.withQuantity(it.quantity + 1) else it
                }
            }
            state.copy(lines = lines)
        }
    }

    fun increment(itemId: String) {
        _uiState.update { state ->
            state.copy(
                lines = state.lines.map {
                    if (it.item.id == itemId) it.withQuantity(it.quantity + 1) else it
                },
            )
        }
    }

    /** Drops the line entirely once the quantity would reach zero. */
    fun decrement(itemId: String) {
        _uiState.update { state ->
            state.copy(
                lines = state.lines.mapNotNull { line ->
                    when {
                        line.item.id != itemId -> line
                        line.quantity > 1 -> line.withQuantity(line.quantity - 1)
                        else -> null
                    }
                },
            )
        }
    }

    fun removeLine(itemId: String) {
        _uiState.update { state ->
            state.copy(lines = state.lines.filterNot { it.item.id == itemId })
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(lines = emptyList()) }
    }

    fun updatePlateNumber(raw: String) {
        _uiState.update { it.copy(plateNumber = PlateNumberFormatter.format(raw)) }
    }

    fun updateBikeModel(value: String) {
        _uiState.update { it.copy(bikeModel = value) }
    }

    fun updateCustomerName(value: String) {
        _uiState.update { it.copy(customerName = value) }
    }
}
