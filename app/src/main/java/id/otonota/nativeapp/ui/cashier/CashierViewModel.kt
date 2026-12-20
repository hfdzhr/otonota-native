package id.otonota.nativeapp.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.DefaultCatalog
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import id.otonota.nativeapp.ui.print.messageRes
import id.otonota.nativeapp.util.PlateNumberFormatter
import id.otonota.nativeapp.util.Rupiah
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
    private val catalogStore: CatalogStore,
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
            catalogStore.cashierPicks.collect { pickIds ->
                _uiState.update { it.copy(cashierPickIds = pickIds) }
            }
        }
        viewModelScope.launch {
            shopProfileStore.profile.collect { profile ->
                _uiState.update {
                    it.copy(
                        shopName = profile.shopName,
                        shopAddress = profile.shopAddress,
                        bankName = profile.bankName,
                        bankAccount = profile.bankAccount,
                        bankHolder = profile.bankHolder,
                    )
                }
            }
        }
        viewModelScope.launch {
            printerStore.savedPrinter.collect { printer ->
                _uiState.update { it.copy(printerName = printer?.name) }
            }
        }
    }

    companion object {
        private val MULTIPLE_SPACES = Regex("\\s+")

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

    fun validatePrint(requireCashCover: Boolean = false): Boolean {
        val state = _uiState.value
        val error = when {
            state.isEmpty -> R.string.print_empty_cart
            !PlateNumberFormatter.isValid(state.plateNumber.trim()) -> R.string.print_invalid_plate
            requireCashCover && state.hasCashShortfall -> R.string.payment_cash_shortfall_error
            else -> null
        }
        if (error != null) {
            _events.trySend(CashierEvent.Error(error))
        }
        return error == null
    }

    fun preparePayment() {
        _uiState.update { state ->
            val total = state.total
            val suggested = if (state.cashReceived >= total && state.cashReceivedRaw.isNotEmpty()) {
                state.cashReceivedRaw
            } else {
                val rounded = if (total <= 0L) 0L else ((total + 49_999L) / 50_000L) * 50_000L
                maxOf(total, rounded).toString()
            }
            state.copy(cashReceivedRaw = suggested)
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun updateCashReceived(raw: String) {
        _uiState.update {
            it.copy(cashReceivedRaw = Rupiah.digitsOnly(raw).take(10))
        }
    }

    fun print(requireCashCover: Boolean = false) {
        if (_uiState.value.isPrinting || !validatePrint(requireCashCover)) return
        val state = _uiState.value
        val receipt = state.draftReceipt(
            id = UUID.randomUUID().toString(),
            createdAt = LocalDateTime.now(),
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
                            it.copy(
                                lines = emptyList(),
                                linePriceEditor = null,
                                plateNumber = "",
                                bikeModel = "",
                                customerName = "",
                                customerPhone = "",
                                paymentMethod = PaymentMethod.CASH,
                                cashReceivedRaw = "",
                                lastPrintedReceipt = receipt,
                            )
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

    fun decrement(itemId: String) {
        _uiState.update { state ->
            val lines = state.lines.mapNotNull { line ->
                when {
                    line.item.id != itemId -> line
                    line.quantity > 1 -> line.withQuantity(line.quantity - 1)
                    else -> null
                }
            }
            state.copy(
                lines = lines,
                linePriceEditor = state.linePriceEditor?.takeIf { editor ->
                    lines.any { it.item.id == editor.itemId }
                },
            )
        }
    }

    fun removeLine(itemId: String) {
        _uiState.update { state ->
            state.copy(
                lines = state.lines.filterNot { it.item.id == itemId },
                linePriceEditor = state.linePriceEditor?.takeUnless { it.itemId == itemId },
            )
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(lines = emptyList(), linePriceEditor = null) }
    }

    fun clearVehicle() {
        _uiState.update {
            it.copy(plateNumber = "", bikeModel = "", customerName = "", customerPhone = "")
        }
    }

    fun openLinePriceEditor(itemId: String) {
        _uiState.update { state ->
            val line = state.lineOf(itemId) ?: return@update state
            state.copy(linePriceEditor = LinePriceEditorState(itemId, line.unitPrice.toString()))
        }
    }

    fun updateLinePriceInput(value: String) {
        _uiState.update { state ->
            val editor = state.linePriceEditor ?: return@update state
            state.copy(
                linePriceEditor = editor.copy(
                    priceInput = value.filter(Char::isDigit).take(CatalogEditorState.MAX_PRICE_DIGITS),
                    priceErrorRes = null,
                ),
            )
        }
    }

    fun saveLinePrice() {
        _uiState.update { state ->
            val editor = state.linePriceEditor ?: return@update state
            val price = editor.parsedPrice
            if (price == null || price <= 0L) {
                state.copy(linePriceEditor = editor.copy(priceErrorRes = R.string.line_price_invalid))
            } else {
                state.copy(
                    lines = state.lines.map { line ->
                        if (line.item.id == editor.itemId) line.copy(unitPrice = price) else line
                    },
                    linePriceEditor = null,
                )
            }
        }
    }

    fun dismissLinePriceEditor() {
        _uiState.update { it.copy(linePriceEditor = null) }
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

    fun updateCustomerPhone(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }.take(18)
        _uiState.update { it.copy(customerPhone = cleaned) }
    }

    fun updateCatalogSearchQuery(query: String) {
        _uiState.update { it.copy(catalogSearchQuery = query) }
    }

    fun selectCatalogTab(tab: CashierCatalogTab) {
        _uiState.update { it.copy(catalogTab = tab) }
    }

    fun openAddCatalogItem(prefillName: String = "") {
        _uiState.update {
            it.copy(
                catalogEditor = CatalogEditorState(
                    name = prefillName.trim().take(CatalogEditorState.MAX_NAME_LENGTH),
                ),
            )
        }
    }

    fun toggleCashierPick(itemId: String) {
        val state = _uiState.value
        val activeIds = state.cashierPicks.map { it.id }
        val updated = if (itemId in activeIds) {
            activeIds.filterNot { it == itemId }
        } else {
            if (activeIds.size >= DefaultCatalog.MAX_CASHIER_PICKS) {
                _events.trySend(CashierEvent.Error(R.string.cashier_picks_limit_reached))
                return
            }
            if (state.catalog.none { it.id == itemId }) return
            activeIds + itemId
        }
        persistCashierPicks(updated)
    }

    fun moveCashierPick(itemId: String, moveUp: Boolean) {
        val activeIds = _uiState.value.cashierPicks.map { it.id }.toMutableList()
        val index = activeIds.indexOf(itemId)
        val target = index + if (moveUp) -1 else 1
        if (index < 0 || target !in activeIds.indices) return
        val swapped = activeIds[target]
        activeIds[target] = activeIds[index]
        activeIds[index] = swapped
        persistCashierPicks(activeIds)
    }

    fun openEditCatalogItem(item: CatalogItem) {
        _uiState.update {
            it.copy(
                catalogEditor = CatalogEditorState(
                    editingId = item.id,
                    name = item.name,
                    priceInput = item.price.toString(),
                    category = item.category,
                ),
            )
        }
    }

    fun dismissCatalogEditor() {
        _uiState.update { it.copy(catalogEditor = null) }
    }

    fun toggleManageCatalog() {
        _uiState.update { state ->
            if (state.catalog.isEmpty() && !state.isManagingCatalog) {
                state
            } else {
                state.copy(isManagingCatalog = !state.isManagingCatalog)
            }
        }
    }

    fun requestDeleteCatalogItem(item: CatalogItem) {
        _uiState.update { it.copy(pendingDeleteItem = item) }
    }

    fun cancelDeleteCatalogItem() {
        _uiState.update { it.copy(pendingDeleteItem = null) }
    }

    fun confirmDeleteCatalogItem() {
        val state = _uiState.value
        val target = state.pendingDeleteItem ?: return
        if (state.isDeletingCatalogItem) return
        val updatedCatalog = state.catalog.filterNot { it.id == target.id }
        val updatedPicks = state.cashierPickIds.filterNot { it == target.id }
        val picksChanged = updatedPicks.size != state.cashierPickIds.size
        _uiState.update { it.copy(isDeletingCatalogItem = true) }
        persistCatalogChange(
            updatedCatalog = updatedCatalog,
            onSuccess = {
                if (picksChanged) {
                    persistCashierPicks(updatedPicks)
                }
                _uiState.update {
                    it.copy(
                        pendingDeleteItem = null,
                        isDeletingCatalogItem = false,
                        isManagingCatalog = if (updatedCatalog.isEmpty()) false else it.isManagingCatalog,
                    )
                }
            },
            onError = {
                _uiState.update { it.copy(pendingDeleteItem = null, isDeletingCatalogItem = false) }
            },
        )
    }

    fun updateCatalogEditorName(value: String) {
        _uiState.update { state ->
            val editor = state.catalogEditor ?: return@update state
            val capped = value.take(CatalogEditorState.MAX_NAME_LENGTH)
            state.copy(catalogEditor = editor.copy(name = capped, nameErrorRes = null))
        }
    }

    fun updateCatalogEditorPrice(value: String) {
        _uiState.update { state ->
            val editor = state.catalogEditor ?: return@update state
            val digits = value.filter(Char::isDigit).take(CatalogEditorState.MAX_PRICE_DIGITS)
            state.copy(catalogEditor = editor.copy(priceInput = digits, priceErrorRes = null))
        }
    }

    fun updateCatalogEditorCategory(category: ServiceCategory) {
        _uiState.update { state ->
            val editor = state.catalogEditor ?: return@update state
            state.copy(catalogEditor = editor.copy(category = category))
        }
    }

    fun saveCatalogItem() {
        val state = _uiState.value
        val editor = state.catalogEditor ?: return
        if (editor.isSaving) return

        val normalizedName = normalizeCatalogName(editor.name)
        val nameErrorRes = when {
            normalizedName.isEmpty() -> R.string.catalog_error_name_empty
            state.catalog.any {
                it.id != editor.editingId && normalizeCatalogName(it.name).equals(normalizedName, ignoreCase = true)
            } -> R.string.catalog_error_name_duplicate
            else -> null
        }
        val parsedPrice = editor.parsedPrice
        val priceErrorRes = if (parsedPrice == null || parsedPrice <= 0L) {
            R.string.catalog_error_price_invalid
        } else {
            null
        }
        if (nameErrorRes != null || priceErrorRes != null) {
            _uiState.update {
                it.copy(catalogEditor = editor.copy(nameErrorRes = nameErrorRes, priceErrorRes = priceErrorRes))
            }
            return
        }

        val item = CatalogItem(
            id = editor.editingId ?: UUID.randomUUID().toString(),
            name = normalizedName,
            price = parsedPrice!!,
            category = editor.category,
        )
        val updatedCatalog = if (editor.isEditing) {
            state.catalog.map { if (it.id == editor.editingId) item else it }
        } else {
            state.catalog + item
        }
        _uiState.update { it.copy(catalogEditor = editor.copy(isSaving = true)) }
        persistCatalogChange(
            updatedCatalog = updatedCatalog,
            onSuccess = {
                _uiState.update {
                    it.copy(
                        catalogEditor = null,
                        catalogSearchQuery = if (editor.isEditing) it.catalogSearchQuery else "",
                    )
                }
                if (!editor.isEditing) {
                    addItem(item)
                }
            },
            onError = {
                _uiState.update { it.copy(catalogEditor = it.catalogEditor?.copy(isSaving = false)) }
            },
        )
    }

    private fun persistCashierPicks(updatedPicks: List<String>) {
        viewModelScope.launch {
            try {
                catalogStore.saveCashierPicks(updatedPicks)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _events.send(CashierEvent.Error(R.string.catalog_save_failed))
            }
        }
    }

    private fun persistCatalogChange(
        updatedCatalog: List<CatalogItem>,
        onSuccess: () -> Unit,
        onError: () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                catalogStore.save(updatedCatalog)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onError()
                _events.send(CashierEvent.Error(R.string.catalog_save_failed))
            }
        }
    }

    private fun normalizeCatalogName(raw: String): String =
        raw.trim().replace(MULTIPLE_SPACES, " ")
}
