package id.otonota.nativeapp.ui.success

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.util.Rupiah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class SuccessViewModel(
    total: Long,
    receipt: Receipt? = null,
    shopName: String = "",
    shopAddress: String = "",
    private val printer: ReceiptPrinter? = null,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SuccessUiState(
            total = receipt?.totalAmount ?: total,
            receivedRaw = receipt?.paidAmount?.toString().orEmpty(),
            receipt = receipt,
            shopName = shopName,
            shopAddress = shopAddress,
        ),
    )
    val uiState: StateFlow<SuccessUiState> = _uiState.asStateFlow()

    fun updateReceived(raw: String) {
        _uiState.update { it.copy(receivedRaw = Rupiah.digitsOnly(raw)) }
    }

    fun reprint() {
        val target = _uiState.value.receipt ?: return
        val activePrinter = printer ?: return
        if (_uiState.value.isPrinting) return
        val stamp = now()
        _uiState.update { it.copy(isPrinting = true, printError = null) }
        viewModelScope.launch {
            try {
                when (val result = activePrinter.print(target, reprintAt = stamp)) {
                    PrintResult.Success -> _uiState.update { it.copy(reprintAt = stamp) }
                    is PrintResult.Failure -> _uiState.update { it.copy(printError = result.reason) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(printError = PrintFailureReason.IO_ERROR) }
            } finally {
                _uiState.update { it.copy(isPrinting = false) }
            }
        }
    }

    fun reportPermissionDenied() {
        _uiState.update { it.copy(printError = PrintFailureReason.PERMISSION_DENIED) }
    }

    fun dismissPrintError() {
        _uiState.update { it.copy(printError = null) }
    }

    companion object {
        fun factory(
            total: Long,
            receipt: Receipt?,
            shopName: String,
            shopAddress: String,
            printer: ReceiptPrinter,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(SuccessViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return SuccessViewModel(
                    total = total,
                    receipt = receipt,
                    shopName = shopName,
                    shopAddress = shopAddress,
                    printer = printer,
                ) as T
            }
        }
    }
}
