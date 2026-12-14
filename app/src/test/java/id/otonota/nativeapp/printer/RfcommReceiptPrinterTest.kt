package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime

/**
 * Locks the retry, timeout and error translation rules of ADR-0001.
 *
 * Everything runs on the JVM against [RecordingTransport]; no device, no socket.
 * `runTest` drives the virtual clock, so the 700 ms gaps and the 10 s budget are
 * asserted without the suite actually waiting.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RfcommReceiptPrinterTest {

    private val address = "AA:BB:CC:DD:EE:FF"
    private val shopName = "Bengkel OtoNota"

    @Test
    fun `one successful attempt writes the esc pos bytes and returns success`() = runTest {
        val transport = RecordingTransport()
        val receipt = receipt(id = "1")

        val result = printer(transport).print(receipt)

        assertEquals(PrintResult.Success, result)
        assertEquals(1, transport.attempts)
        assertArrayEquals(
            EscPosReceiptBuilder.build(receipt, shopName),
            transport.writes.single(),
        )
    }

    @Test
    fun `reprint preserves the original time and adds a new print stamp`() = runTest {
        val transport = RecordingTransport()
        val receipt = receipt(id = "reprint")
        val reprintAt = LocalDateTime.of(2026, 3, 2, 16, 45)

        val result = printer(transport).print(receipt, reprintAt)

        assertEquals(PrintResult.Success, result)
        assertArrayEquals(
            EscPosReceiptBuilder.build(receipt, shopName, reprintAt),
            transport.writes.single(),
        )
        assertEquals(LocalDateTime.of(2026, 3, 1, 9, 30), receipt.createdAt)
    }

    @Test
    fun `it retries after a failure and succeeds on the third attempt`() = runTest {
        val transport = RecordingTransport(
            listOf({ throw IOException("boom") }, { throw IOException("boom") }),
        )

        val result = printer(transport).print(receipt(id = "2"))

        assertEquals(PrintResult.Success, result)
        assertEquals(3, transport.attempts)
        assertEquals(
            "two 700 ms gaps must pass between three attempts",
            2 * RfcommReceiptPrinter.RETRY_DELAY_MS,
            testScheduler.currentTime,
        )
    }

    @Test
    fun `it gives up after three attempts with an io error`() = runTest {
        val transport = RecordingTransport(
            listOf(
                { throw IOException("boom") },
                { throw IOException("boom") },
                { throw IOException("boom") },
            ),
        )

        val result = printer(transport).print(receipt(id = "3"))

        assertEquals(PrintResult.Failure(PrintFailureReason.IO_ERROR), result)
        assertEquals(RfcommReceiptPrinter.MAX_ATTEMPTS, transport.attempts)
    }

    @Test
    fun `every attempt closes its connection before the next one opens`() = runTest {
        val transport = RecordingTransport(
            listOf({ throw IOException("boom") }, { throw IOException("boom") }),
        )

        printer(transport).print(receipt(id = "4"))

        assertEquals(3, transport.opens)
        assertEquals(3, transport.closes)
        assertFalse("a connection was opened while another was still open", transport.openedWhileOpen)
    }

    @Test
    fun `a permission denial is terminal and is not retried`() = runTest {
        val transport = RecordingTransport(listOf({ throw SecurityException("denied") }))

        val result = printer(transport).print(receipt(id = "5"))

        assertEquals(PrintResult.Failure(PrintFailureReason.PERMISSION_DENIED), result)
        assertEquals(1, transport.attempts)
    }

    @Test
    fun `a missing printer address fails fast without opening a connection`() = runTest {
        val transport = RecordingTransport()
        val printer = RfcommReceiptPrinter(transport, { null }, { shopName })

        val result = printer.print(receipt(id = "6"))

        assertEquals(PrintResult.Failure(PrintFailureReason.PRINTER_NOT_SELECTED), result)
        assertEquals(0, transport.attempts)
    }

    @Test
    fun `a blank printer address fails fast without opening a connection`() = runTest {
        val transport = RecordingTransport()
        val printer = RfcommReceiptPrinter(transport, { "   " }, { shopName })

        val result = printer.print(receipt(id = "7"))

        assertEquals(PrintResult.Failure(PrintFailureReason.PRINTER_NOT_SELECTED), result)
        assertEquals(0, transport.attempts)
    }

    @Test
    fun `a hanging write times out and is retried`() = runTest {
        val transport = RecordingTransport(
            listOf({ delay(11_000) }, { delay(11_000) }),
        )

        val result = printer(transport).print(receipt(id = "8"))

        assertEquals(PrintResult.Success, result)
        assertEquals(3, transport.attempts)
    }

    @Test
    fun `three timeouts report the timeout reason`() = runTest {
        val transport = RecordingTransport(
            listOf({ delay(11_000) }, { delay(11_000) }, { delay(11_000) }),
        )

        val result = printer(transport).print(receipt(id = "9"))

        assertEquals(PrintResult.Failure(PrintFailureReason.TIMEOUT), result)
        assertEquals(RfcommReceiptPrinter.MAX_ATTEMPTS, transport.attempts)
    }

    private fun printer(transport: ReceiptTransport): RfcommReceiptPrinter =
        RfcommReceiptPrinter(transport, { address }, { shopName })

    private fun receipt(id: String): Receipt = Receipt(
        id = id,
        createdAt = LocalDateTime.of(2026, 3, 1, 9, 30),
        items = listOf(ReceiptItem(name = "Ganti Oli Mesin", price = 55_000, qty = 1)),
        totalAmount = 55_000,
        plateNumber = "B 1234 XYZ",
        vehicleModel = "Vario",
    )

    /**
     * Models one connection cycle. The scripted lambdas stand in for whatever the
     * socket does: throw, hang, or finish cleanly.
     */
    private class RecordingTransport(
        script: List<suspend () -> Unit> = emptyList(),
    ) : ReceiptTransport {

        private val remaining = ArrayDeque(script)
        val writes: MutableList<ByteArray> = mutableListOf()

        var attempts: Int = 0
            private set
        var opens: Int = 0
            private set
        var closes: Int = 0
            private set
        var openedWhileOpen: Boolean = false
            private set

        private var open: Boolean = false

        override suspend fun write(address: String, bytes: ByteArray) {
            if (open) openedWhileOpen = true
            open = true
            opens += 1
            attempts += 1
            try {
                if (remaining.isNotEmpty()) remaining.removeFirst()()
                writes += bytes
            } finally {
                open = false
                closes += 1
            }
        }
    }
}
