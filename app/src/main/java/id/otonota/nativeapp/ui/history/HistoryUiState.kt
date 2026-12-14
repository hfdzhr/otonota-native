package id.otonota.nativeapp.ui.history

import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.Receipt
import java.time.YearMonth

/** Search only narrows the visible list; totals always come from the whole month. */
data class HistoryUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val receipts: List<Receipt> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val pendingDeleteId: String? = null,
    val isDeleting: Boolean = false,
    val isPrinting: Boolean = false,
    val printError: PrintFailureReason? = null,
    val deleteFailed: Boolean = false,
) {
    val receiptCount: Int get() = receipts.size
    val monthlyTotal: Long get() = receipts.sumOf { it.totalAmount }
    val visibleReceipts: List<Receipt> get() {
        val query = searchQuery.trim()
        return if (query.isEmpty()) receipts else receipts.filter { receipt ->
            listOf(receipt.plateNumber, receipt.customerName, receipt.vehicleModel)
                .any { it?.contains(query, ignoreCase = true) == true }
        }
    }
}
