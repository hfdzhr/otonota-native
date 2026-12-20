package id.otonota.nativeapp.firestore

import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.YearMonth

class ReceiptFirestoreMapperTest {

    @Test
    fun `serializes receipt to exact Flutter Firestore document shape`() {
        val receipt = Receipt(
            id = "rec-001",
            createdAt = LocalDateTime.of(2026, 3, 15, 14, 30, 5),
            items = listOf(
                ReceiptItem(name = "Ganti Oli", price = 55_000L, qty = 1),
                ReceiptItem(name = "Tambal Ban", price = 15_000L, qty = 2),
            ),
            totalAmount = 85_000L,
            customerName = "Budi",
            plateNumber = "B 1234 XYZ",
            vehicleModel = "Vario 125",
        )

        val map = ReceiptFirestoreMapper.toDocumentMap(receipt)

        assertEquals(
            setOf(
                "id",
                "createdAt",
                "customerName",
                "plateNumber",
                "vehicleModel",
                "items",
                "totalAmount",
                "paidAmount",
                "changeAmount",
            ),
            map.keys,
        )
        assertEquals("rec-001", map["id"])
        assertEquals("2026-03-15T14:30:05", map["createdAt"])
        assertEquals("Budi", map["customerName"])
        assertEquals("B 1234 XYZ", map["plateNumber"])
        assertEquals("Vario 125", map["vehicleModel"])
        assertEquals(85_000L, map["totalAmount"])
        assertTrue(map.containsKey("paidAmount"))
        assertNull(map["paidAmount"])
        assertTrue(map.containsKey("changeAmount"))
        assertNull(map["changeAmount"])
        assertEquals(
            listOf(
                mapOf("name" to "Ganti Oli", "price" to 55_000L, "qty" to 1),
                mapOf("name" to "Tambal Ban", "price" to 15_000L, "qty" to 2),
            ),
            map["items"],
        )
    }

    @Test
    fun `deserializes legacy Flutter document with microseconds and optional fields`() {
        val data = mapOf<String, Any?>(
            "id" to "flutter-123",
            "createdAt" to "2026-03-15T14:30:05.123456",
            "customerName" to "  ",
            "plateNumber" to null,
            "vehicleModel" to "Beat",
            "items" to listOf(
                mapOf("name" to "Servis Ringan", "price" to 40_000, "qty" to 1),
            ),
            "totalAmount" to 40_000,
            "paidAmount" to 50_000,
            "changeAmount" to 10_000,
        )

        val receipt = ReceiptFirestoreMapper.fromDocumentMap("doc-fallback", data)

        assertEquals(
            Receipt(
                id = "flutter-123",
                createdAt = LocalDateTime.of(2026, 3, 15, 14, 30, 5, 123_456_000),
                items = listOf(ReceiptItem(name = "Servis Ringan", price = 40_000L, qty = 1)),
                totalAmount = 40_000L,
                customerName = null,
                plateNumber = null,
                vehicleModel = "Beat",
            ),
            receipt,
        )
    }

    @Test
    fun `falls back to snapshot document id when id field is absent`() {
        val data = mapOf<String, Any?>(
            "createdAt" to "2026-04-01T08:00:00",
            "items" to listOf(mapOf("name" to "Cuci Motor", "price" to 15_000L, "qty" to 1L)),
            "totalAmount" to 15_000L,
        )

        val receipt = ReceiptFirestoreMapper.fromDocumentMap("doc-999", data)

        assertEquals("doc-999", receipt?.id)
    }

    @Test
    fun `returns null when createdAt is missing or invalid`() {
        val missingDate = mapOf<String, Any?>(
            "id" to "x",
            "items" to emptyList<Any>(),
            "totalAmount" to 0L,
        )
        val invalidDate = mapOf<String, Any?>(
            "id" to "x",
            "createdAt" to "not-a-date",
            "items" to emptyList<Any>(),
            "totalAmount" to 0L,
        )

        assertNull(ReceiptFirestoreMapper.fromDocumentMap("x", missingDate))
        assertNull(ReceiptFirestoreMapper.fromDocumentMap("x", invalidDate))
    }

    @Test
    fun `parses ISO timestamp with timezone offset`() {
        val data = mapOf<String, Any?>(
            "id" to "tz-1",
            "createdAt" to "2026-05-10T09:15:30+07:00",
            "items" to listOf(mapOf("name" to "Ganti Busi", "price" to 25_000L, "qty" to 1)),
            "totalAmount" to 25_000L,
        )

        val receipt = ReceiptFirestoreMapper.fromDocumentMap("tz-1", data)

        assertEquals(LocalDateTime.of(2026, 5, 10, 9, 15, 30), receipt?.createdAt)
    }

    @Test
    fun `computes month query bounds across year rollover`() {
        val (start, end) = ReceiptFirestoreMapper.monthBounds(YearMonth.of(2026, 12))

        assertEquals("2026-12-01T00:00:00", start)
        assertEquals("2027-01-01T00:00:00", end)
    }

    @Test
    fun `round trips payment method, bank name, phone, paid and change amounts`() {
        val receipt = Receipt(
            id = "rec-trf-1",
            createdAt = LocalDateTime.of(2026, 12, 20, 10, 42, 0),
            items = listOf(ReceiptItem(name = "Servis Ringan", price = 35_000L, qty = 1)),
            totalAmount = 35_000L,
            customerPhone = "081234567890",
            paymentMethod = PaymentMethod.TRANSFER,
            bankName = "BCA",
            paidAmount = 35_000L,
            changeAmount = 0L,
        )

        val map = ReceiptFirestoreMapper.toDocumentMap(receipt)
        val restored = ReceiptFirestoreMapper.fromDocumentMap("rec-trf-1", map)

        assertEquals(receipt, restored)
    }
}
