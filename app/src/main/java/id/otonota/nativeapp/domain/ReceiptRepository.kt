package id.otonota.nativeapp.domain

/** Persistence seam; the Firestore adapter will be wired when Firebase is configured. */
interface ReceiptRepository {
    suspend fun save(receipt: Receipt)
}
