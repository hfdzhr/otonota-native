package id.otonota.nativeapp.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal interface ShopProfileRemote {
    suspend fun fetchShopName(): String?
    fun writeShopName(shopName: String)
}

internal class FirestoreShopProfileRemote(
    private val firestore: FirebaseFirestore,
) : ShopProfileRemote {
    private val document
        get() = firestore.collection(COLLECTION_SETTINGS).document(DOCUMENT_SHOP_PROFILE)

    override suspend fun fetchShopName(): String? = suspendCancellableCoroutine { cont ->
        document.get()
            .addOnSuccessListener { snapshot ->
                if (cont.isActive) {
                    cont.resume(snapshot.getString(FIELD_SHOP_NAME)?.trim()?.ifEmpty { null })
                }
            }
            .addOnFailureListener { error ->
                if (cont.isActive) {
                    cont.resumeWithException(error)
                }
            }
    }

    override fun writeShopName(shopName: String) {
        // Queue into Firestore's persistent local cache without awaiting server ack
        // so saving the shop name remains responsive offline.
        document.set(mapOf(FIELD_SHOP_NAME to shopName), SetOptions.merge())
    }

    companion object {
        const val COLLECTION_SETTINGS = "settings"
        const val DOCUMENT_SHOP_PROFILE = "shop_profile"
        const val FIELD_SHOP_NAME = "shopName"
    }
}

/**
 * Wraps the local [ShopProfileStore] to sync `shopName` with Firestore
 * `settings/shop_profile` as specified in `docs/spec/struk-native-port.md` §5.4.
 */
internal class SyncedShopProfileStore(
    private val local: ShopProfileStore,
    private val hasLocalName: suspend () -> Boolean,
    private val remote: ShopProfileRemote,
) : ShopProfileStore {

    override val profile: Flow<ShopProfile> = local.profile

    override suspend fun save(profile: ShopProfile) {
        val trimmed = profile.shopName.trim()
        require(trimmed.isNotEmpty()) { "Shop name must not be blank" }
        val normalized = profile.copy(
            shopName = trimmed,
            shopAddress = profile.shopAddress.trim(),
            bankName = profile.bankName.trim(),
            bankAccount = profile.bankAccount.trim(),
            bankHolder = profile.bankHolder.trim(),
        )
        local.save(normalized)
        remote.writeShopName(normalized.shopName)
    }

    /**
     * Reads `settings/shop_profile` once at startup to populate the local store
     * when no local shop name has been saved yet.
     */
    suspend fun seedFromRemoteIfEmpty() {
        if (hasLocalName()) return
        val remoteName = try {
            remote.fetchShopName()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } ?: return

        // Re-check before writing in case the user edited the name while the
        // network read was in flight.
        if (!hasLocalName()) {
            val current = local.profile.first()
            local.save(current.copy(shopName = remoteName))
        }
    }
}
