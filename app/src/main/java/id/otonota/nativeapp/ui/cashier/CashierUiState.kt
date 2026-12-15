package id.otonota.nativeapp.ui.cashier

import androidx.annotation.StringRes
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.store.DefaultCatalog
import java.time.LocalDateTime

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
    val catalog: List<CatalogItem> = emptyList(),
    val cashierPickIds: List<String> = emptyList(),
    val catalogSearchQuery: String = "",
    val lines: List<CartLine> = emptyList(),
    val plateNumber: String = "",
    val bikeModel: String = "",
    val customerName: String = "",
    val printerName: String? = null,
    val isPrinting: Boolean = false,
    val isManagingCatalog: Boolean = false,
    val catalogEditor: CatalogEditorState? = null,
    val linePriceEditor: LinePriceEditorState? = null,
    val pendingDeleteItem: CatalogItem? = null,
    val isDeletingCatalogItem: Boolean = false,
) {
    /**
     * Derived, never stored: a printed status field could drift from the saved
     * printer, and "connected" is not a claim this app can make (ADR-0001).
     */
    val printerStatus: PrinterStatus
        get() = if (printerName == null) {
            PrinterStatus.NOT_SELECTED
        } else {
            PrinterStatus.SELECTED
        }
    /** "Total Tagihan": the sum of every line on the receipt. */
    val total: Long get() = lines.sumOf { it.subtotal }

    val itemCount: Int get() = lines.sumOf { it.quantity }

    val isEmpty: Boolean get() = lines.isEmpty()

    /** Ordered up to 6 pinned services shown as cards on the cashier screen. */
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

    /** Selected lines whose services are not currently pinned in Pilihan Kasir. */
    val unpinnedSelectedLines: List<CartLine>
        get() {
            val pickIds = cashierPicks.mapTo(HashSet()) { it.id }
            return lines.filter { it.item.id !in pickIds }
        }

    /** Catalog filtered by the optional search query on the Semua layanan screen. */
    val filteredCatalog: List<CatalogItem>
        get() {
            val query = catalogSearchQuery.trim()
            if (query.isEmpty()) return catalog
            return catalog.filter { it.name.contains(query, ignoreCase = true) }
        }

    /** Pinned items first in display order, followed by the remaining catalog. */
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

    /**
     * The receipt as it stands right now. The on-screen carbon copy and the
     * bytes sent to the printer both come from this one mapping, so the preview
     * cannot disagree with the paper.
     */
    fun draftReceipt(
        id: String = "",
        createdAt: LocalDateTime = LocalDateTime.now(),
    ): Receipt = Receipt(
        id = id,
        createdAt = createdAt,
        items = lines.map { ReceiptItem(it.item.name, it.unitPrice, it.quantity) },
        totalAmount = total,
        customerName = customerName.trim().ifEmpty { null },
        plateNumber = plateNumber.trim().ifEmpty { null },
        vehicleModel = bikeModel.trim().ifEmpty { null },
    )
}
