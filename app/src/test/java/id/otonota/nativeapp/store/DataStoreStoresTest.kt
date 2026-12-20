package id.otonota.nativeapp.store

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.DisplayScale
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
        val profile = ShopProfile(
            shopName = "Bengkel Baru",
            shopAddress = "Jl. Merdeka 1",
            bankName = "BCA",
            bankAccount = "1234567890",
            bankHolder = "Bengkel Baru",
            displayScale = DisplayScale.COMPACT,
        )

        store.save(profile)

        assertEquals(profile, store.profile.first())
    }

    @Test
    fun `legacy large text preference migrates to large display scale when display scale key absent`() = runTest {
        val dataStore = newDataStore("legacy_scale.preferences_pb")
        dataStore.edit { it[LARGE_TEXT_MODE_KEY] = true }

        val profile = DataStoreShopProfileStore(dataStore).profile.first()

        assertEquals(DisplayScale.LARGE, profile.displayScale)
    }

    @Test
    fun `persistent key names stay catalog and shop name`() {
        assertEquals("catalog", CATALOG_KEY.name)
        assertEquals("cashier_picks", CASHIER_PICKS_KEY.name)
        assertEquals("shop_name", SHOP_NAME_KEY.name)
    }

    @Test
    fun `cashier picks use default ids when absent and round trip custom order`() = runTest {
        val store = DataStoreCatalogStore(newDataStore("picks_custom.preferences_pb"))

        assertEquals(DefaultCatalog.defaultCashierPickIds, store.cashierPicks.first())

        val custom = listOf("wash", "oil-engine", "tire-patch")
        store.saveCashierPicks(custom)
        assertEquals(custom, store.cashierPicks.first())
    }

    @Test
    fun `saved empty cashier picks remain empty instead of reverting to defaults`() = runTest {
        val store = DataStoreCatalogStore(newDataStore("picks_empty.preferences_pb"))

        store.saveCashierPicks(emptyList())

        assertEquals(emptyList<String>(), store.cashierPicks.first())
    }

    @Test
    fun `cashier picks deduplicate and cap at six`() = runTest {
        val store = DataStoreCatalogStore(newDataStore("picks_cap.preferences_pb"))

        store.saveCashierPicks(listOf("a", "b", "a", "c", "d", "e", "f", "g"))

        assertEquals(listOf("a", "b", "c", "d", "e", "f"), store.cashierPicks.first())
    }

    @Test
    fun `corrupted cashier picks json falls back to defaults without throwing`() = runTest {
        val dataStore = newDataStore("picks_corrupt.preferences_pb")
        dataStore.edit { it[CASHIER_PICKS_KEY] = "{broken" }

        assertEquals(DefaultCatalog.defaultCashierPickIds, DataStoreCatalogStore(dataStore).cashierPicks.first())
    }

    private fun kotlinx.coroutines.test.TestScope.newDataStore(
        fileName: String = "otonota.preferences_pb",
    ) = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { temporaryFolder.root.resolve(fileName) },
    )
}
