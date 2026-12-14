package id.otonota.nativeapp.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.print.messageRes
import id.otonota.nativeapp.ui.theme.Canvas
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OutlineSoft
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface
import id.otonota.nativeapp.ui.theme.SurfaceVariant
import id.otonota.nativeapp.util.Rupiah
import java.time.format.DateTimeFormatter
import java.util.Locale

private val monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("id-ID"))
private val timeFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("id-ID"))

@Composable
fun HistoryRoute(
    onBack: () -> Unit,
    repository: ReceiptRepository,
    printer: ReceiptPrinter,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.factory(repository, printer)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberBluetoothPermissionState()
    var pendingReprint by remember { mutableStateOf<Receipt?>(null) }

    LaunchedEffect(permission.resultCount) {
        val target = pendingReprint
        if (target != null && permission.resultCount > 0) {
            pendingReprint = null
            if (permission.status == BluetoothPermissionStatus.DENIED) {
                viewModel.reportPermissionDenied()
            } else {
                viewModel.reprint(target)
            }
        }
    }

    HistoryScreen(
        state = state,
        onBack = onBack,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onSearchChange = viewModel::updateSearchQuery,
        onReprint = { receipt ->
            if (permission.status == BluetoothPermissionStatus.DENIED) {
                pendingReprint = receipt
                permission.request()
            } else {
                viewModel.reprint(receipt)
            }
        },
        onRequestDelete = viewModel::requestDelete,
        onCancelDelete = viewModel::cancelDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onDismissPrintError = viewModel::dismissPrintError,
        onDismissDeleteError = viewModel::dismissDeleteError,
    )
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchChange: (String) -> Unit,
    onReprint: (Receipt) -> Unit,
    onRequestDelete: (Receipt) -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissPrintError: () -> Unit,
    onDismissDeleteError: () -> Unit,
) {
    Scaffold(
        containerColor = Canvas,
        topBar = { HistoryTopBar(onBack) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                MonthSelector(
                    label = state.selectedMonth.format(monthFormat),
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                )
            }
            item {
                MonthlySummary(state.monthlyTotal, state.receiptCount)
            }
            item {
                OtoTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    label = stringResource(R.string.history_search_label),
                    placeholder = stringResource(R.string.history_search_hint),
                )
            }
            item {
                Text(
                    text = stringResource(R.string.history_list_title),
                    style = OtoType.Label,
                    color = InkMuted,
                )
            }
            when {
                state.isLoading -> item { HistoryMessage(R.string.history_loading) }
                state.loadFailed -> item { HistoryMessage(R.string.history_load_error) }
                state.visibleReceipts.isEmpty() -> item {
                    HistoryMessage(
                        if (state.searchQuery.isBlank()) R.string.history_empty_month
                        else R.string.history_empty_search,
                    )
                }
                else -> items(state.visibleReceipts, key = { it.id }) { receipt ->
                    ReceiptHistoryCard(
                        receipt = receipt,
                        isPrinting = state.isPrinting,
                        onReprint = { onReprint(receipt) },
                        onDelete = { onRequestDelete(receipt) },
                    )
                }
            }
        }
    }

    if (state.pendingDeleteId != null) {
        val receipt = state.receipts.firstOrNull { it.id == state.pendingDeleteId }
        AlertDialog(
            onDismissRequest = onCancelDelete,
            shape = RoundedCornerShape(24.dp),
            title = { Text(stringResource(R.string.history_delete_title), style = OtoType.Title) },
            text = {
                Text(
                    stringResource(
                        R.string.history_delete_message,
                        receipt?.createdAt?.format(timeFormat).orEmpty(),
                    ),
                    style = OtoType.Body,
                )
            },
            confirmButton = {
                OtoButton(
                    label = stringResource(R.string.history_confirm_delete),
                    onClick = onConfirmDelete,
                    enabled = !state.isDeleting,
                    style = OtoButtonStyle.Primary,
                    height = 56.dp,
                )
            },
            dismissButton = {
                OtoButton(
                    label = stringResource(R.string.history_cancel_delete),
                    onClick = onCancelDelete,
                    enabled = !state.isDeleting,
                    style = OtoButtonStyle.Outlined,
                    height = 56.dp,
                )
            },
        )
    }
    state.printError?.let { reason ->
        HistoryErrorDialog(stringResource(reason.messageRes()), onDismissPrintError)
    }
    if (state.deleteFailed) {
        HistoryErrorDialog(stringResource(R.string.history_delete_error), onDismissDeleteError)
    }
}

@Composable
private fun HistoryTopBar(onBack: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val backLabel = stringResource(R.string.action_back)
    Column(Modifier.fillMaxWidth().background(Surface).statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceVariant)
                    .semantics { contentDescription = backLabel }
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBack()
                    },
                contentAlignment = Alignment.Center,
            ) {
                OtoIcon(OtoGlyph.ArrowBack, Modifier.size(22.dp), tint = Ink)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.history_title),
                style = OtoType.Title,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(OutlineSoft))
    }
}

@Composable
private fun MonthSelector(
    label: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        MonthArrow(OtoGlyph.ArrowBack, R.string.history_previous_month, onPreviousMonth)
        Text(
            text = label.replaceFirstChar { it.titlecase(Locale.forLanguageTag("id-ID")) },
            style = OtoType.Title,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        MonthArrow(OtoGlyph.ChevronRight, R.string.history_next_month, onNextMonth)
    }
}

@Composable
private fun MonthArrow(glyph: OtoGlyph, labelRes: Int, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val description = stringResource(labelRes)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.5.dp, OutlineSoft, RoundedCornerShape(12.dp))
            .semantics { contentDescription = description }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        OtoIcon(glyph, Modifier.size(22.dp), tint = Ink)
    }
}

@Composable
private fun MonthlySummary(total: Long, count: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .border(1.5.dp, OutlineSoft, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.history_summary_title), style = OtoType.Label, color = InkMuted)
        Text(
            text = Rupiah.format(total),
            style = OtoType.Display.copy(fontSize = TextUnit.Unspecified, lineHeight = TextUnit.Unspecified),
            color = Ink,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 32.sp, stepSize = 1.sp),
        )
        Text(pluralStringResource(R.plurals.history_receipt_count, count, count), style = OtoType.Body, color = InkMuted)
    }
}

@Composable
private fun ReceiptHistoryCard(
    receipt: Receipt,
    isPrinting: Boolean,
    onReprint: () -> Unit,
    onDelete: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.5.dp, OutlineSoft, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = receipt.plateNumber?.takeIf { it.isNotBlank() }
                ?: receipt.customerName?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.history_no_plate),
            style = OtoType.Title,
            color = Ink,
        )
        if (!receipt.customerName.isNullOrBlank() && !receipt.plateNumber.isNullOrBlank()) {
            Text(receipt.customerName, style = OtoType.Body, color = InkMuted)
        }
        if (!receipt.vehicleModel.isNullOrBlank()) {
            Text(receipt.vehicleModel, style = OtoType.Body, color = InkMuted)
        }
        Text(
            stringResource(R.string.history_transaction_time, receipt.createdAt.format(timeFormat)),
            style = OtoType.Caption,
            color = InkMuted,
        )
        Text(Rupiah.format(receipt.totalAmount), style = OtoType.Title, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OtoButton(
                label = stringResource(R.string.history_print_again),
                onClick = onReprint,
                style = OtoButtonStyle.Print,
                enabled = !isPrinting,
                modifier = Modifier.weight(1f),
                height = 58.dp,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
            )
            OtoButton(
                label = stringResource(R.string.history_delete),
                onClick = onDelete,
                style = OtoButtonStyle.Outlined,
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun HistoryMessage(messageRes: Int) {
    Text(
        stringResource(messageRes),
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        style = OtoType.Body,
        color = InkMuted,
    )
}

@Composable
private fun HistoryErrorDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(stringResource(R.string.history_title), style = OtoType.Title) },
        text = { Text(message, style = OtoType.Body) },
        confirmButton = {
            OtoButton(
                label = stringResource(R.string.history_dismiss_error),
                onClick = onDismiss,
                style = OtoButtonStyle.Primary,
                modifier = Modifier.fillMaxWidth(),
                height = 56.dp,
            )
        },
    )
}
