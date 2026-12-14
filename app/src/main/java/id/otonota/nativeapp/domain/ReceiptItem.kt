package id.otonota.nativeapp.domain

/**
 * One "Rincian Layanan" row as stored on a receipt.
 *
 * Mirrors the Firestore `items` element `{name, price, qty}` exactly, which is
 * why it carries no catalog id and no category: history is shared with the
 * Flutter app, so the document shape must stay identical (ADR-0003).
 */
data class ReceiptItem(
    val name: String,
    val price: Long,
    val qty: Int,
) {
    val subtotal: Long get() = price * qty
}
