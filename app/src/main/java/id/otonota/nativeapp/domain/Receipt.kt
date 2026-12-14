package id.otonota.nativeapp.domain

import java.time.LocalDateTime

/**
 * A printed receipt, mirroring the Firestore `receipts` document (ADR-0003).
 *
 * [createdAt] is local time without an offset on purpose: the Flutter app
 * writes `DateTime.now().toIso8601String()`, and both apps run in Indonesia,
 * so the history query compares month boundaries as plain ISO strings.
 *
 * `paidAmount` and `changeAmount` exist in the document but are not modelled
 * here: this app never fills them in, so the repository always writes `null`.
 */
data class Receipt(
    val id: String,
    val createdAt: LocalDateTime,
    val items: List<ReceiptItem>,
    val totalAmount: Long,
    val customerName: String? = null,
    val plateNumber: String? = null,
    val vehicleModel: String? = null,
)
