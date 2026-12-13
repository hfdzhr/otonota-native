package id.otonota.nativeapp.ui.cashier

import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.SampleCatalog

data class CashierUiState(
    // Shop Profile persistence arrives with the settings ticket; until then the
    // app bar shows this placeholder name.
    val shopName: String = "Bengkel OtoNota",
    val catalog: List<CatalogItem> = SampleCatalog.items,
    val lines: List<CartLine> = emptyList(),
    val plateNumber: String = "",
    val bikeModel: String = "",
    val customerName: String = "",
    val printerName: String? = null,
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
