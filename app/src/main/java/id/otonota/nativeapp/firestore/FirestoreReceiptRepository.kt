package id.otonota.nativeapp.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.YearMonth

/**
 * Firestore-backed [ReceiptRepository] targeting the shared `receipts`
 * collection without authentication (ADR-0003).
 */
class FirestoreReceiptRepository(
    private val firestore: FirebaseFirestore,
) : ReceiptRepository {

    private val collection
        get() = firestore.collection(ReceiptFirestoreMapper.COLLECTION_RECEIPTS)

    override suspend fun save(receipt: Receipt) {
        require(receipt.id.isNotBlank()) { "Receipt id must not be blank" }
        val payload = ReceiptFirestoreMapper.toDocumentMap(receipt)
        // Queue into Firestore's persistent local cache without awaiting server
        // ack so offline printing transitions straight to the Success screen.
        collection.document(receipt.id).set(payload)
    }

    override fun observeMonth(month: YearMonth): Flow<List<Receipt>> = callbackFlow {
        val (start, end) = ReceiptFirestoreMapper.monthBounds(month)
        val registration = collection
            .whereGreaterThanOrEqualTo(ReceiptFirestoreMapper.FIELD_CREATED_AT, start)
            .whereLessThan(ReceiptFirestoreMapper.FIELD_CREATED_AT, end)
            .orderBy(ReceiptFirestoreMapper.FIELD_CREATED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val receipts = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { ReceiptFirestoreMapper.fromDocumentMap(doc.id, it) }
                }.orEmpty()
                trySend(receipts)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun delete(receiptId: String) {
        require(receiptId.isNotBlank()) { "Receipt id must not be blank" }
        // Queue hard delete locally (ADR-0003) without blocking offline callers.
        collection.document(receiptId).delete()
    }

    companion object {
        fun createDefaultFirestore(): FirebaseFirestore =
            FirebaseFirestore.getInstance().apply {
                firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
            }
    }
}
