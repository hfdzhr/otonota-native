package id.otonota.nativeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.otonota.nativeapp.domain.PrintFailureReason
import id.otonota.nativeapp.domain.PrintResult
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.YearMonth

class HistoryViewModel(
    private val repository: ReceiptRepository,
    private val printer: ReceiptPrinter,
    initialMonth: YearMonth = YearMonth.now(),
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState(selectedMonth = initialMonth))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
    private val month = MutableStateFlow(initialMonth)

    init {
        viewModelScope.launch {
            month.collectLatest { selected ->
                try {
                    repository.observeMonth(selected).collect { receipts ->
                        _uiState.update {
                            it.copy(receipts = receipts, isLoading = false, loadFailed = false)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _uiState.update { it.copy(isLoading = false, loadFailed = true) }
                }
            }
        }
    }

    fun updateSearchQuery(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun previousMonth() = changeMonth(-1)

    fun nextMonth() = changeMonth(1)

    fun reprint(receipt: Receipt) {
        if (_uiState.value.isPrinting) return
        _uiState.update { it.copy(isPrinting = true, printError = null) }
        viewModelScope.launch {
            try {
                val result = printer.print(receipt, reprintAt = now())
                _uiState.update {
                    it.copy(
                        isPrinting = false,
                        printError = (result as? PrintResult.Failure)?.reason,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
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

    fun dismissDeleteError() {
        _uiState.update { it.copy(deleteFailed = false) }
    }

    fun requestDelete(receipt: Receipt) {
        _uiState.update { it.copy(pendingDeleteId = receipt.id, deleteFailed = false) }
    }

    fun cancelDelete() {
        if (!_uiState.value.isDeleting) _uiState.update { it.copy(pendingDeleteId = null) }
    }

    fun confirmDelete() {
        val id = _uiState.value.pendingDeleteId ?: return
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(isDeleting = true, deleteFailed = false) }
        viewModelScope.launch {
            try {
                repository.delete(id)
                _uiState.update { it.copy(pendingDeleteId = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(deleteFailed = true, pendingDeleteId = null) }
            } finally {
                _uiState.update { it.copy(isDeleting = false) }
            }
        }
    }

    private fun changeMonth(offset: Long) {
        val selected = month.value.plusMonths(offset)
        _uiState.update {
            it.copy(
                selectedMonth = selected,
                receipts = emptyList(),
                isLoading = true,
                loadFailed = false,
                pendingDeleteId = null,
            )
        }
        month.value = selected
    }

    companion object {
        fun factory(
            repository: ReceiptRepository,
            printer: ReceiptPrinter,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(HistoryViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return HistoryViewModel(repository, printer) as T
            }
        }
    }
}
