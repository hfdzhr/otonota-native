package id.otonota.nativeapp.ui.cashier

import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CashierViewModelTest {

    private val oil = CatalogItem("oil", "Ganti Oli Mesin", 55_000, ServiceCategory.OIL)
    private val wash = CatalogItem("wash", "Cuci Motor", 15_000, ServiceCategory.WASH)

    @Test
    fun `tapping the same tile twice bumps the existing line`() {
        val viewModel = CashierViewModel()

        viewModel.addItem(oil)
        viewModel.addItem(oil)

        val state = viewModel.uiState.value
        assertEquals(1, state.lines.size)
        assertEquals(2, state.lines.single().quantity)
        assertEquals(110_000L, state.total)
    }

    @Test
    fun `total sums every line`() {
        val viewModel = CashierViewModel()

        viewModel.addItem(oil)
        viewModel.addItem(wash)
        viewModel.addItem(wash)

        assertEquals(85_000L, viewModel.uiState.value.total)
        assertEquals(3, viewModel.uiState.value.itemCount)
    }

    @Test
    fun `decrementing the last unit removes the line`() {
        val viewModel = CashierViewModel()
        viewModel.addItem(oil)

        viewModel.decrement(oil.id)

        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals(0L, viewModel.uiState.value.total)
    }

    @Test
    fun `plate number is normalised as the cashier types`() {
        val viewModel = CashierViewModel()

        viewModel.updatePlateNumber("b1234xyz")

        assertEquals("B 1234 XYZ", viewModel.uiState.value.plateNumber)
    }

    @Test
    fun `clear cart keeps the vehicle data`() {
        val viewModel = CashierViewModel()
        viewModel.addItem(oil)
        viewModel.updateBikeModel("Honda Vario")

        viewModel.clearCart()

        assertTrue(viewModel.uiState.value.lines.isEmpty())
        assertEquals("Honda Vario", viewModel.uiState.value.bikeModel)
    }
}
