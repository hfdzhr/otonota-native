package id.otonota.nativeapp.ui.splash

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `splash waits 1800ms before marking state finished`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        assertEquals(1_800L, SPLASH_DURATION_MS)
        val viewModel = SplashViewModel()

        runCurrent()
        assertFalse(viewModel.uiState.value.finished)

        advanceTimeBy(1_799L)
        runCurrent()
        assertFalse(viewModel.uiState.value.finished)

        advanceTimeBy(1L)
        runCurrent()
        assertTrue(viewModel.uiState.value.finished)
    }
}
