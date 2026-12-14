package id.otonota.nativeapp.ui.cashier

import androidx.annotation.StringRes
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.ServiceCategory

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

data class CashierUiState(
    val shopName: String = "",
    val catalog: List<CatalogItem> = emptyList(),
    val lines: List<CartLine> = emptyList(),
    val plateNumber: String = "",
    val bikeModel: String = "",
    val customerName: String = "",
    val printerName: String? = null,
    val isPrinting: Boolean = false,
    val isManagingCatalog: Boolean = false,
    val catalogEditor: CatalogEditorState? = null,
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

    fun quantityOf(itemId: String): Int =
        lines.firstOrNull { it.item.id == itemId }?.quantity ?: 0
}
