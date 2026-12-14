package id.otonota.nativeapp

import android.app.Application
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.printer.AndroidPairedPrinterSource
import id.otonota.nativeapp.printer.BluetoothRfcommTransport
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.printer.RfcommReceiptPrinter
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.DataStoreCatalogStore
import id.otonota.nativeapp.store.DataStorePrinterStore
import id.otonota.nativeapp.store.DataStoreShopProfileStore
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class OtoNotaApplication : Application() {
    val catalogStore: CatalogStore by lazy { DataStoreCatalogStore(this) }
    val shopProfileStore: ShopProfileStore by lazy { DataStoreShopProfileStore(this) }
    val printerStore: PrinterStore by lazy { DataStorePrinterStore(this) }
    val pairedPrinterSource: PairedPrinterSource by lazy { AndroidPairedPrinterSource(this) }

    // Firebase is not configured yet. The Firestore adapter is installed in ticket #6.
    var receiptRepository: ReceiptRepository? = null

    val receiptPrinter: ReceiptPrinter by lazy {
        RfcommReceiptPrinter(
            transport = BluetoothRfcommTransport(this),
            printerAddress = { withContext(Dispatchers.IO) { printerStore.savedPrinter.first()?.address } },
            shopName = { withContext(Dispatchers.IO) { shopProfileStore.profile.first().shopName } },
        )
    }
}
