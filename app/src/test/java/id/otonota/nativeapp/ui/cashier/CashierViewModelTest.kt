package id.otonota.nativeapp.ui.cashier

import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.store.CatalogStore
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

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

    private fun viewModel() = CashierViewModel(catalogStore, shopProfileStore, printerStore)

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

    private class FakeCatalogStore(initial: List<CatalogItem>) : CatalogStore {
        val items = MutableStateFlow(initial)
        override val catalog = items

        override suspend fun save(items: List<CatalogItem>) {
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
