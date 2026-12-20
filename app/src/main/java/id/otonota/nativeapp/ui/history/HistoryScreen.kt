package id.otonota.nativeapp.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptPrinter
import id.otonota.nativeapp.domain.ReceiptRepository
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.HairlineRule
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIconButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.SecondaryTopBar
import id.otonota.nativeapp.ui.components.StateStamp
import id.otonota.nativeapp.ui.print.messageRes
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.StampRedWash
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow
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
        containerColor = Ground,
        topBar = {
            SecondaryTopBar(
                title = stringResource(R.string.history_title),
                backLabel = stringResource(R.string.action_back),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                MonthSelector(
                    label = state.selectedMonth.format(monthFormat)
                        .replaceFirstChar { it.titlecase(Locale.forLanguageTag("id-ID")) },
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
                    leadingGlyph = OtoGlyph.Search,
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
            shape = RoundedCornerShape(28.dp),
            containerColor = Paper,
            title = {
                Text(
                    text = stringResource(R.string.history_delete_title),
                    style = OtoType.ScreenTitle,
                    color = Ink,
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.history_delete_message,
                        receipt?.createdAt?.format(timeFormat).orEmpty(),
                    ),
                    style = OtoType.Body,
                    color = InkMuted,
                )
            },
            confirmButton = {
                OtoButton(
                    label = stringResource(R.string.history_confirm_delete),
                    onClick = onConfirmDelete,
                    enabled = !state.isDeleting,
                    style = OtoButtonStyle.Danger,
                )
            },
            dismissButton = {
                OtoButton(
                    label = stringResource(R.string.history_cancel_delete),
                    onClick = onCancelDelete,
                    enabled = !state.isDeleting,
                    style = OtoButtonStyle.Outlined,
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
private fun MonthSelector(
    label: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    val pillShape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .otoShadow(shape = pillShape, elevation = 2.dp)
            .clip(pillShape)
            .background(Paper, pillShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIconButton(
            glyph = OtoGlyph.ArrowBack,
            contentDescription = stringResource(R.string.history_previous_month),
            onClick = onPreviousMonth,
            size = 48.dp,
            tint = Ink,
            background = SupportWash,
        )
        Text(
            text = label,
            style = OtoType.ScreenTitle,
            color = Ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        OtoIconButton(
            glyph = OtoGlyph.ChevronRight,
            contentDescription = stringResource(R.string.history_next_month),
            onClick = onNextMonth,
            size = 48.dp,
            tint = Ink,
            background = SupportWash,
        )
    }
}

/** Dark black-and-orange monthly summary card matching the web prototype. */
@Composable
private fun MonthlySummary(total: Long, count: Int) {
    CouponCard(background = Ink, elevation = 5.dp) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.history_summary_title),
                    style = OtoType.Label,
                    color = Paper.copy(alpha = 0.78f),
                )
                StateStamp(
                    text = pluralStringResource(R.plurals.history_receipt_count, count, count),
                    color = Ink,
                    background = Brand,
                )
            }
            Text(
                text = Rupiah.format(total),
                style = OtoType.AmountLarge.copy(
                    fontSize = TextUnit.Unspecified,
                    lineHeight = TextUnit.Unspecified,
                ),
                color = Paper,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 22.sp,
                    maxFontSize = 32.sp,
                    stepSize = 1.sp,
                ),
            )
        }
    }
}

@Composable
private fun ReceiptHistoryCard(
    receipt: Receipt,
    isPrinting: Boolean,
    onReprint: () -> Unit,
    onDelete: () -> Unit,
) {
    val plate = receipt.plateNumber?.takeIf { it.isNotBlank() }
    val customer = receipt.customerName?.takeIf { it.isNotBlank() }
    val bike = receipt.vehicleModel?.takeIf { it.isNotBlank() }
    val itemsSummary = receipt.items.joinToString(", ") { "${it.qty}× ${it.name}" }
    val methodText = when (receipt.paymentMethod) {
        PaymentMethod.CASH -> stringResource(R.string.payment_method_cash)
        PaymentMethod.QRIS -> stringResource(R.string.payment_method_qris)
        PaymentMethod.TRANSFER -> receipt.bankName?.takeIf { it.isNotBlank() }?.let {
            stringResource(R.string.payment_method_transfer_bank, it)
        } ?: stringResource(R.string.payment_method_transfer)
    }

    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val badgeShape = RoundedCornerShape(9.dp)
                Box(
                    modifier = Modifier
                        .clip(badgeShape)
                        .background(if (plate != null) Ink else SupportWash, badgeShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = plate ?: stringResource(R.string.history_no_plate),
                        style = if (plate != null) OtoType.Plate.copy(fontSize = 14.sp) else OtoType.Label,
                        color = if (plate != null) Paper else InkMuted,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = receipt.createdAt.format(timeFormat),
                    style = OtoType.MetaMono,
                    color = InkMuted,
                    maxLines = 1,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val headline = listOfNotNull(customer, bike).joinToString(" · ")
                        .ifEmpty { stringResource(R.string.payment_general_customer) }
                    Text(
                        text = headline,
                        style = OtoType.BodyStrong,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    StateStamp(
                        text = methodText,
                        color = BrandDeep,
                        background = BrandWash,
                    )
                }
                if (itemsSummary.isNotEmpty()) {
                    Text(
                        text = itemsSummary,
                        style = OtoType.Meta,
                        color = InkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HairlineRule(color = Hairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = Rupiah.format(receipt.totalAmount),
                    style = OtoType.Amount.copy(fontSize = 20.sp),
                    color = Ink,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                OtoButton(
                    label = stringResource(R.string.history_print_again),
                    onClick = onReprint,
                    style = OtoButtonStyle.Outlined,
                    glyph = OtoGlyph.Print,
                    enabled = !isPrinting,
                    height = 48.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                )
                Spacer(Modifier.width(8.dp))
                OtoIconButton(
                    glyph = OtoGlyph.Trash,
                    contentDescription = stringResource(R.string.history_delete),
                    onClick = onDelete,
                    size = 48.dp,
                    tint = StampRed,
                    background = StampRedWash,
                )
            }
        }
    }
}

@Composable
private fun HistoryMessage(messageRes: Int) {
    CouponCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
        ) {
            Text(
                text = stringResource(messageRes),
                style = OtoType.Body,
                color = InkMuted,
            )
        }
    }
}

@Composable
private fun HistoryErrorDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Paper,
        title = {
            Text(
                text = stringResource(R.string.history_title),
                style = OtoType.ScreenTitle,
                color = Ink,
            )
        },
        text = {
            Text(text = message, style = OtoType.Body, color = InkMuted)
        },
        confirmButton = {
            OtoButton(
                label = stringResource(R.string.history_dismiss_error),
                onClick = onDismiss,
                style = OtoButtonStyle.Primary,
            )
        },
    )
}
