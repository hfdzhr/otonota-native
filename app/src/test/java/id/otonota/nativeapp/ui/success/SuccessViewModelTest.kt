package id.otonota.nativeapp.ui.success

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuccessViewModelTest {

    @Test
    fun `exact payment leaves no change`() = runTest {
        val model = SuccessViewModel(total = 55_000L)
        model.updateReceived("55000")

        assertEquals(55_000L, model.uiState.value.received)
        assertEquals(0L, model.uiState.value.change)
        assertFalse(model.uiState.value.hasShortfall)
    }

    @Test
    fun `overpayment returns the difference`() = runTest {
        val model = SuccessViewModel(total = 55_000L)
        model.updateReceived("100000")

        assertEquals(45_000L, model.uiState.value.change)
        assertFalse(model.uiState.value.hasShortfall)
    }

    @Test
    fun `underpayment flags shortfall without negative change`() = runTest {
        val model = SuccessViewModel(total = 55_000L)
        model.updateReceived("50000")

        assertTrue(model.uiState.value.hasShortfall)
        assertEquals(0L, model.uiState.value.change)
    }

    @Test
    fun `blank or nonnumeric payment counts as zero`() = runTest {
        val model = SuccessViewModel(total = 55_000L)
        model.updateReceived(" ")
        assertEquals(0L, model.uiState.value.received)

        model.updateReceived("Rp,-")
        assertEquals("", model.uiState.value.receivedRaw)
        assertEquals(0L, model.uiState.value.received)
        assertTrue(model.uiState.value.hasShortfall)
    }

    @Test
    fun `thousands separators and stray characters are ignored`() = runTest {
        val model = SuccessViewModel(total = 55_000L)
        model.updateReceived("Rp 100.000,-")

        assertEquals("100000", model.uiState.value.receivedRaw)
        assertEquals(100_000L, model.uiState.value.received)
        assertEquals(45_000L, model.uiState.value.change)
    }

    @Test
    fun `large total calculates change in long range`() = runTest {
        val model = SuccessViewModel(total = 5_000_000_000L)
        model.updateReceived("6000000000")

        assertEquals(1_000_000_000L, model.uiState.value.change)
        assertFalse(model.uiState.value.hasShortfall)
    }

    @Test
    fun `missing or malformed total arguments fall back to zero`() {
        assertEquals(0L, parseSuccessTotal(null))
        assertEquals(0L, parseSuccessTotal("invalid"))
        assertEquals(0L, parseSuccessTotal("-5"))
        assertEquals(0L, parseSuccessTotal("999999999999999999999999"))
        assertEquals(55_000L, parseSuccessTotal("55000"))
    }

    @Test
    fun `excessive payment digits do not crash or turn negative`() = runTest {
        val model = SuccessViewModel(total = 5_000_000_000L)
        model.updateReceived("999999999999999999999999999")

        assertEquals(Long.MAX_VALUE, model.uiState.value.received)
        assertEquals(Long.MAX_VALUE - 5_000_000_000L, model.uiState.value.change)
    }
}
