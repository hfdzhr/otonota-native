package id.otonota.nativeapp.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Persisted key names must remain stable after users have saved data. */
internal val CATALOG_KEY = stringPreferencesKey("catalog")
internal val CASHIER_PICKS_KEY = stringPreferencesKey("cashier_picks")

class DataStoreCatalogStore(private val dataStore: DataStore<Preferences>) : CatalogStore {
    constructor(context: Context) : this(context.otoNotaDataStore)

    private val json = Json { ignoreUnknownKeys = true }

    override val catalog: Flow<List<CatalogItem>> = dataStore.data.map { preferences ->
        val stored = preferences[CATALOG_KEY] ?: return@map DefaultCatalog.items
        try {
            json.decodeFromString<List<CatalogItemDto>>(stored).map(CatalogItemDto::toDomain)
        } catch (_: SerializationException) {
            DefaultCatalog.items
        }
    }

    override val cashierPicks: Flow<List<String>> = dataStore.data.map { preferences ->
        val stored = preferences[CASHIER_PICKS_KEY]
        if (stored == null) {
            return@map defaultPicksFor(preferences[CATALOG_KEY])
        }
        try {
            json.decodeFromString<List<String>>(stored)
                .distinct()
                .take(DefaultCatalog.MAX_CASHIER_PICKS)
        } catch (_: SerializationException) {
            defaultPicksFor(preferences[CATALOG_KEY])
        }
    }

    override suspend fun save(items: List<CatalogItem>) {
        val stored = json.encodeToString(items.map(CatalogItemDto::fromDomain))
        dataStore.edit { it[CATALOG_KEY] = stored }
    }

    override suspend fun saveCashierPicks(ids: List<String>) {
        val normalized = ids.distinct().take(DefaultCatalog.MAX_CASHIER_PICKS)
        val stored = json.encodeToString(normalized)
        dataStore.edit { it[CASHIER_PICKS_KEY] = stored }
    }

    private fun defaultPicksFor(storedCatalogJson: String?): List<String> {
        if (storedCatalogJson == null) return DefaultCatalog.defaultCashierPickIds
        val items = try {
            json.decodeFromString<List<CatalogItemDto>>(storedCatalogJson)
        } catch (_: SerializationException) {
            return DefaultCatalog.defaultCashierPickIds
        }
        val itemIds = items.map { it.id }.toSet()
        val matchingDefaults = DefaultCatalog.defaultCashierPickIds.filter { it in itemIds }
        return if (matchingDefaults.isNotEmpty()) {
            matchingDefaults
        } else {
            items.take(DefaultCatalog.MAX_CASHIER_PICKS).map { it.id }
        }
    }
}

@Serializable
private data class CatalogItemDto(
    val id: String,
    val name: String,
    val price: Long,
    val category: String = "OTHER",
) {
    fun toDomain(): CatalogItem = CatalogItem(
        id = id,
        name = name,
        price = price,
        category = ServiceCategory.entries.firstOrNull { it.name == category } ?: ServiceCategory.OTHER,
    )

    companion object {
        fun fromDomain(item: CatalogItem): CatalogItemDto = CatalogItemDto(
            id = item.id,
            name = item.name,
            price = item.price,
            category = item.category.name,
        )
    }
}
