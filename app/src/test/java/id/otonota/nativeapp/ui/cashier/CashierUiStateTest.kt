package id.otonota.nativeapp.ui.cashier

import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.SampleCatalog
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class CashierUiStateTest {

    @Test
    fun `draft receipt shares the printed cart and trimmed customer fields`() {
        val item = SampleCatalog.items.first()
        val printedAt = LocalDateTime.of(2025, 12, 13, 21, 46)
        val state = CashierUiState(
            lines = listOf(CartLine(item, 2)),
            customerName = "  Budi  ",
            plateNumber = "  B 1234 XYZ  ",
            bikeModel = "   ",
        )

        val receipt = state.draftReceipt(id = "draft", createdAt = printedAt)

        assertEquals("draft", receipt.id)
        assertEquals(printedAt, receipt.createdAt)
        assertEquals(item.name, receipt.items.single().name)
        assertEquals(item.price, receipt.items.single().price)
        assertEquals(2, receipt.items.single().qty)
        assertEquals(state.total, receipt.totalAmount)
        assertEquals("Budi", receipt.customerName)
        assertEquals("B 1234 XYZ", receipt.plateNumber)
        assertEquals(null, receipt.vehicleModel)
    }

    @Test
    fun `cashier picks resolve in saved order up to six and isolate extra selected lines`() {
        val items = SampleCatalog.items
        val state = CashierUiState(
            catalog = items,
            cashierPickIds = listOf(items[2].id, items[0].id, "missing-id"),
            lines = listOf(
                CartLine(items[0], 1),
                CartLine(items[6], 2),
            ),
            catalogSearchQuery = "ban",
        )

        assertEquals(listOf(items[2], items[0]), state.cashierPicks)
        assertEquals(listOf(CartLine(items[6], 2)), state.unpinnedSelectedLines)
        assertEquals(
            listOf(items[5], items[6]),
            state.filteredCatalog,
        )
    }
}
