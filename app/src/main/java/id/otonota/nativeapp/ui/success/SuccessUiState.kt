package id.otonota.nativeapp.ui.success

import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.Receipt
import java.time.LocalDateTime

fun parseSuccessTotal(raw: String?): Long = raw?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L

data class SuccessUiState(
    val total: Long,
    val receivedRaw: String = "",
    val receipt: Receipt? = null,
    val shopName: String = "",
    val shopAddress: String = "",
    val reprintAt: LocalDateTime? = null,
    val isPrinting: Boolean = false,
    val printError: PrintFailureReason? = null,
) {
    val received: Long
        get() = when {
            receivedRaw.isEmpty() -> 0L
            else -> receivedRaw.toLongOrNull() ?: Long.MAX_VALUE
        }

    val hasShortfall: Boolean get() = received < total

    val change: Long get() = if (hasShortfall) 0L else received - total
}
