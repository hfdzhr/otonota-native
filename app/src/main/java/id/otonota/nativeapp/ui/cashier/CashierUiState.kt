package id.otonota.nativeapp.ui.cashier

import androidx.annotation.StringRes
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.store.DefaultCatalog
import java.time.LocalDateTime

enum class CashierCatalogTab {
    PICKS,
    ALL,
}

data class CatalogEditorState(
    val editingId: String? = null,
    val name: String = "",
    val priceInput: String = "",
    val category: ServiceCategory = ServiceCategory.OTHER,
    @param:StringRes val nameErrorRes: Int? = null,
    @param:StringRes val priceErrorRes: Int? = null,
    val isSaving: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null
    val parsedPrice: Long? get() = priceInput.toLongOrNull()
    val isNameLongForThermal: Boolean get() = name.trim().length > THERMAL_NAME_WARNING_THRESHOLD

    companion object {
        const val MAX_NAME_LENGTH = 40
        const val MAX_PRICE_DIGITS = 8
        const val THERMAL_NAME_WARNING_THRESHOLD = 20
    }
}

data class LinePriceEditorState(
    val itemId: String,
    val priceInput: String,
    @param:StringRes val priceErrorRes: Int? = null,
) {
    val parsedPrice: Long? get() = priceInput.toLongOrNull()
}

data class CashierUiState(
    val shopName: String = "",
    val shopAddress: String = "",
    val bankName: String = "",
    val bankAccount: String = "",
    val bankHolder: String = "",
    val catalog: List<CatalogItem> = emptyList(),
    val cashierPickIds: List<String> = emptyList(),
    val catalogSearchQuery: String = "",
    val catalogTab: CashierCatalogTab = CashierCatalogTab.PICKS,
    val lines: List<CartLine> = emptyList(),
    val plateNumber: String = "",
    val bikeModel: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val cashReceivedRaw: String = "",
    val printerName: String? = null,
    val isPrinting: Boolean = false,
    val isManagingCatalog: Boolean = false,
    val catalogEditor: CatalogEditorState? = null,
    val linePriceEditor: LinePriceEditorState? = null,
    val pendingDeleteItem: CatalogItem? = null,
    val isDeletingCatalogItem: Boolean = false,
    val lastPrintedReceipt: Receipt? = null,
) {
    val printerStatus: PrinterStatus
        get() = if (printerName == null) {
            PrinterStatus.NOT_SELECTED
        } else {
            PrinterStatus.SELECTED
        }

    val total: Long get() = lines.sumOf { it.subtotal }

    val itemCount: Int get() = lines.sumOf { it.quantity }

    val isEmpty: Boolean get() = lines.isEmpty()

    val hasVehicleInput: Boolean
        get() = plateNumber.isNotBlank() || bikeModel.isNotBlank() || customerName.isNotBlank()

    val cashReceived: Long
        get() = if (cashReceivedRaw.isEmpty()) 0L else cashReceivedRaw.toLongOrNull() ?: Long.MAX_VALUE

    val hasCashShortfall: Boolean
        get() = paymentMethod == PaymentMethod.CASH && cashReceived < total

    val cashChange: Long
        get() = if (hasCashShortfall) 0L else cashReceived - total

    val cashierPicks: List<CatalogItem>
        get() {
            val byId = catalog.associateBy { it.id }
            return cashierPickIds
                .asSequence()
                .distinct()
                .mapNotNull { byId[it] }
                .take(DefaultCatalog.MAX_CASHIER_PICKS)
                .toList()
        }

    val unpinnedSelectedLines: List<CartLine>
        get() {
            val pickIds = cashierPicks.mapTo(HashSet()) { it.id }
            return lines.filter { it.item.id !in pickIds }
        }

    val filteredCatalog: List<CatalogItem>
        get() {
            val query = catalogSearchQuery.trim()
            if (query.isEmpty()) return catalog
            return catalog.filter { it.name.contains(query, ignoreCase = true) }
        }

    /** Catalog displayed inline on Cashier screen: search overrides tab selection. */
    val visibleCashierCatalog: List<CatalogItem>
        get() {
            val query = catalogSearchQuery.trim()
            if (query.isNotEmpty()) {
                return catalog.filter { it.name.contains(query, ignoreCase = true) }
            }
            return when (catalogTab) {
                CashierCatalogTab.PICKS -> cashierPicks + unpinnedSelectedLines.map { it.item }
                CashierCatalogTab.ALL -> orderedCatalogForPicks
            }
        }

    val orderedCatalogForPicks: List<CatalogItem>
        get() {
            val picks = cashierPicks
            val pickIds = picks.mapTo(HashSet()) { it.id }
            return picks + catalog.filter { it.id !in pickIds }
        }

    fun pickPositionOf(itemId: String): Int? =
        cashierPicks.indexOfFirst { it.id == itemId }.takeIf { it >= 0 }

    fun lineOf(itemId: String): CartLine? = lines.firstOrNull { it.item.id == itemId }

    fun quantityOf(itemId: String): Int = lineOf(itemId)?.quantity ?: 0

    fun draftReceipt(
        id: String = "",
        createdAt: LocalDateTime = LocalDateTime.now(),
    ): Receipt {
        val paid = when {
            paymentMethod == PaymentMethod.CASH && cashReceivedRaw.isNotEmpty() -> cashReceived
            paymentMethod != PaymentMethod.CASH -> total
            else -> null
        }
        val change = if (paymentMethod == PaymentMethod.CASH && paid != null) {
            (paid - total).coerceAtLeast(0L)
        } else {
            null
        }
        return Receipt(
            id = id,
            createdAt = createdAt,
            items = lines.map { ReceiptItem(it.item.name, it.unitPrice, it.quantity) },
            totalAmount = total,
            customerName = customerName.trim().ifEmpty { null },
            plateNumber = plateNumber.trim().ifEmpty { null },
            vehicleModel = bikeModel.trim().ifEmpty { null },
            customerPhone = customerPhone.trim().ifEmpty { null },
            paymentMethod = paymentMethod,
            bankName = if (paymentMethod == PaymentMethod.TRANSFER) bankName.trim().ifEmpty { null } else null,
            paidAmount = paid,
            changeAmount = change,
        )
    }
}
