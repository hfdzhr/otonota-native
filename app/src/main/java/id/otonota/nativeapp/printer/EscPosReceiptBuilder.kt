package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.util.Rupiah
import java.io.ByteArrayOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Turns a [Receipt] into the ESC/POS byte stream for the Xantri BT-58D.
 *
 * The paper is 58 mm with 32 monospace columns, and the printer has no
 * auto-cutter: the partial-cut command is still sent for parity with the
 * Flutter app, but the hardware ignores it. Never build behaviour on the paper
 * actually being cut.
 *
 * Pure JVM on purpose — no Android imports — so the layout is locked by unit
 * tests instead of a printer sitting on the desk.
 */
object EscPosReceiptBuilder {

    const val COLUMNS = 32

    /** Blank lines before the cut, so the last row is not torn in half. */
    private const val TRAILING_FEED_LINES = 9

    private const val ESC = 0x1B
    private const val GS = 0x1D
    private const val LF = 0x0A

    private val RESET = bytes(ESC, 0x40)
    private val ALIGN_LEFT = bytes(ESC, 0x61, 0x30)
    private val ALIGN_CENTER = bytes(ESC, 0x61, 0x31)
    private val FONT_NORMAL = bytes(ESC, 0x4D, 0x30)

    /**
     * `GS ! 0x01` grows the height only. Double width would halve the grid to
     * 16 characters, and the TOTAL row is padded to 32, so it would wrap.
     */
    private val FONT_DOUBLE_HEIGHT = bytes(GS, 0x21, 0x01)
    private val BOLD_ON = bytes(ESC, 0x45, 0x01)
    private val BOLD_OFF = bytes(ESC, 0x45, 0x00)
    private val CUT_PARTIAL = bytes(GS, 0x56, 0x31)
    private val NEWLINE = bytes(LF)

    private val TIMESTAMP_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    /**
     * One line of paper, independent of how it is emitted. [build] turns these
     * into ESC/POS bytes and [previewText] draws them on screen, so the on-screen
     * carbon copy and the paper can never drift apart.
     */
    private class PrintLine(
        val text: String,
        val align: ByteArray = ALIGN_LEFT,
        val bold: Boolean = false,
        val doubleHeight: Boolean = false,
    )

    /**
     * @param shopName printed uppercase, centred and enlarged at the top.
     * @param reprintAt when set, adds the "Cetak Ulang" stamp while keeping the
     *   original transaction time (ADR-0005).
     */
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

    /**
     * The same layout as [build], as the plain text the operator will hold.
     *
     * @param includeTimestamp false while the transaction has not been printed
     *   yet: the timestamp is stamped by the printer, not by the preview.
     */
    fun previewText(
        receipt: Receipt,
        shopName: String,
        includeTimestamp: Boolean = true,
    ): String = lines(receipt, shopName, reprintAt = null, includeTimestamp = includeTimestamp)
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
        return result
    }

    /** "Motor: {jenis} - {nomor polisi}", dropping whichever half is blank. */
    private fun vehicleLine(receipt: Receipt): String? {
        val parts = listOfNotNull(receipt.vehicleModel, receipt.plateNumber)
            .filter { it.isNotBlank() }
        return if (parts.isEmpty()) null else "Motor: " + parts.joinToString(" - ")
    }

    /** "left ......... right" padded to [width]; the longer side is truncated. */
    private fun row(left: String, right: String, width: Int = COLUMNS): String {
        val rightPart = right.take(width)
        val leftPart = left.take((width - rightPart.length).coerceAtLeast(0))
        return leftPart.padEnd(width - rightPart.length) + rightPart
    }

    private fun timestamp(value: LocalDateTime): String = value.format(TIMESTAMP_FORMAT)

    /**
     * One line, reset first. The reset mirrors the proven Flutter byte stream:
     * every line starts clean, so a line can never inherit the previous row's
     * alignment or font.
     */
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

    /**
     * ESC/POS text is single-byte. ISO-8859-1 matches the UTF-16 code units the
     * Flutter app sent for every character it could print, and replaces
     * anything outside that range with '?' rather than corrupting the row.
     */
    private fun String.toEscPosBytes(): ByteArray = toByteArray(Charsets.ISO_8859_1)

    private fun ByteArrayOutputStream.emit(part: ByteArray) {
        write(part, 0, part.size)
    }

    private fun bytes(vararg values: Int): ByteArray = values.map { it.toByte() }.toByteArray()
}
