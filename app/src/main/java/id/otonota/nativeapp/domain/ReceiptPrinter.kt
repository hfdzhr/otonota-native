package id.otonota.nativeapp.domain

import java.time.LocalDateTime

/**
 * Sends a [Receipt] to the thermal printer.
 *
 * This is the seam the ViewModel is allowed to see. The Android socket work lives
 * behind it (`printer/ReceiptTransport`), which is why the retry and timeout rules
 * can be unit tested on the JVM without a device (ADR-0001).
 */
interface ReceiptPrinter {
    suspend fun print(receipt: Receipt, reprintAt: LocalDateTime? = null): PrintResult
}

/** Outcome of one `print` call, as seen by the cashier screen. */
sealed interface PrintResult {
    /** The printer accepted the whole byte stream. */
    data object Success : PrintResult

    /** Nothing reached the printer. [reason] decides which message the cashier sees. */
    data class Failure(val reason: PrintFailureReason) : PrintResult
}

/**
 * Why a print attempt failed.
 *
 * Kept as an enum without any Android type so the domain layer stays platform
 * free and the UI can map each value to a string resource.
 */
enum class PrintFailureReason {
    /** No printer has been picked yet, so there is nowhere to send the bytes. */
    PRINTER_NOT_SELECTED,

    /** `BLUETOOTH_CONNECT` was denied or revoked; a retry cannot fix this. */
    PERMISSION_DENIED,

    /** The printer did not answer inside the per attempt budget. */
    TIMEOUT,

    /** A transient socket or stream error; worth retrying. */
    IO_ERROR,
}
