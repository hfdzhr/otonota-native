package id.otonota.nativeapp.firestore

import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncedShopProfileStoreTest {

    @Test
    fun `save trims shop name and updates both local and remote`() = runTest {
        val local = FakeLocalShopProfileStore()
        val remote = FakeRemote()
        val store = SyncedShopProfileStore(local, local::hasSavedName, remote)

        store.save(ShopProfile("  Bengkel Maju  "))

        assertEquals(ShopProfile("Bengkel Maju"), store.profile.first())
        assertEquals(listOf("Bengkel Maju"), remote.writtenNames)
    }

    @Test
    fun `seedFromRemoteIfEmpty populates local store when no local name exists`() = runTest {
        val local = FakeLocalShopProfileStore()
        val remote = FakeRemote(nextFetch = "Bengkel Cloud")
        val store = SyncedShopProfileStore(local, local::hasSavedName, remote)

        store.seedFromRemoteIfEmpty()

        assertEquals(ShopProfile("Bengkel Cloud"), store.profile.first())
        assertTrue(remote.writtenNames.isEmpty())
    }

    @Test
    fun `seedFromRemoteIfEmpty skips fetch when local name is already saved`() = runTest {
        val local = FakeLocalShopProfileStore(savedName = "Bengkel Lokal")
        val remote = FakeRemote(nextFetch = "Bengkel Cloud")
        val store = SyncedShopProfileStore(local, local::hasSavedName, remote)

        store.seedFromRemoteIfEmpty()

        assertEquals(0, remote.fetchCount)
        assertEquals(ShopProfile("Bengkel Lokal"), store.profile.first())
    }

    @Test
    fun `seedFromRemoteIfEmpty keeps local default when remote fetch fails`() = runTest {
        val local = FakeLocalShopProfileStore()
        val remote = FakeRemote(throwOnFetch = IllegalStateException("offline"))
        val store = SyncedShopProfileStore(local, local::hasSavedName, remote)

        store.seedFromRemoteIfEmpty()

        assertEquals(ShopProfile("Bengkel OtoNota"), store.profile.first())
    }

    private class FakeLocalShopProfileStore(
        savedName: String? = null,
    ) : ShopProfileStore {
        private var stored: String? = savedName
        private val flow = MutableStateFlow(ShopProfile(savedName ?: "Bengkel OtoNota"))

        override val profile = flow

        fun hasSavedName(): Boolean = !stored.isNullOrBlank()

        override suspend fun save(profile: ShopProfile) {
            stored = profile.shopName
            flow.value = profile
        }
    }

    private class FakeRemote(
        private val nextFetch: String? = null,
        private val throwOnFetch: Throwable? = null,
    ) : ShopProfileRemote {
        var fetchCount = 0
        val writtenNames = mutableListOf<String>()

        override suspend fun fetchShopName(): String? {
            fetchCount += 1
            throwOnFetch?.let { throw it }
            return nextFetch
        }

        override fun writeShopName(shopName: String) {
            writtenNames.add(shopName)
        }
    }
}
