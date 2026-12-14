package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.ShopProfile
import kotlinx.coroutines.flow.Flow

interface ShopProfileStore {
    val profile: Flow<ShopProfile>
    suspend fun save(profile: ShopProfile)
}
