package id.otonota.nativeapp.ui.success

import androidx.lifecycle.ViewModel
import id.otonota.nativeapp.util.Rupiah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SuccessViewModel(total: Long) : ViewModel() {
    private val _uiState = MutableStateFlow(SuccessUiState(total = total))
    val uiState: StateFlow<SuccessUiState> = _uiState.asStateFlow()

    fun updateReceived(raw: String) {
        _uiState.update { it.copy(receivedRaw = Rupiah.digitsOnly(raw)) }
    }
}
