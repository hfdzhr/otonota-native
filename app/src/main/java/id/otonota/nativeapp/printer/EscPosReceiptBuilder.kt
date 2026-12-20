package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.util.Rupiah
import java.io.ByteArrayOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Turns a [Receipt] into the ESC/POS byte stream for the Xantri BT-58D.
 *
 * Pure JVM on purpose — no Android imports — so the layout is locked by unit
 * tests instead of a printer sitting on the desk.
 */
object EscPosReceiptBuilder {

    const val COLUMNS = 32

    private const val TRAILING_FEED_LINES = 9

    private const val ESC = 0x1B
    private const val GS = 0x1D
    private const val LF = 0x0A

    private val RESET = bytes(ESC, 0x40)
    private val ALIGN_LEFT = bytes(ESC, 0x61, 0x30)
    private val ALIGN_CENTER = bytes(ESC, 0x61, 0x31)
    private val FONT_NORMAL = bytes(ESC, 0x4D, 0x30)
    private val FONT_DOUBLE_HEIGHT = bytes(GS, 0x21, 0x01)
    private val BOLD_ON = bytes(ESC, 0x45, 0x01)
    private val BOLD_OFF = bytes(ESC, 0x45, 0x00)
    private val CUT_PARTIAL = bytes(GS, 0x56, 0x31)
    private val NEWLINE = bytes(LF)

    private val TIMESTAMP_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    private class PrintLine(
        val text: String,
        val align: ByteArray = ALIGN_LEFT,
        val bold: Boolean = false,
        val doubleHeight: Boolean = false,
    )

    fun build(
        receipt: Receipt,
        shopName: String,
        reprintAt: LocalDateTime? = null,
    ): ByteArray {
        val out = ByteArrayOutputStream()
        lines(receipt, shopName, reprintAt).forEach { line ->
            out.line(line.text, line.align, line.bold, line.doubleHeight)
        }
        repeat(TRAILING_FEED_LINES) { out.emit(NEWLINE) }
        out.emit(CUT_PARTIAL)
        return out.toByteArray()
    }

    fun previewText(
        receipt: Receipt,
        shopName: String,
        includeTimestamp: Boolean = true,
        reprintAt: LocalDateTime? = null,
    ): String = lines(receipt, shopName, reprintAt = reprintAt, includeTimestamp = includeTimestamp)
        .joinToString(separator = "\n") { it.text }

    private fun lines(
        receipt: Receipt,
        shopName: String,
        reprintAt: LocalDateTime?,
        includeTimestamp: Boolean = true,
    ): List<PrintLine> {
        val divider = "-".repeat(COLUMNS)
        val result = mutableListOf<PrintLine>()
        result += PrintLine(
            text = shopName.uppercase(),
            align = ALIGN_CENTER,
            bold = true,
            doubleHeight = true,
        )
        result += PrintLine(divider)
        if (includeTimestamp) {
            result += PrintLine(timestamp(receipt.createdAt))
        }
        if (reprintAt != null) {
            result += PrintLine("Cetak Ulang: ${timestamp(reprintAt)}")
        }
        receipt.customerName?.takeIf { it.isNotBlank() }?.let { result += PrintLine("Nama : $it") }
        vehicleLine(receipt)?.let { result += PrintLine(it) }
        receipt.customerPhone?.takeIf { it.isNotBlank() }?.let { result += PrintLine("HP   : $it") }
        result += PrintLine(divider)
        receipt.items.forEach { item ->
            result += PrintLine(row("${item.qty}x ${item.name}", Rupiah.format(item.subtotal)))
        }
        result += PrintLine(divider)
        result += PrintLine(
            text = row("TOTAL", Rupiah.format(receipt.totalAmount)),
            bold = true,
            doubleHeight = true,
        )
        when (receipt.paymentMethod) {
            PaymentMethod.QRIS -> {
                result += PrintLine(row("BAYAR", "QRIS (LUNAS)"))
            }
            PaymentMethod.TRANSFER -> {
                val bank = receipt.bankName?.takeIf { it.isNotBlank() }?.uppercase()
                val label = if (bank != null) "TRF $bank (LUNAS)" else "TRANSFER (LUNAS)"
                result += PrintLine(row("BAYAR", label))
            }
            PaymentMethod.CASH -> {
                receipt.paidAmount?.takeIf { it > 0L }?.let { paid ->
                    result += PrintLine(row("TUNAI", Rupiah.format(paid)))
                    val change = receipt.changeAmount ?: (paid - receipt.totalAmount).coerceAtLeast(0L)
                    result += PrintLine(row("KEMBALI", Rupiah.format(change)))
                }
            }
        }
        return result
    }

    private fun vehicleLine(receipt: Receipt): String? {
        val parts = listOfNotNull(receipt.vehicleModel, receipt.plateNumber)
            .filter { it.isNotBlank() }
        return if (parts.isEmpty()) null else "Motor: " + parts.joinToString(" - ")
    }

    private fun row(left: String, right: String, width: Int = COLUMNS): String {
        val rightPart = right.take(width)
        val leftPart = left.take((width - rightPart.length).coerceAtLeast(0))
        return leftPart.padEnd(width - rightPart.length) + rightPart
    }

    private fun timestamp(value: LocalDateTime): String = value.format(TIMESTAMP_FORMAT)

    private fun ByteArrayOutputStream.line(
        value: String,
        align: ByteArray = ALIGN_LEFT,
        bold: Boolean = false,
        doubleHeight: Boolean = false,
    ) {
        emit(RESET)
        if (bold) emit(BOLD_ON)
        emit(align)
        emit(if (doubleHeight) FONT_DOUBLE_HEIGHT else FONT_NORMAL)
        emit(value.toEscPosBytes())
        emit(NEWLINE)
        if (bold) emit(BOLD_OFF)
    }

    private fun String.toEscPosBytes(): ByteArray = toByteArray(Charsets.ISO_8859_1)

    private fun ByteArrayOutputStream.emit(part: ByteArray) {
        write(part, 0, part.size)
    }

    private fun bytes(vararg values: Int): ByteArray = values.map { it.toByte() }.toByteArray()
}
