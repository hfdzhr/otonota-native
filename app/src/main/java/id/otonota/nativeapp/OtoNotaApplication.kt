package id.otonota.nativeapp

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import id.otonota.nativeapp.domain.QrisVoiceAnnouncer
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.firestore.FirestoreReceiptRepository
import id.otonota.nativeapp.firestore.FirestoreShopProfileRemote
import id.otonota.nativeapp.firestore.SyncedShopProfileStore
import id.otonota.nativeapp.printer.AndroidPairedPrinterSource
import id.otonota.nativeapp.printer.BluetoothRfcommTransport
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.printer.RfcommReceiptPrinter
import id.otonota.nativeapp.qrisvoice.AndroidQrisVoiceStatusSource
import id.otonota.nativeapp.qrisvoice.AndroidVoiceSpeechEngine
import id.otonota.nativeapp.qrisvoice.QrisPaymentNotificationCoordinator
import id.otonota.nativeapp.qrisvoice.QueuedQrisVoiceAnnouncer
import id.otonota.nativeapp.qrisvoice.QrisVoiceStatusSource
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.DataStoreCatalogStore
import id.otonota.nativeapp.store.DataStorePrinterStore
import id.otonota.nativeapp.store.DataStoreQrisVoiceStore
import id.otonota.nativeapp.store.DataStoreShopProfileStore
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.QrisVoiceStore
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OtoNotaApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val firestore: FirebaseFirestore by lazy {
        FirestoreReceiptRepository.createDefaultFirestore()
    }
    private val localShopProfileStore by lazy { DataStoreShopProfileStore(this) }
    private val syncedShopProfileStore by lazy {
        SyncedShopProfileStore(
            local = localShopProfileStore,
            hasLocalName = localShopProfileStore::hasSavedName,
            remote = FirestoreShopProfileRemote(firestore),
        )
    }

    val catalogStore: CatalogStore by lazy { DataStoreCatalogStore(this) }
    val shopProfileStore: ShopProfileStore get() = syncedShopProfileStore
    val printerStore: PrinterStore by lazy { DataStorePrinterStore(this) }
    val pairedPrinterSource: PairedPrinterSource by lazy { AndroidPairedPrinterSource(this) }
    val receiptRepository: ReceiptRepository by lazy { FirestoreReceiptRepository(firestore) }
    val qrisVoiceStore: QrisVoiceStore by lazy { DataStoreQrisVoiceStore(this) }
    private val voiceSpeechEngine by lazy { AndroidVoiceSpeechEngine(this) }
    val qrisVoiceStatusSource: QrisVoiceStatusSource by lazy {
        AndroidQrisVoiceStatusSource(
            context = this,
            speechEngine = voiceSpeechEngine,
        )
    }
    val qrisVoiceAnnouncer: QrisVoiceAnnouncer by lazy {
        QueuedQrisVoiceAnnouncer(
            speechEngine = voiceSpeechEngine,
            scope = appScope,
            shouldBoostVolume = { qrisVoiceStore.settings.first().autoBoostVolume },
        )
    }
    val qrisNotificationCoordinator: QrisPaymentNotificationCoordinator by lazy {
        QrisPaymentNotificationCoordinator(
            qrisVoiceStore = qrisVoiceStore,
            announcer = qrisVoiceAnnouncer,
        )
    }

    val receiptPrinter: ReceiptPrinter by lazy {
        RfcommReceiptPrinter(
            transport = BluetoothRfcommTransport(this),
            printerAddress = { withContext(Dispatchers.IO) { printerStore.savedPrinter.first()?.address } },
            shopName = { withContext(Dispatchers.IO) { shopProfileStore.profile.first().shopName } },
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            syncedShopProfileStore.seedFromRemoteIfEmpty()
        }
    }
}
