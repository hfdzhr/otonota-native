package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import id.otonota.nativeapp.domain.ShopProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Persisted key names must remain stable after users have saved data. */
internal val SHOP_NAME_KEY = stringPreferencesKey("shop_name")

class DataStoreShopProfileStore(private val dataStore: DataStore<Preferences>) : ShopProfileStore {
    constructor(context: Context) : this(context.otoNotaDataStore)

    override val profile: Flow<ShopProfile> = dataStore.data.map { preferences ->
        ShopProfile(shopName = preferences[SHOP_NAME_KEY] ?: "Bengkel OtoNota")
    }

    suspend fun hasSavedName(): Boolean =
        dataStore.data.first()[SHOP_NAME_KEY]?.isNotBlank() == true

    override suspend fun save(profile: ShopProfile) {
        dataStore.edit { it[SHOP_NAME_KEY] = profile.shopName }
    }
}
