package id.otonota.nativeapp.domain

import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

/**
 * Persistence contract for printed receipts (`receipts` collection in Firestore
 * per ADR-0003).
 *
 * Mapping to/from the Flutter-compatible Firestore document shape
 * (`{name, price, qty}`, `paidAmount = null`, `changeAmount = null`) lives in
 * the repository implementation, not in domain models.
 */
interface ReceiptRepository {
    suspend fun save(receipt: Receipt)
    fun observeMonth(month: YearMonth): Flow<List<Receipt>>
    suspend fun delete(receiptId: String)
}
