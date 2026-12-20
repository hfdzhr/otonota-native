package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import id.otonota.nativeapp.domain.DisplayScale
import id.otonota.nativeapp.domain.ShopProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Persisted key names must remain stable after users have saved data. */
internal val SHOP_NAME_KEY = stringPreferencesKey("shop_name")
internal val SHOP_ADDRESS_KEY = stringPreferencesKey("shop_address")
internal val BANK_NAME_KEY = stringPreferencesKey("bank_name")
internal val BANK_ACCOUNT_KEY = stringPreferencesKey("bank_account")
internal val BANK_HOLDER_KEY = stringPreferencesKey("bank_holder")
internal val DISPLAY_SCALE_KEY = stringPreferencesKey("display_scale")
internal val LARGE_TEXT_MODE_KEY = booleanPreferencesKey("large_text_mode")

class DataStoreShopProfileStore(private val dataStore: DataStore<Preferences>) : ShopProfileStore {
    constructor(context: Context) : this(context.otoNotaDataStore)

    override val profile: Flow<ShopProfile> = dataStore.data.map { preferences ->
        val rawScale = preferences[DISPLAY_SCALE_KEY]
        val scale = rawScale?.let { name ->
            DisplayScale.entries.firstOrNull { it.name == name }
        } ?: if (preferences[LARGE_TEXT_MODE_KEY] == true) {
            DisplayScale.LARGE
        } else {
            DisplayScale.STANDARD
        }

        ShopProfile(
            shopName = preferences[SHOP_NAME_KEY] ?: "Bengkel OtoNota",
            shopAddress = preferences[SHOP_ADDRESS_KEY] ?: "",
            bankName = preferences[BANK_NAME_KEY] ?: "",
            bankAccount = preferences[BANK_ACCOUNT_KEY] ?: "",
            bankHolder = preferences[BANK_HOLDER_KEY] ?: "",
            displayScale = scale,
        )
    }

    suspend fun hasSavedName(): Boolean =
        dataStore.data.first()[SHOP_NAME_KEY]?.isNotBlank() == true

    override suspend fun save(profile: ShopProfile) {
        dataStore.edit {
            it[SHOP_NAME_KEY] = profile.shopName
            it[SHOP_ADDRESS_KEY] = profile.shopAddress
            it[BANK_NAME_KEY] = profile.bankName
            it[BANK_ACCOUNT_KEY] = profile.bankAccount
            it[BANK_HOLDER_KEY] = profile.bankHolder
            it[DISPLAY_SCALE_KEY] = profile.displayScale.name
            it[LARGE_TEXT_MODE_KEY] = profile.displayScale == DisplayScale.LARGE ||
                profile.displayScale == DisplayScale.EXTRA_LARGE
        }
    }
}
