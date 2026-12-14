package id.otonota.nativeapp.domain

import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

/** History storage seam; the Firestore implementation belongs to ticket #6. */
interface ReceiptRepository {
    suspend fun save(receipt: Receipt)
    fun observeMonth(month: YearMonth): Flow<List<Receipt>>
    suspend fun delete(receiptId: String)
}
