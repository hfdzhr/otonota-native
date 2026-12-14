package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import java.time.LocalDateTime

/**
 * Prints a receipt through [ReceiptTransport], one fresh connection per attempt.
 *
 * The three rules come straight from ADR-0001 and must not be relaxed:
 *
 * 1. A connection is never shared between attempts or between prints.
 * 2. Every attempt is bounded by [WRITE_TIMEOUT_MS].
 * 3. At most [MAX_ATTEMPTS] attempts, [RETRY_DELAY_MS] apart.
 *
 * `PERMISSION_DENIED` and `PRINTER_NOT_SELECTED` are terminal: asking again
 * cannot change the answer, so they are reported immediately instead of burning
 * the remaining attempts.
 *
 * Known limit: `withTimeout` cancels the coroutine, but a blocking
 * `BluetoothSocket.connect()` is not interruptible from the outside. The timeout
 * therefore guarantees the caller stops waiting, not that the radio call stops;
 * the transport still closes the socket in its `finally` block.
 *
 * @param transport the connection cycle; a fake is injected in tests.
 * @param printerAddress reads the saved printer MAC address, or `null` when the
 *   cashier has not picked a printer yet.
 * @param shopName reads the shop name printed at the top of the receipt; it lives
 *   in the shop profile, which is not wired yet, so it is injected instead of
 *   hardcoded here.
 */
class RfcommReceiptPrinter(
    private val transport: ReceiptTransport,
    private val printerAddress: () -> String?,
    private val shopName: () -> String,
) : ReceiptPrinter {

    override suspend fun print(receipt: Receipt, reprintAt: LocalDateTime?): PrintResult {
        val address = printerAddress()?.takeIf { it.isNotBlank() }
            ?: return PrintResult.Failure(PrintFailureReason.PRINTER_NOT_SELECTED)

        val bytes = EscPosReceiptBuilder.build(receipt, shopName(), reprintAt)

        var lastReason = PrintFailureReason.IO_ERROR
        repeat(MAX_ATTEMPTS) { attempt ->
            when (val outcome = attemptOnce(address, bytes)) {
                is PrintResult.Success -> return outcome
                is PrintResult.Failure -> lastReason = outcome.reason
            }
            if (lastReason in TERMINAL_REASONS) {
                return PrintResult.Failure(lastReason)
            }
            if (attempt < MAX_ATTEMPTS - 1) {
                delay(RETRY_DELAY_MS)
            }
        }
        return PrintResult.Failure(lastReason)
    }

    /**
     * One attempt, with the timeout and the exception translation applied.
     *
     * `TimeoutCancellationException` is caught before `CancellationException` on
     * purpose: it is a subclass, and a real cancellation (the caller went away)
     * must keep propagating.
     */
    private suspend fun attemptOnce(address: String, bytes: ByteArray): PrintResult =
        try {
            withTimeout(WRITE_TIMEOUT_MS) { transport.write(address, bytes) }
            PrintResult.Success
        } catch (e: TimeoutCancellationException) {
            PrintResult.Failure(PrintFailureReason.TIMEOUT)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            PrintResult.Failure(PrintFailureReason.PERMISSION_DENIED)
        } catch (e: Exception) {
            PrintResult.Failure(PrintFailureReason.IO_ERROR)
        }

    companion object {
        /** Three attempts total, per ADR-0001. */
        const val MAX_ATTEMPTS = 3

        /** Gap before the next attempt, per ADR-0001. */
        const val RETRY_DELAY_MS = 700L

        /** Budget for a single attempt, per ADR-0001. */
        const val WRITE_TIMEOUT_MS = 10_000L

        private val TERMINAL_REASONS = setOf(
            PrintFailureReason.PRINTER_NOT_SELECTED,
            PrintFailureReason.PERMISSION_DENIED,
        )
    }
}
