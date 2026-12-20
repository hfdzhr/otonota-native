package id.otonota.nativeapp.ui.settings

import id.otonota.nativeapp.domain.DisplayScale
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.printer.PairedDevicesResult
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.ShopProfileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrinterSettingsViewModelTest {

    private val xantri = SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55")
    private val backup = SavedPrinter("RPP02N", "66:77:88:99:AA:BB")
    private lateinit var printerStore: FakePrinterStore
    private lateinit var pairedPrinterSource: FakePairedPrinterSource
    private lateinit var shopProfileStore: FakeShopProfileStore

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        printerStore = FakePrinterStore()
        pairedPrinterSource = FakePairedPrinterSource(
            PairedDevicesResult.Success(listOf(xantri, backup)),
        )
        shopProfileStore = FakeShopProfileStore(ShopProfile("Bengkel OtoNota"))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = PrinterSettingsViewModel(
        printerStore = printerStore,
        pairedPrinterSource = pairedPrinterSource,
        shopProfileStore = shopProfileStore,
    )

    @Test
    fun `initial state is loading before permission status is reported`() {
        val viewModel = viewModel()

        assertEquals(PairedDevicesStatus.LOADING, viewModel.uiState.value.devicesStatus)
    }

    @Test
    fun `saved printer from store is exposed in state`() {
        printerStore.current.value = xantri
        val viewModel = viewModel()

        assertEquals(xantri, viewModel.uiState.value.savedPrinter)
    }

    @Test
    fun `denied permission requires permission without reading paired devices`() {
        val viewModel = viewModel()

        viewModel.onPermissionStatusChanged(BluetoothPermissionStatus.DENIED)

        val state = viewModel.uiState.value
        assertEquals(PairedDevicesStatus.PERMISSION_REQUIRED, state.devicesStatus)
        assertTrue(state.pairedDevices.isEmpty())
        assertEquals(0, pairedPrinterSource.readCount)
    }

    @Test
    fun `granted or not required permission loads paired devices`() {
        val viewModel = viewModel()

        viewModel.onPermissionStatusChanged(BluetoothPermissionStatus.GRANTED)

        val state = viewModel.uiState.value
        assertEquals(PairedDevicesStatus.READY, state.devicesStatus)
        assertEquals(listOf(xantri, backup), state.pairedDevices)
    }

    @Test
    fun `disabled bluetooth is surfaced in devices status`() {
        pairedPrinterSource.nextResult = PairedDevicesResult.BluetoothDisabled
        val viewModel = viewModel()

        viewModel.onPermissionStatusChanged(BluetoothPermissionStatus.NOT_REQUIRED)

        assertEquals(PairedDevicesStatus.BLUETOOTH_DISABLED, viewModel.uiState.value.devicesStatus)
        assertTrue(viewModel.uiState.value.pairedDevices.isEmpty())
    }

    @Test
    fun `selecting a device saves both name and address to printer store`() {
        val viewModel = viewModel()
        viewModel.onPermissionStatusChanged(BluetoothPermissionStatus.GRANTED)

        viewModel.selectPrinter(xantri)

        assertEquals(xantri, printerStore.current.value)
        assertEquals(xantri, viewModel.uiState.value.savedPrinter)
    }

    @Test
    fun `shop profile from store populates shop name input`() {
        shopProfileStore.current.value = ShopProfile("Bengkel Maju")
        val viewModel = viewModel()

        assertEquals("Bengkel Maju", viewModel.uiState.value.shopNameInput)
        assertEquals("Bengkel Maju", viewModel.uiState.value.savedShopName)
        assertFalse(viewModel.uiState.value.canSaveShopName)
    }

    @Test
    fun `saving shop name trims whitespace and persists to shop profile store`() = runTest {
        val viewModel = viewModel()

        viewModel.updateShopName("  Bengkel Jaya  ")
        assertTrue(viewModel.uiState.value.canSaveShopName)

        viewModel.saveShopName()

        assertEquals(ShopProfile("Bengkel Jaya"), shopProfileStore.current.value)
        assertEquals("Bengkel Jaya", viewModel.uiState.value.shopNameInput)
        assertFalse(viewModel.uiState.value.canSaveShopName)
        assertTrue(viewModel.events.first() is PrinterSettingsEvent.Message)
    }

    @Test
    fun `editing shop name is not overwritten by subsequent store updates`() {
        val viewModel = viewModel()
        viewModel.updateShopName("Draft Baru")

        shopProfileStore.current.value = ShopProfile("Dari Cloud")

        assertEquals("Draft Baru", viewModel.uiState.value.shopNameInput)
        assertEquals("Dari Cloud", viewModel.uiState.value.savedShopName)
    }

    @Test
    fun `blank or unchanged shop name cannot be saved`() {
        val viewModel = viewModel()

        viewModel.updateShopName("   ")
        assertFalse(viewModel.uiState.value.canSaveShopName)
        viewModel.saveShopName()
        assertEquals(0, shopProfileStore.saveCount)

        viewModel.updateShopName("Bengkel OtoNota")
        assertFalse(viewModel.uiState.value.canSaveShopName)
        viewModel.saveShopName()
        assertEquals(0, shopProfileStore.saveCount)
    }

    @Test
    fun `saving bank info and text scale updates shop profile without losing existing fields`() = runTest {
        val viewModel = viewModel()
        viewModel.updateShopAddress("Jl. Pancalan No. 12")
        viewModel.saveShopName()

        viewModel.updateBankName("BCA")
        viewModel.updateBankAccount("1234-5678-90")
        viewModel.updateBankHolder("Pancalan Motor")
        assertEquals("1234567890", viewModel.uiState.value.bankAccountInput)
        assertTrue(viewModel.uiState.value.canSaveBankInfo)

        viewModel.saveBankInfo()
        viewModel.setDisplayScale(DisplayScale.EXTRA_LARGE)

        val saved = shopProfileStore.current.value
        assertEquals("Bengkel OtoNota", saved.shopName)
        assertEquals("Jl. Pancalan No. 12", saved.shopAddress)
        assertEquals("BCA", saved.bankName)
        assertEquals("1234567890", saved.bankAccount)
        assertEquals("Pancalan Motor", saved.bankHolder)
        assertEquals(DisplayScale.EXTRA_LARGE, saved.displayScale)

        viewModel.setDisplayScale(DisplayScale.COMPACT)
        assertEquals(DisplayScale.COMPACT, shopProfileStore.current.value.displayScale)
    }

    private class FakePrinterStore : PrinterStore {
        val current = MutableStateFlow<SavedPrinter?>(null)
        override val savedPrinter = current

        override suspend fun save(printer: SavedPrinter) {
            current.value = printer
        }
    }

    private class FakePairedPrinterSource(
        var nextResult: PairedDevicesResult,
    ) : PairedPrinterSource {
        var readCount = 0

        override fun readPairedPrinters(): PairedDevicesResult {
            readCount += 1
            return nextResult
        }
    }

    private class FakeShopProfileStore(initial: ShopProfile) : ShopProfileStore {
        val current = MutableStateFlow(initial)
        var saveCount = 0
        override val profile = current

        override suspend fun save(profile: ShopProfile) {
            saveCount += 1
            current.value = profile
        }
    }
}
