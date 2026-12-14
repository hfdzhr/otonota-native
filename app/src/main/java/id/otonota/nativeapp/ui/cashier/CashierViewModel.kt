package id.otonota.nativeapp.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import id.otonota.nativeapp.util.PlateNumberFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Holds the receipt being built on the cashier screen. Cart mutations are pure
 * list transforms so they can be unit tested without Android.
 */
class CashierViewModel(
    catalogStore: CatalogStore,
    shopProfileStore: ShopProfileStore,
    printerStore: PrinterStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CashierUiState())
    val uiState: StateFlow<CashierUiState> = _uiState.asStateFlow()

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
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(CashierViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return CashierViewModel(catalogStore, shopProfileStore, printerStore) as T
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
