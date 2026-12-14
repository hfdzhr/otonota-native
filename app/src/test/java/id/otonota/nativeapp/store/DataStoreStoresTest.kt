package id.otonota.nativeapp.store

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.domain.ShopProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreStoresTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun `saved catalog round trips with every field`() = runTest {
        val dataStore = newDataStore()
        val store = DataStoreCatalogStore(dataStore)
        val items = listOf(
            CatalogItem("oil", "Ganti Oli Mesin", 55_000, ServiceCategory.OIL),
            CatalogItem("wash", "Cuci Motor", 15_000, ServiceCategory.WASH),
        )

        store.save(items)

        assertEquals(items, store.catalog.first())
    }

    @Test
    fun `unknown or missing category falls back to other`() = runTest {
        val dataStore = newDataStore()
        dataStore.edit {
            it[CATALOG_KEY] = """[{"id":"old","name":"Servis Lama","price":12000,"category":"UNKNOWN"},{"id":"missing","name":"Servis Baru","price":15000}]"""
        }

        val items = DataStoreCatalogStore(dataStore).catalog.first()

        assertEquals(2, items.size)
        assertTrue(items.all { it.category == ServiceCategory.OTHER })
    }

    @Test
    fun `corrupted catalog json returns first run defaults without throwing`() = runTest {
        val dataStore = newDataStore()
        dataStore.edit { it[CATALOG_KEY] = "[broken" }

        assertEquals(DefaultCatalog.items, DataStoreCatalogStore(dataStore).catalog.first())
    }

    @Test
    fun `missing keys use first run defaults and a saved empty catalog remains empty`() = runTest {
        val dataStore = newDataStore()
        val catalogStore = DataStoreCatalogStore(dataStore)
        val profileStore = DataStoreShopProfileStore(dataStore)

        assertEquals(DefaultCatalog.items, catalogStore.catalog.first())
        assertEquals(ShopProfile("Bengkel OtoNota"), profileStore.profile.first())
        catalogStore.save(emptyList())
        assertEquals(emptyList<CatalogItem>(), catalogStore.catalog.first())
    }

    @Test
    fun `saved shop name round trips`() = runTest {
        val store = DataStoreShopProfileStore(newDataStore())
        val profile = ShopProfile("Bengkel Baru")

        store.save(profile)

        assertEquals(profile, store.profile.first())
    }

    @Test
    fun `persistent key names stay catalog and shop name`() {
        assertEquals("catalog", CATALOG_KEY.name)
        assertEquals("shop_name", SHOP_NAME_KEY.name)
    }

    private fun kotlinx.coroutines.test.TestScope.newDataStore() = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { temporaryFolder.root.resolve("otonota.preferences_pb") },
    )
}
