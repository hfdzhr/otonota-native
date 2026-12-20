package id.otonota.nativeapp.printer

import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

/**
 * Locks the exact ESC/POS byte stream for the 58 mm receipt layout.
 *
 * Every control code is restated here instead of being imported from
 * production, so a change to any single byte in the builder fails these tests.
 */
class EscPosReceiptBuilderTest {

    private val printedAt = LocalDateTime.of(2025, 12, 13, 21, 46, 5)
    private val reprintedAt = LocalDateTime.of(2025, 12, 14, 9, 5, 0)

    @Test
    fun `prints a complete receipt byte for byte`() {
        val receipt = Receipt(
            id = "doc-1",
            createdAt = printedAt,
            customerName = "Budi",
            plateNumber = "B 1234 XYZ",
            vehicleModel = "Vario",
            items = listOf(
                ReceiptItem(name = "Ganti Oli Mesin", price = 55_000, qty = 1),
            ),
            totalAmount = 55_000,
        )

        val expected = bytesOf(
            reset, boldOn, alignCenter, doubleHeight, text("BENGKEL OTONOTA"), newline, boldOff,
            plain(divider),
            plain("13/12/2025 21:46"),
            plain("Nama : Budi"),
            plain("Motor: Vario - B 1234 XYZ"),
            plain(divider),
            plain("1x Ganti Oli Mesin".padEnd(23) + "Rp 55.000"),
            plain(divider),
            reset, boldOn, alignLeft, doubleHeight,
            text("TOTAL".padEnd(23) + "Rp 55.000"), newline, boldOff,
            bytesOf(newline, newline, newline, newline, newline, newline, newline, newline, newline),
            cutPartial,
        )

        assertArrayEquals(expected, EscPosReceiptBuilder.build(receipt, "Bengkel OtoNota"))
    }

    @Test
    fun `leaves out the customer and vehicle lines when they are blank`() {
        val receipt = Receipt(
            id = "doc-2",
            createdAt = printedAt,
            items = listOf(
                ReceiptItem(name = "Tambal Ban Tubeless", price = 25_000, qty = 2),
            ),
            totalAmount = 50_000,
        )

        val expected = bytesOf(
            reset, boldOn, alignCenter, doubleHeight, text("BENGKEL OTONOTA"), newline, boldOff,
            plain(divider),
            plain("13/12/2025 21:46"),
            plain(divider),
            plain("2x Tambal Ban Tubeless".padEnd(23) + "Rp 50.000"),
            plain(divider),
            reset, boldOn, alignLeft, doubleHeight,
            text("TOTAL".padEnd(23) + "Rp 50.000"), newline, boldOff,
            bytesOf(newline, newline, newline, newline, newline, newline, newline, newline, newline),
            cutPartial,
        )

        assertArrayEquals(expected, EscPosReceiptBuilder.build(receipt, "Bengkel OtoNota"))
    }

    @Test
    fun `keeps the transaction time and adds a reprint stamp on a reprint`() {
        val receipt = Receipt(
            id = "doc-3",
            createdAt = printedAt,
            plateNumber = "B 1234 XYZ",
            items = listOf(
                ReceiptItem(name = "Cuci Motor", price = 15_000, qty = 1),
            ),
            totalAmount = 15_000,
        )

        val expected = bytesOf(
            reset, boldOn, alignCenter, doubleHeight, text("BENGKEL OTONOTA"), newline, boldOff,
            plain(divider),
            plain("13/12/2025 21:46"),
            plain("Cetak Ulang: 14/12/2025 09:05"),
            plain("Motor: B 1234 XYZ"),
            plain(divider),
            plain("1x Cuci Motor".padEnd(23) + "Rp 15.000"),
            plain(divider),
            reset, boldOn, alignLeft, doubleHeight,
            text("TOTAL".padEnd(23) + "Rp 15.000"), newline, boldOff,
            bytesOf(newline, newline, newline, newline, newline, newline, newline, newline, newline),
            cutPartial,
        )

        assertArrayEquals(
            expected,
            EscPosReceiptBuilder.build(receipt, "Bengkel OtoNota", reprintAt = reprintedAt),
        )
    }

    @Test
    fun `preview shows the printed 32 column layout without inventing a transaction time`() {
        val receipt = Receipt(
            id = "draft",
            createdAt = printedAt,
            customerName = "Budi",
            plateNumber = "B 1234 XYZ",
            vehicleModel = "Vario",
            items = listOf(ReceiptItem(name = "Ganti Oli Mesin", price = 55_000, qty = 2)),
            totalAmount = 110_000,
        )

        val lines = EscPosReceiptBuilder.previewText(
            receipt = receipt,
            shopName = "Bengkel OtoNota",
            includeTimestamp = false,
        ).lines()

        assertEquals(
            listOf(
                "BENGKEL OTONOTA",
                divider,
                "Nama : Budi",
                "Motor: Vario - B 1234 XYZ",
                divider,
                "2x Ganti Oli Mesin".padEnd(22) + "Rp 110.000",
                divider,
                "TOTAL".padEnd(22) + "Rp 110.000",
            ),
            lines,
        )
        assertEquals(32, lines[5].length)
        assertEquals(32, lines.last().length)
    }

    @Test
    fun `preview includes payment method, bank name, cash, change, and customer phone when provided`() {
        val cashReceipt = Receipt(
            id = "cash-1",
            createdAt = printedAt,
            customerPhone = "081234567890",
            items = listOf(ReceiptItem(name = "Ganti Oli Mesin", price = 55_000, qty = 1)),
            totalAmount = 55_000,
            paymentMethod = PaymentMethod.CASH,
            paidAmount = 100_000,
            changeAmount = 45_000,
        )
        val cashLines = EscPosReceiptBuilder.previewText(cashReceipt, "Pancalan Motor").lines()
        assertEquals("HP   : 081234567890", cashLines[3])
        assertEquals("TUNAI".padEnd(22) + "Rp 100.000", cashLines[cashLines.size - 2])
        assertEquals("KEMBALI".padEnd(23) + "Rp 45.000", cashLines.last())

        val qrisReceipt = cashReceipt.copy(
            customerPhone = null,
            paymentMethod = PaymentMethod.QRIS,
            paidAmount = 55_000,
            changeAmount = null,
        )
        val qrisLines = EscPosReceiptBuilder.previewText(qrisReceipt, "Pancalan Motor").lines()
        assertEquals("BAYAR".padEnd(20) + "QRIS (LUNAS)", qrisLines.last())

        val transferReceipt = cashReceipt.copy(
            customerPhone = null,
            paymentMethod = PaymentMethod.TRANSFER,
            bankName = "BCA",
            paidAmount = 55_000,
            changeAmount = null,
        )
        val transferLines = EscPosReceiptBuilder.previewText(transferReceipt, "Pancalan Motor").lines()
        assertEquals("BAYAR".padEnd(17) + "TRF BCA (LUNAS)", transferLines.last())
    }

    // Control codes, spelled out rather than imported.
    private val reset = bytes(0x1B, 0x40)
    private val boldOn = bytes(0x1B, 0x45, 0x01)
    private val boldOff = bytes(0x1B, 0x45, 0x00)
    private val alignLeft = bytes(0x1B, 0x61, 0x30)
    private val alignCenter = bytes(0x1B, 0x61, 0x31)
    private val fontNormal = bytes(0x1B, 0x4D, 0x30)
    private val doubleHeight = bytes(0x1D, 0x21, 0x01)
    private val cutPartial = bytes(0x1D, 0x56, 0x31)
    private val newline = bytes(0x0A)
    private val divider = "-".repeat(32)

    private fun bytes(vararg values: Int): ByteArray = values.map { it.toByte() }.toByteArray()

    private fun text(value: String): ByteArray = value.toByteArray(Charsets.US_ASCII)

    /** One unstyled 32-column line, the shape every non-bold row takes. */
    private fun plain(value: String): ByteArray =
        bytesOf(reset, alignLeft, fontNormal, text(value), newline)

    private fun bytesOf(vararg parts: ByteArray): ByteArray {
        val out = ByteArray(parts.sumOf { it.size })
        var offset = 0
        parts.forEach { part ->
            part.copyInto(out, offset)
            offset += part.size
        }
        return out
    }
}
