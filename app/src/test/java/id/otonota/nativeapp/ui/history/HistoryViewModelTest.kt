package id.otonota.nativeapp.ui.history

import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
class HistoryViewModelTest {
    private val march = YearMonth.of(2026, 3)
    private val april = march.plusMonths(1)
    private val oil = receipt("oil", 2026, 3, 1, "B 1234 XYZ", "Siti", "Vario", 55_000)
    private val wash = receipt("wash", 2026, 3, 12, "D 2222 ABC", "Rudi", "Beat", 15_000)
    private val aprilReceipt = receipt("april", 2026, 4, 1, "B 6789 CD", "Andi", "NMAX", 80_000)
    private val repository = FakeReceiptRepository()
    private val printer = FakeReceiptPrinter()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `monthly summary includes every receipt even when search narrows the list`() {
        repository.publish(march, listOf(oil, wash))
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.updateSearchQuery("siti")

        assertEquals(listOf(oil), viewModel.uiState.value.visibleReceipts)
        assertEquals(2, viewModel.uiState.value.receiptCount)
        assertEquals(70_000L, viewModel.uiState.value.monthlyTotal)
    }

    @Test
    fun `search matches nomor polisi pelanggan and jenis motor without case sensitivity`() {
        repository.publish(march, listOf(oil, wash))
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.updateSearchQuery("b 1234")
        assertEquals(listOf(oil), viewModel.uiState.value.visibleReceipts)
        viewModel.updateSearchQuery("RUDI")
        assertEquals(listOf(wash), viewModel.uiState.value.visibleReceipts)
        viewModel.updateSearchQuery("vario")
        assertEquals(listOf(oil), viewModel.uiState.value.visibleReceipts)
        viewModel.updateSearchQuery("  beat  ")
        assertEquals(listOf(wash), viewModel.uiState.value.visibleReceipts)
        viewModel.updateSearchQuery("missing")
        assertTrue(viewModel.uiState.value.visibleReceipts.isEmpty())
        viewModel.updateSearchQuery("")
        assertEquals(listOf(oil, wash), viewModel.uiState.value.visibleReceipts)
    }

    @Test
    fun `changing month switches observation and resets the previous summary`() {
        repository.publish(march, listOf(oil, wash))
        repository.publish(april, listOf(aprilReceipt))
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.nextMonth()
        assertEquals(april, viewModel.uiState.value.selectedMonth)
        assertEquals(listOf(aprilReceipt), viewModel.uiState.value.visibleReceipts)
        assertEquals(80_000L, viewModel.uiState.value.monthlyTotal)
        viewModel.previousMonth()
        assertEquals(listOf(oil, wash), viewModel.uiState.value.visibleReceipts)
        assertEquals(listOf(march, april, march), repository.observedMonths)
    }

    @Test
    fun `updates to a previously selected month do not replace the current month`() {
        repository.publish(march, listOf(oil))
        repository.publish(april, listOf(aprilReceipt))
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.nextMonth()
        repository.publish(march, listOf(oil, wash))

        assertEquals(listOf(aprilReceipt), viewModel.uiState.value.receipts)
        assertEquals(80_000L, viewModel.uiState.value.monthlyTotal)
    }

    @Test
    fun `reprinting stamps now without saving or changing transaction time`() {
        val reprintAt = LocalDateTime.of(2026, 3, 21, 14, 5)
        repository.publish(march, listOf(oil))
        val viewModel = HistoryViewModel(repository, printer, march, now = { reprintAt })

        viewModel.reprint(oil)

        assertEquals(listOf(oil to reprintAt), printer.calls)
        assertEquals(LocalDateTime.of(2026, 3, 1, 9, 30), oil.createdAt)
        assertTrue(repository.saved.isEmpty())
        assertEquals(listOf(oil), viewModel.uiState.value.receipts)
        assertEquals(null, viewModel.uiState.value.printError)
    }

    @Test
    fun `failed reprint exposes the printer failure without saving`() {
        printer.result = PrintResult.Failure(PrintFailureReason.TIMEOUT)
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.reprint(oil)

        assertEquals(PrintFailureReason.TIMEOUT, viewModel.uiState.value.printError)
        assertTrue(repository.saved.isEmpty())
    }

    @Test
    fun `permission denial can be shown without invoking printer`() {
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.reportPermissionDenied()

        assertEquals(PrintFailureReason.PERMISSION_DENIED, viewModel.uiState.value.printError)
        assertTrue(printer.calls.isEmpty())
        viewModel.dismissPrintError()
        assertEquals(null, viewModel.uiState.value.printError)
    }

    @Test
    fun `deletion only reaches repository after confirmation and cancellation keeps receipt`() {
        repository.publish(march, listOf(oil, wash))
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.requestDelete(oil)
        assertEquals(oil.id, viewModel.uiState.value.pendingDeleteId)
        assertTrue(repository.deleted.isEmpty())
        viewModel.cancelDelete()
        assertTrue(repository.deleted.isEmpty())
        assertEquals(listOf(oil, wash), viewModel.uiState.value.receipts)

        viewModel.requestDelete(oil)
        viewModel.confirmDelete()
        assertEquals(listOf(oil.id), repository.deleted)
        assertEquals(listOf(wash), viewModel.uiState.value.receipts)
        assertEquals(null, viewModel.uiState.value.pendingDeleteId)
    }

    @Test
    fun `changing month discards an unconfirmed deletion`() {
        repository.publish(march, listOf(oil))
        val viewModel = HistoryViewModel(repository, printer, march)
        viewModel.requestDelete(oil)

        viewModel.nextMonth()
        viewModel.confirmDelete()

        assertTrue(repository.deleted.isEmpty())
        assertEquals(null, viewModel.uiState.value.pendingDeleteId)
    }

    @Test
    fun `confirmation without pending receipt does not delete anything`() {
        val viewModel = HistoryViewModel(repository, printer, march)
        viewModel.confirmDelete()
        assertTrue(repository.deleted.isEmpty())
    }

    @Test
    fun `failed deletion leaves receipt visible and exposes an error`() {
        repository.publish(march, listOf(oil))
        repository.failDelete = true
        val viewModel = HistoryViewModel(repository, printer, march)

        viewModel.requestDelete(oil)
        viewModel.confirmDelete()

        assertTrue(viewModel.uiState.value.deleteFailed)
        assertEquals(listOf(oil), viewModel.uiState.value.receipts)
        viewModel.dismissDeleteError()
        assertEquals(false, viewModel.uiState.value.deleteFailed)
    }

    @Test
    fun `updates from the selected month refresh the summary without changing search`() {
        repository.publish(march, listOf(oil))
        val viewModel = HistoryViewModel(repository, printer, march)
        viewModel.updateSearchQuery("siti")

        repository.publish(march, listOf(oil, wash))

        assertEquals(listOf(oil), viewModel.uiState.value.visibleReceipts)
        assertEquals(2, viewModel.uiState.value.receiptCount)
        assertEquals(70_000L, viewModel.uiState.value.monthlyTotal)
    }

    private fun receipt(
        id: String,
        year: Int,
        month: Int,
        day: Int,
        plate: String,
        customer: String,
        vehicle: String,
        total: Long,
    ) = Receipt(
        id = id,
        createdAt = LocalDateTime.of(year, month, day, 9, 30),
        items = listOf(ReceiptItem("Ganti Oli Mesin", total, 1)),
        totalAmount = total,
        plateNumber = plate,
        customerName = customer,
        vehicleModel = vehicle,
    )

    private class FakeReceiptRepository : ReceiptRepository {
        val months = mutableMapOf<YearMonth, MutableStateFlow<List<Receipt>>>()
        val observedMonths = mutableListOf<YearMonth>()
        val saved = mutableListOf<Receipt>()
        val deleted = mutableListOf<String>()
        var failDelete = false

        fun publish(month: YearMonth, receipts: List<Receipt>) {
            months.getOrPut(month) { MutableStateFlow(emptyList()) }.value = receipts
        }

        override suspend fun save(receipt: Receipt) {
            saved += receipt
        }

        override fun observeMonth(month: YearMonth): Flow<List<Receipt>> {
            observedMonths += month
            return months.getOrPut(month) { MutableStateFlow(emptyList()) }
        }

        override suspend fun delete(receiptId: String) {
            if (failDelete) error("offline")
            deleted += receiptId
            months.values.forEach { flow -> flow.value = flow.value.filterNot { it.id == receiptId } }
        }
    }

    private class FakeReceiptPrinter : ReceiptPrinter {
        val calls = mutableListOf<Pair<Receipt, LocalDateTime?>>()
        var result: PrintResult = PrintResult.Success

        override suspend fun print(receipt: Receipt, reprintAt: LocalDateTime?): PrintResult {
            calls += receipt to reprintAt
            return result
        }
    }
}
