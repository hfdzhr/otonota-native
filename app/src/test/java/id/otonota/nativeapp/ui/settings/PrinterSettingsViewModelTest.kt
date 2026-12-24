package id.otonota.nativeapp.ui.settings

import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.DisplayScale
import id.otonota.nativeapp.domain.IndonesianVoiceStatus
import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisNotificationDiagnosticResult
import id.otonota.nativeapp.domain.QrisNotificationIgnoreReason
import id.otonota.nativeapp.domain.QrisVoiceAnnouncer
import id.otonota.nativeapp.domain.QrisVoiceEnvironment
import id.otonota.nativeapp.domain.QrisVoiceSettings
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.domain.ShopProfile
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.printer.PairedDevicesResult
import id.otonota.nativeapp.printer.PairedPrinterSource
import id.otonota.nativeapp.qrisvoice.QrisVoiceStatusSource
import id.otonota.nativeapp.store.PrinterStore
import id.otonota.nativeapp.store.QrisVoiceStore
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
    private lateinit var qrisVoiceStore: FakeQrisVoiceStore
    private lateinit var qrisVoiceStatusSource: FakeQrisVoiceStatusSource
    private lateinit var qrisVoiceAnnouncer: FakeQrisVoiceAnnouncer

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        printerStore = FakePrinterStore()
        pairedPrinterSource = FakePairedPrinterSource(
            PairedDevicesResult.Success(listOf(xantri, backup)),
        )
        shopProfileStore = FakeShopProfileStore(ShopProfile("Bengkel OtoNota"))
        qrisVoiceStore = FakeQrisVoiceStore()
        qrisVoiceStatusSource = FakeQrisVoiceStatusSource(
            QrisVoiceEnvironment(
                voiceStatus = IndonesianVoiceStatus.READY,
                isMediaVolumeZero = false,
            ),
        )
        qrisVoiceAnnouncer = FakeQrisVoiceAnnouncer()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = PrinterSettingsViewModel(
        printerStore = printerStore,
        pairedPrinterSource = pairedPrinterSource,
        shopProfileStore = shopProfileStore,
        qrisVoiceStore = qrisVoiceStore,
        qrisVoiceStatusSource = qrisVoiceStatusSource,
        qrisVoiceAnnouncer = qrisVoiceAnnouncer,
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

    @Test
    fun `qris voice toggle reflects store and persists updates`() {
        qrisVoiceStore.current.value = QrisVoiceSettings(enabled = true)
        val viewModel = viewModel()

        assertTrue(viewModel.uiState.value.qrisVoiceEnabled)

        viewModel.setQrisVoiceEnabled(false)

        assertFalse(qrisVoiceStore.current.value.enabled)
        assertFalse(viewModel.uiState.value.qrisVoiceEnabled)
    }

    @Test
    fun `qris voice auto boost reflects store and persists updates`() {
        qrisVoiceStore.current.value = QrisVoiceSettings(autoBoostVolume = true)
        val viewModel = viewModel()

        assertTrue(viewModel.uiState.value.qrisVoiceAutoBoost)

        viewModel.setQrisVoiceAutoBoost(false)

        assertFalse(qrisVoiceStore.current.value.autoBoostVolume)
        assertFalse(viewModel.uiState.value.qrisVoiceAutoBoost)
    }

    @Test
    fun `qris voice readiness and zero media volume warning reflect status source`() {
        qrisVoiceStatusSource.nextEnvironment = QrisVoiceEnvironment(
            voiceStatus = IndonesianVoiceStatus.MISSING_DATA,
            isMediaVolumeZero = true,
        )
        val viewModel = viewModel()

        assertEquals(IndonesianVoiceStatus.MISSING_DATA, viewModel.uiState.value.qrisVoiceStatus)
        assertTrue(viewModel.uiState.value.isMediaVolumeZero)

        qrisVoiceStatusSource.nextEnvironment = QrisVoiceEnvironment(
            voiceStatus = IndonesianVoiceStatus.READY,
            isMediaVolumeZero = false,
        )
        viewModel.refreshQrisVoiceEnvironment()

        assertEquals(IndonesianVoiceStatus.READY, viewModel.uiState.value.qrisVoiceStatus)
        assertFalse(viewModel.uiState.value.isMediaVolumeZero)
    }

    @Test
    fun `notification access status reflects status source on init and refresh`() {
        qrisVoiceStatusSource.nextEnvironment = QrisVoiceEnvironment(
            voiceStatus = IndonesianVoiceStatus.READY,
            isMediaVolumeZero = false,
            hasNotificationAccess = false,
        )
        val viewModel = viewModel()

        assertFalse(viewModel.uiState.value.hasNotificationAccess)

        qrisVoiceStatusSource.nextEnvironment = QrisVoiceEnvironment(
            voiceStatus = IndonesianVoiceStatus.READY,
            isMediaVolumeZero = false,
            hasNotificationAccess = true,
        )
        viewModel.refreshQrisVoiceEnvironment()

        assertTrue(viewModel.uiState.value.hasNotificationAccess)
    }

    @Test
    fun `tapping test qris voice queues sample announcement even when feature is off`() {
        val viewModel = viewModel()

        viewModel.testQrisVoice()
        viewModel.testQrisVoice()

        assertEquals(listOf(55_000L, 55_000L), qrisVoiceAnnouncer.enqueuedAmounts)
    }

    @Test
    fun `tapping test qris voice when tts engine unavailable emits message without enqueuing`() = runTest {
        qrisVoiceStatusSource.nextEnvironment = QrisVoiceEnvironment(
            voiceStatus = IndonesianVoiceStatus.ENGINE_UNAVAILABLE,
            isMediaVolumeZero = false,
        )
        val viewModel = viewModel()

        viewModel.testQrisVoice()

        assertTrue(qrisVoiceAnnouncer.enqueuedAmounts.isEmpty())
        assertEquals(
            PrinterSettingsEvent.Message(R.string.qris_voice_tts_unavailable),
            viewModel.events.first(),
        )
    }

    @Test
    fun `tapping test qris voice with zero media volume refreshes state warns user and still enqueues`() = runTest {
        val viewModel = viewModel()
        qrisVoiceStatusSource.nextEnvironment = QrisVoiceEnvironment(
            voiceStatus = IndonesianVoiceStatus.READY,
            isMediaVolumeZero = true,
        )

        viewModel.testQrisVoice()

        assertTrue(viewModel.uiState.value.isMediaVolumeZero)
        assertEquals(listOf(55_000L), qrisVoiceAnnouncer.enqueuedAmounts)
        assertEquals(
            PrinterSettingsEvent.Message(R.string.qris_voice_volume_zero_toast),
            viewModel.events.first(),
        )
    }

    @Test
    fun `failed qris voice toggle reverts state and emits error message`() = runTest {
        qrisVoiceStore.failNextSave = true
        val viewModel = viewModel()

        viewModel.setQrisVoiceEnabled(true)

        assertFalse(viewModel.uiState.value.qrisVoiceEnabled)
        assertFalse(qrisVoiceStore.current.value.enabled)
        assertEquals(
            PrinterSettingsEvent.Message(R.string.qris_voice_save_failed),
            viewModel.events.first(),
        )
    }

    @Test
    fun `failed qris voice auto boost toggle reverts state and emits error message`() = runTest {
        qrisVoiceStore.failNextSave = true
        val viewModel = viewModel()

        viewModel.setQrisVoiceAutoBoost(true)

        assertFalse(viewModel.uiState.value.qrisVoiceAutoBoost)
        assertFalse(qrisVoiceStore.current.value.autoBoostVolume)
        assertEquals(
            PrinterSettingsEvent.Message(R.string.qris_voice_save_failed),
            viewModel.events.first(),
        )
    }

    @Test
    fun `environment check exception falls back to engine unavailable`() {
        qrisVoiceStatusSource.shouldThrow = true
        val viewModel = viewModel()

        assertEquals(IndonesianVoiceStatus.ENGINE_UNAVAILABLE, viewModel.uiState.value.qrisVoiceStatus)
    }

    @Test
    fun `qris diagnostic entries from store are exposed and clearable`() = runTest {
        val entries = listOf(
            QrisNotificationDiagnostic(
                receivedAtMillis = 2_000L,
                title = "Pembayaran QRIS Masuk",
                text = "Anda menerima pembayaran Rp 1.000",
                result = QrisNotificationDiagnosticResult.Spoken(1_000L),
            ),
            QrisNotificationDiagnostic(
                receivedAtMillis = 1_000L,
                title = "Promo QRIS",
                text = "Cashback Rp 5.000",
                result = QrisNotificationDiagnosticResult.Ignored(QrisNotificationIgnoreReason.EXCLUDED_KEYWORD),
            ),
        )
        qrisVoiceStore.diagnostics.value = entries
        val viewModel = viewModel()

        assertEquals(entries, viewModel.uiState.value.qrisDiagnostics)

        viewModel.clearQrisDiagnostics()

        assertTrue(viewModel.uiState.value.qrisDiagnostics.isEmpty())
        assertTrue(qrisVoiceStore.diagnostics.value.isEmpty())
        assertTrue(viewModel.events.first() is PrinterSettingsEvent.Message)
    }

    @Test
    fun `failed clearQrisDiagnostics preserves entries and emits error message`() = runTest {
        val entry = QrisNotificationDiagnostic(
            receivedAtMillis = 2_000L,
            title = "Pembayaran QRIS Masuk",
            text = "Rp 1.000",
            result = QrisNotificationDiagnosticResult.Spoken(1_000L),
        )
        qrisVoiceStore.diagnostics.value = listOf(entry)
        qrisVoiceStore.failNextSave = true
        val viewModel = viewModel()

        viewModel.clearQrisDiagnostics()

        assertEquals(listOf(entry), viewModel.uiState.value.qrisDiagnostics)
        assertEquals(
            PrinterSettingsEvent.Message(R.string.qris_voice_save_failed),
            viewModel.events.first(),
        )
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

    private class FakeQrisVoiceStore : QrisVoiceStore {
        val current = MutableStateFlow(QrisVoiceSettings())
        val diagnostics = MutableStateFlow<List<QrisNotificationDiagnostic>>(emptyList())
        var failNextSave = false
        override val settings = current
        override val diagnosticEntries = diagnostics

        override suspend fun setEnabled(enabled: Boolean) {
            if (failNextSave) {
                failNextSave = false
                throw IllegalStateException("Write failed")
            }
            current.value = current.value.copy(enabled = enabled)
        }

        override suspend fun setAutoBoostVolume(enabled: Boolean) {
            if (failNextSave) {
                failNextSave = false
                throw IllegalStateException("Write failed")
            }
            current.value = current.value.copy(autoBoostVolume = enabled)
        }

        override suspend fun recordDiagnostic(entry: QrisNotificationDiagnostic) {
            diagnostics.value = (listOf(entry) + diagnostics.value).take(QrisVoiceStore.MAX_DIAGNOSTIC_ENTRIES)
        }

        override suspend fun clearDiagnostics() {
            if (failNextSave) {
                failNextSave = false
                throw IllegalStateException("Clear failed")
            }
            diagnostics.value = emptyList()
        }
    }

    private class FakeQrisVoiceStatusSource(
        var nextEnvironment: QrisVoiceEnvironment,
    ) : QrisVoiceStatusSource {
        var shouldThrow = false

        override suspend fun checkEnvironment(): QrisVoiceEnvironment {
            if (shouldThrow) throw IllegalStateException("Status unavailable")
            return nextEnvironment
        }
    }

    private class FakeQrisVoiceAnnouncer : QrisVoiceAnnouncer {
        val enqueuedAmounts = mutableListOf<Long>()

        override fun enqueueAmount(amount: Long) {
            enqueuedAmounts += amount
        }
    }
}
