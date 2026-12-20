package id.otonota.nativeapp.domain

import java.time.LocalDateTime

/**
 * A printed receipt, mirroring the Firestore `receipts` document (ADR-0003).
 *
 * [createdAt] is local time without an offset on purpose: the Flutter app
 * writes `DateTime.now().toIso8601String()`, and both apps run in Indonesia,
 * so the history query compares month boundaries as plain ISO strings.
 */
data class Receipt(
    val id: String,
    val createdAt: LocalDateTime,
    val items: List<ReceiptItem>,
    val totalAmount: Long,
    val customerName: String? = null,
    val plateNumber: String? = null,
    val vehicleModel: String? = null,
    val customerPhone: String? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val bankName: String? = null,
    val paidAmount: Long? = null,
    val changeAmount: Long? = null,
)
