package id.otonota.nativeapp.ui.cashier

import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class CashierViewModelTest {

    private val oil = CatalogItem("oil", "Ganti Oli Mesin", 55_000, ServiceCategory.OIL)
    private val wash = CatalogItem("wash", "Cuci Motor", 15_000, ServiceCategory.WASH)
    private val catalogStore = FakeCatalogStore(listOf(oil, wash))
    private val shopProfileStore = FakeShopProfileStore(ShopProfile("Bengkel OtoNota"))
    private val printerStore = FakePrinterStore()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val receiptPrinter = FakeReceiptPrinter()
    private val receiptRepository = FakeReceiptRepository()

    private fun viewModel() = CashierViewModel(
        catalogStore, shopProfileStore, printerStore, receiptPrinter, receiptRepository,
    )

    @Test
    fun `empty Rincian Layanan rejects print without saving`() = runTest {
        val viewModel = viewModel()

        viewModel.print()

        assertEquals(CashierEvent.Error(R.string.print_empty_cart), viewModel.events.first())
        assertTrue(receiptPrinter.printed.isEmpty())
        assertTrue(receiptRepository.saved.isEmpty())
    }

    @Test
    fun `incomplete Nomor Polisi rejects print and preserves transaction`() = runTest {
        val viewModel = viewModel()
        viewModel.addItem(oil)
        viewModel.updatePlateNumber("B")

        viewModel.print()

        assertEquals(CashierEvent.Error(R.string.print_invalid_plate), viewModel.events.first())
        assertTrue(receiptPrinter.printed.isEmpty())
        assertTrue(receiptRepository.saved.isEmpty())
        assertEquals(1, viewModel.uiState.value.lines.size)
    }

    @Test
    fun `failed print never saves Struk or clears Rincian Layanan`() = runTest {
        val viewModel = viewModel()
        viewModel.addItem(oil)
        viewModel.updateBikeModel("Vario")
        receiptPrinter.result = PrintResult.Failure(PrintFailureReason.TIMEOUT)

        viewModel.print()

        assertEquals(CashierEvent.Error(R.string.printer_timeout), viewModel.events.first())
        assertTrue(receiptRepository.saved.isEmpty())
        assertEquals(1, viewModel.uiState.value.lines.size)
        assertEquals("Vario", viewModel.uiState.value.bikeModel)
        assertEquals(1, receiptPrinter.printed.size)
    }

    @Test
    fun `successful print saves Struk then clears transaction and opens success with Total Tagihan`() = runTest {
        val viewModel = viewModel()
        viewModel.addItem(oil)
        viewModel.addItem(oil)
        viewModel.updatePlateNumber("b1234xyz")
        viewModel.updateBikeModel(" Vario ")
        viewModel.updateCustomerName(" Pak Budi ")
        val before = java.time.LocalDateTime.now().minusSeconds(1)

        viewModel.print()

        assertEquals(CashierEvent.Printed(110_000), viewModel.events.first())
        val receipt = receiptPrinter.printed.single()
        assertEquals(receipt, receiptRepository.saved.single())
        assertEquals(110_000L, receipt.totalAmount)
        assertEquals(listOf(id.otonota.nativeapp.domain.ReceiptItem(oil.name, oil.price, 2)), receipt.items)
        assertEquals("B 1234 XYZ", receipt.plateNumber)
        assertEquals("Vario", receipt.vehicleModel)
        assertEquals("Pak Budi", receipt.customerName)
        assertTrue(receipt.id.isNotBlank())
        assertTrue(!receipt.createdAt.isBefore(before))
        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals("", viewModel.uiState.value.plateNumber)
        assertEquals("", viewModel.uiState.value.bikeModel)
        assertEquals("", viewModel.uiState.value.customerName)
    }

    @Test
    fun `successful print without Firestore still opens success`() = runTest {
        val viewModel = CashierViewModel(catalogStore, shopProfileStore, printerStore, receiptPrinter)
        viewModel.addItem(wash)

        viewModel.print()

        assertEquals(CashierEvent.Printed(15_000), viewModel.events.first())
        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals(null, receiptPrinter.printed.single().customerName)
        assertEquals(null, receiptPrinter.printed.single().plateNumber)
        assertEquals(null, receiptPrinter.printed.single().vehicleModel)
    }

    @Test
    fun `catalog is loaded from the catalog store and updates with it`() {
        val viewModel = viewModel()

        assertEquals(listOf(oil, wash), viewModel.uiState.value.catalog)
        catalogStore.items.value = listOf(wash)
        assertEquals(listOf(wash), viewModel.uiState.value.catalog)
    }

    @Test
    fun `changed shop name appears in state without clearing the cart`() {
        val viewModel = viewModel()
        viewModel.addItem(oil)

        shopProfileStore.current.value = ShopProfile("Bengkel Baru")

        assertEquals("Bengkel Baru", viewModel.uiState.value.shopName)
        assertEquals(1, viewModel.uiState.value.lines.single().quantity)
    }

    @Test
    fun `tapping the same tile twice bumps the existing line`() {
        val viewModel = viewModel()

        viewModel.addItem(oil)
        viewModel.addItem(oil)

        val state = viewModel.uiState.value
        assertEquals(1, state.lines.size)
        assertEquals(2, state.lines.single().quantity)
        assertEquals(110_000L, state.total)
    }

    @Test
    fun `total sums every line`() {
        val viewModel = viewModel()

        viewModel.addItem(oil)
        viewModel.addItem(wash)
        viewModel.addItem(wash)

        assertEquals(85_000L, viewModel.uiState.value.total)
        assertEquals(3, viewModel.uiState.value.itemCount)
    }

    @Test
    fun `decrementing the last unit removes the line`() {
        val viewModel = viewModel()
        viewModel.addItem(oil)

        viewModel.decrement(oil.id)

        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals(0L, viewModel.uiState.value.total)
    }

    @Test
    fun `plate number is normalised as the cashier types`() {
        val viewModel = viewModel()

        viewModel.updatePlateNumber("b1234xyz")

        assertEquals("B 1234 XYZ", viewModel.uiState.value.plateNumber)
    }

    @Test
    fun `clear cart keeps the vehicle data`() {
        val viewModel = viewModel()
        viewModel.addItem(oil)
        viewModel.updateBikeModel("Honda Vario")

        viewModel.clearCart()

        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals("Honda Vario", viewModel.uiState.value.bikeModel)
    }

    @Test
    fun `repository save failure after successful print still clears cart and emits printed`() = runTest {
        receiptRepository.throwOnSave = IllegalStateException("Firestore offline")
        val viewModel = viewModel()
        viewModel.addItem(oil)

        viewModel.print()

        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals(CashierEvent.Printed(oil.price), viewModel.events.first())
    }

    @Test
    fun `saved printer updates pill status to selected and null reverts to not selected`() {
        val viewModel = viewModel()
        assertEquals(PrinterStatus.NOT_SELECTED, viewModel.uiState.value.printerStatus)

        printerStore.current.value = SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55")

        assertEquals("Xantri BT-58D", viewModel.uiState.value.printerName)
        assertEquals(PrinterStatus.SELECTED, viewModel.uiState.value.printerStatus)

        printerStore.current.value = null

        assertEquals(null, viewModel.uiState.value.printerName)
        assertEquals(PrinterStatus.NOT_SELECTED, viewModel.uiState.value.printerStatus)
    }

    @Test
    fun `adding new service appends to Katalog Layanan and auto-adds one unit to Rincian Layanan`() = runTest {
        val viewModel = viewModel()

        viewModel.openAddCatalogItem()
        assertEquals(ServiceCategory.OTHER, viewModel.uiState.value.catalogEditor?.category)
        viewModel.updateCatalogEditorName("Ganti Kampas Rem")
        viewModel.updateCatalogEditorPrice("45000")
        viewModel.updateCatalogEditorCategory(ServiceCategory.SERVICE)
        viewModel.saveCatalogItem()

        val catalog = viewModel.uiState.value.catalog
        assertEquals(3, catalog.size)
        val created = catalog.last()
        assertEquals("Ganti Kampas Rem", created.name)
        assertEquals(45_000L, created.price)
        assertEquals(ServiceCategory.SERVICE, created.category)
        assertTrue(created.id.isNotBlank())
        assertEquals(null, viewModel.uiState.value.catalogEditor)
        assertEquals(1, viewModel.uiState.value.lines.size)
        assertEquals(created, viewModel.uiState.value.lines.single().item)
        assertEquals(1, viewModel.uiState.value.lines.single().quantity)
    }

    @Test
    fun `invalid or duplicate catalog input sets field errors without saving`() = runTest {
        val viewModel = viewModel()
        viewModel.openAddCatalogItem()

        viewModel.updateCatalogEditorName("   ")
        viewModel.updateCatalogEditorPrice("0")
        viewModel.saveCatalogItem()

        assertEquals(R.string.catalog_error_name_empty, viewModel.uiState.value.catalogEditor?.nameErrorRes)
        assertEquals(R.string.catalog_error_price_invalid, viewModel.uiState.value.catalogEditor?.priceErrorRes)
        assertEquals(2, catalogStore.items.value.size)

        viewModel.updateCatalogEditorName("  ganti   OLI  mesin ")
        viewModel.updateCatalogEditorPrice("60000")
        viewModel.saveCatalogItem()

        assertEquals(R.string.catalog_error_name_duplicate, viewModel.uiState.value.catalogEditor?.nameErrorRes)
        assertEquals(null, viewModel.uiState.value.catalogEditor?.priceErrorRes)
        assertEquals(2, catalogStore.items.value.size)
    }

    @Test
    fun `catalog editor caps name at 40 chars and strips non-digits up to 8 digits for price`() {
        val viewModel = viewModel()
        viewModel.openAddCatalogItem()

        viewModel.updateCatalogEditorName("A".repeat(55))
        viewModel.updateCatalogEditorPrice("Rp 123.456.789")

        assertEquals(40, viewModel.uiState.value.catalogEditor?.name?.length)
        assertEquals("12345678", viewModel.uiState.value.catalogEditor?.priceInput)
    }

    @Test
    fun `editing service updates Katalog Layanan in place without changing active Rincian Layanan`() = runTest {
        val viewModel = viewModel()
        viewModel.addItem(oil)
        assertEquals(false, viewModel.uiState.value.isManagingCatalog)

        viewModel.toggleManageCatalog()
        assertEquals(true, viewModel.uiState.value.isManagingCatalog)

        viewModel.openEditCatalogItem(oil)
        val editor = viewModel.uiState.value.catalogEditor!!
        assertEquals(oil.id, editor.editingId)
        assertEquals(oil.name, editor.name)
        assertEquals("55000", editor.priceInput)
        assertEquals(oil.category, editor.category)

        viewModel.updateCatalogEditorPrice("60000")
        viewModel.updateCatalogEditorCategory(ServiceCategory.SERVICE)
        viewModel.saveCatalogItem()

        val updated = viewModel.uiState.value.catalog
        assertEquals(2, updated.size)
        assertEquals(CatalogItem("oil", "Ganti Oli Mesin", 60_000L, ServiceCategory.SERVICE), updated.first())
        assertEquals(wash, updated.last())
        assertEquals(null, viewModel.uiState.value.catalogEditor)
        // Active cart line preserves original snapshot (price 55_000, not 60_000).
        assertEquals(oil, viewModel.uiState.value.lines.single().item)
        assertEquals(1, viewModel.uiState.value.lines.single().quantity)

        viewModel.toggleManageCatalog()
        assertEquals(false, viewModel.uiState.value.isManagingCatalog)
    }

    @Test
    fun `deleting service requires confirmation, allows empty Katalog Layanan, and keeps active Rincian Layanan`() = runTest {
        val viewModel = viewModel()
        viewModel.addItem(oil)

        viewModel.requestDeleteCatalogItem(oil)
        assertEquals(oil, viewModel.uiState.value.pendingDeleteItem)
        viewModel.cancelDeleteCatalogItem()
        assertEquals(null, viewModel.uiState.value.pendingDeleteItem)
        assertEquals(2, viewModel.uiState.value.catalog.size)

        viewModel.requestDeleteCatalogItem(oil)
        viewModel.confirmDeleteCatalogItem()
        assertEquals(null, viewModel.uiState.value.pendingDeleteItem)
        assertEquals(listOf(wash), viewModel.uiState.value.catalog)
        assertEquals(oil, viewModel.uiState.value.lines.single().item)

        viewModel.requestDeleteCatalogItem(wash)
        viewModel.confirmDeleteCatalogItem()
        assertTrue(viewModel.uiState.value.catalog.isEmpty())
        assertEquals(false, viewModel.uiState.value.isManagingCatalog)
    }

    @Test
    fun `editing service rejects duplicate name of another item and save failure emits error`() = runTest {
        val viewModel = viewModel()
        viewModel.openEditCatalogItem(oil)
        viewModel.updateCatalogEditorName("cuci motor")
        viewModel.saveCatalogItem()

        assertEquals(R.string.catalog_error_name_duplicate, viewModel.uiState.value.catalogEditor?.nameErrorRes)

        viewModel.updateCatalogEditorName("Ganti Oli Spesial")
        catalogStore.throwOnSave = IllegalStateException("disk full")
        viewModel.saveCatalogItem()

        assertEquals(CashierEvent.Error(R.string.catalog_save_failed), viewModel.events.first())
        assertEquals(false, viewModel.uiState.value.catalogEditor?.isSaving)

        viewModel.dismissCatalogEditor()
        assertEquals(null, viewModel.uiState.value.catalogEditor)
    }

    private class FakeReceiptPrinter : ReceiptPrinter {
        val printed = mutableListOf<Receipt>()
        var result: PrintResult = PrintResult.Success
        override suspend fun print(receipt: Receipt, reprintAt: LocalDateTime?): PrintResult {
            printed += receipt
            return result
        }
    }

    private class FakeReceiptRepository : ReceiptRepository {
        val saved = mutableListOf<Receipt>()
        var throwOnSave: Throwable? = null
        override suspend fun save(receipt: Receipt) {
            throwOnSave?.let { throw it }
            saved += receipt
        }

        override fun observeMonth(month: YearMonth): Flow<List<Receipt>> = emptyFlow()

        override suspend fun delete(receiptId: String) = Unit
    }

    private class FakeCatalogStore(initial: List<CatalogItem>) : CatalogStore {
        val items = MutableStateFlow(initial)
        var throwOnSave: Throwable? = null
        override val catalog = items

        override suspend fun save(items: List<CatalogItem>) {
            throwOnSave?.let { throw it }
            this.items.value = items
        }
    }

    private class FakeShopProfileStore(initial: ShopProfile) : ShopProfileStore {
        val current = MutableStateFlow(initial)
        override val profile = current

        override suspend fun save(profile: ShopProfile) {
            current.value = profile
        }
    }

    private class FakePrinterStore(initial: SavedPrinter? = null) : PrinterStore {
        val current = MutableStateFlow(initial)
        override val savedPrinter = current

        override suspend fun save(printer: SavedPrinter) {
            current.value = printer
        }
    }
}
