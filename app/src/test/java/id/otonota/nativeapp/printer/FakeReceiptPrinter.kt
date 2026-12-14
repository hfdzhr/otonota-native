package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import java.time.LocalDateTime

/**
 * Records what was asked of the printer and answers with a scripted result.
 *
 * Used by ViewModel tests so they never touch Bluetooth: the cashier screen only
 * sees the [ReceiptPrinter] contract anyway.
 */
class FakeReceiptPrinter(
    private var result: PrintResult = PrintResult.Success,
) : ReceiptPrinter {

    /** Every receipt handed to [print], in call order. */
    val printedReceipts: MutableList<Receipt> = mutableListOf()

    override suspend fun print(receipt: Receipt, reprintAt: LocalDateTime?): PrintResult {
        printedReceipts += receipt
        return result
    }

    fun willSucceed() {
        result = PrintResult.Success
    }

    fun willFailWith(reason: PrintFailureReason) {
        result = PrintResult.Failure(reason)
    }
}
