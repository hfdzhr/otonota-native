package id.otonota.nativeapp.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Short brand pause matching the Flutter splash before opening Cashier (ADR-0001). */
const val SPLASH_DURATION_MS = 1_800L

/**
 * Waits briefly to display the brand screen without touching Bluetooth or
 * opening any RFCOMM socket (ADR-0001).
 */
class SplashViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MS)
            _uiState.value = SplashUiState(finished = true)
        }
    }
}
