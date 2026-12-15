package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.CatalogItem
import kotlinx.coroutines.flow.Flow

interface CatalogStore {
    val catalog: Flow<List<CatalogItem>>
    val cashierPicks: Flow<List<String>>
    suspend fun save(items: List<CatalogItem>)
    suspend fun saveCashierPicks(ids: List<String>)
}
