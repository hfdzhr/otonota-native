package id.otonota.nativeapp.ui.settings

import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.printer.PairedDevicesResult
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.store.PrinterStore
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
class PrinterSettingsViewModelTest {

    private val xantri = SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55")
    private val backup = SavedPrinter("RPP02N", "66:77:88:99:AA:BB")
    private lateinit var printerStore: FakePrinterStore
    private lateinit var pairedPrinterSource: FakePairedPrinterSource

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        printerStore = FakePrinterStore()
        pairedPrinterSource = FakePairedPrinterSource(
            PairedDevicesResult.Success(listOf(xantri, backup)),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = PrinterSettingsViewModel(printerStore, pairedPrinterSource)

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
}
