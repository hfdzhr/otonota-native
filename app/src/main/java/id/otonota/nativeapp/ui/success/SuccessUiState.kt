package id.otonota.nativeapp.ui.success

/** Missing, malformed, or negative route totals cannot become a receipt amount. */
fun parseSuccessTotal(raw: String?): Long = raw?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L

/** Uang Diterima and Kembalian are temporary UI values, never receipt data. */
data class SuccessUiState(
    val total: Long,
    val receivedRaw: String = "",
) {
    val received: Long
        get() = when {
            receivedRaw.isEmpty() -> 0L
            else -> receivedRaw.toLongOrNull() ?: Long.MAX_VALUE
        }

    val hasShortfall: Boolean get() = received < total

    val change: Long get() = if (hasShortfall) 0L else received - total
}
