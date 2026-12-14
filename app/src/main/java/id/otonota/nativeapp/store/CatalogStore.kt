package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.CatalogItem
import kotlinx.coroutines.flow.Flow

interface CatalogStore {
    val catalog: Flow<List<CatalogItem>>
    suspend fun save(items: List<CatalogItem>)
}
