package id.otonota.nativeapp.ui.success

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.OtoNotaApplication
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.printer.EscPosReceiptBuilder
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoIconButton
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.ReceiptSheetCard
import id.otonota.nativeapp.ui.components.RupiahOutputTransformation
import id.otonota.nativeapp.ui.print.messageRes
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.SuccessGreen
import id.otonota.nativeapp.ui.theme.otoShadow
import id.otonota.nativeapp.util.Rupiah

@Composable
fun SuccessRoute(
    total: Long,
    receipt: Receipt? = null,
    shopName: String = "",
    shopAddress: String = "",
    onNewTransaction: () -> Unit,
    onViewHistory: () -> Unit = {},
) {
    val app = LocalContext.current.applicationContext as OtoNotaApplication
    val viewModel: SuccessViewModel = viewModel(
        factory = SuccessViewModel.factory(
            total = total,
            receipt = receipt,
            shopName = shopName,
            shopAddress = shopAddress,
            printer = app.receiptPrinter,
        ),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberBluetoothPermissionState()
    var pendingReprint by remember { mutableStateOf(false) }

    LaunchedEffect(permission.resultCount) {
        if (pendingReprint && permission.resultCount > 0) {
            pendingReprint = false
            if (permission.status == BluetoothPermissionStatus.DENIED) {
                viewModel.reportPermissionDenied()
            } else {
                viewModel.reprint()
            }
        }
    }

    BackHandler(onBack = onNewTransaction)
    SuccessScreen(
        state = state,
        onReceivedChange = viewModel::updateReceived,
        onReprint = {
            if (permission.status == BluetoothPermissionStatus.DENIED) {
                pendingReprint = true
                permission.request()
            } else {
                viewModel.reprint()
            }
        },
        onDismissPrintError = viewModel::dismissPrintError,
        onNewTransaction = onNewTransaction,
        onViewHistory = onViewHistory,
    )
}

@Composable
fun SuccessScreen(
    state: SuccessUiState,
    onReceivedChange: (String) -> Unit,
    onReprint: () -> Unit = {},
    onDismissPrintError: () -> Unit = {},
    onNewTransaction: () -> Unit,
    onViewHistory: () -> Unit = {},
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val receipt = state.receipt
    val defaultShopName = stringResource(R.string.app_name)
    val effectiveShopName = state.shopName.ifBlank { defaultShopName }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val previewText = remember(receipt, effectiveShopName, state.reprintAt) {
        receipt?.let {
            EscPosReceiptBuilder.previewText(
                receipt = it,
                shopName = effectiveShopName,
                includeTimestamp = true,
                reprintAt = state.reprintAt,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ground)
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .otoShadow(shape = CircleShape, elevation = 5.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.Check,
                    modifier = Modifier.size(34.dp),
                    tint = Paper,
                    strokeWidth = 3.dp,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.success_printed),
                    style = OtoType.ScreenTitle.copy(fontSize = 24.sp),
                    color = Ink,
                )
                if (receipt != null) {
                    val meta = listOfNotNull(
                        receipt.customerName?.takeIf { it.isNotBlank() },
                        receipt.plateNumber?.takeIf { it.isNotBlank() },
                        receipt.vehicleModel?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = OtoType.Meta,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Text(
                text = Rupiah.format(state.total),
                style = OtoType.AmountLarge.copy(
                    fontSize = TextUnit.Unspecified,
                    lineHeight = TextUnit.Unspecified,
                ),
                color = Ink,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 24.sp,
                    maxFontSize = 36.sp,
                    stepSize = 1.sp,
                ),
            )

            val summaryText = when {
                receipt?.paymentMethod == PaymentMethod.QRIS ->
                    stringResource(R.string.success_qris_paid)
                receipt?.paymentMethod == PaymentMethod.TRANSFER -> {
                    val bankSuffix = receipt.bankName?.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
                    stringResource(R.string.success_transfer_paid, bankSuffix)
                }
                receipt?.paidAmount != null -> {
                    val change = receipt.changeAmount ?: (receipt.paidAmount - receipt.totalAmount).coerceAtLeast(0L)
                    stringResource(
                        R.string.success_cash_summary,
                        Rupiah.format(receipt.paidAmount),
                        Rupiah.format(change),
                    )
                }
                else -> null
            }

            if (summaryText != null) {
                val pillShape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(Paper, pillShape)
                        .border(1.dp, Hairline, pillShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = summaryText,
                        style = OtoType.Label,
                        color = Ink,
                    )
                }
            } else {
                // Fallback change calculator when opened without a full Receipt payload
                CouponCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OtoTextField(
                            value = state.receivedRaw,
                            onValueChange = onReceivedChange,
                            label = stringResource(R.string.success_received_label),
                            placeholder = stringResource(R.string.success_received_hint),
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                            mono = true,
                            prefixText = "Rp",
                            inputTransformation = DigitsOnlyInputTransformation,
                            outputTransformation = RupiahOutputTransformation,
                        )
                        if (state.hasShortfall) {
                            Text(
                                text = stringResource(R.string.success_shortfall),
                                style = OtoType.BodyStrong,
                                color = StampRed,
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.success_change_label),
                                    style = OtoType.Label,
                                    color = InkMuted,
                                )
                                Text(
                                    text = Rupiah.format(state.change),
                                    style = OtoType.Amount,
                                    color = Ink,
                                )
                            }
                        }
                    }
                }
            }

            if (previewText != null && receipt != null) {
                ReceiptSheetCard(
                    previewText = previewText,
                    itemCount = receipt.items.sumOf { it.qty },
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OtoButton(
                    label = stringResource(R.string.success_new_transaction),
                    onClick = onNewTransaction,
                    style = OtoButtonStyle.Stamp,
                    glyph = OtoGlyph.Plus,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (receipt != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OtoButton(
                            label = stringResource(R.string.success_save_image),
                            onClick = {
                                val bmp = ReceiptImageExporter.renderBitmap(
                                    context = context,
                                    receipt = receipt,
                                    shopName = effectiveShopName,
                                    shopAddress = state.shopAddress,
                                    reprintAt = state.reprintAt,
                                )
                                previewBitmap = bmp
                                val fileName = "Struk-OtoNota-${System.currentTimeMillis()}.png"
                                val uri = ReceiptImageExporter.saveToGallery(context, bmp, fileName)
                                val msg = if (uri != null) {
                                    resources.getString(R.string.receipt_image_saved, fileName)
                                } else {
                                    resources.getString(R.string.receipt_image_save_failed)
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            style = OtoButtonStyle.Outlined,
                            glyph = OtoGlyph.Download,
                            modifier = Modifier.weight(1f),
                        )
                        OtoButton(
                            label = stringResource(R.string.success_share_image),
                            onClick = {
                                val bmp = ReceiptImageExporter.renderBitmap(
                                    context = context,
                                    receipt = receipt,
                                    shopName = effectiveShopName,
                                    shopAddress = state.shopAddress,
                                    reprintAt = state.reprintAt,
                                )
                                ReceiptImageExporter.shareImage(
                                    context = context,
                                    bitmap = bmp,
                                    receipt = receipt,
                                    shopName = effectiveShopName,
                                )
                            },
                            style = OtoButtonStyle.Outlined,
                            glyph = OtoGlyph.Share,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    OtoButton(
                        label = stringResource(if (state.isPrinting) R.string.action_printing else R.string.history_print_again),
                        onClick = onReprint,
                        style = OtoButtonStyle.Outlined,
                        glyph = if (state.isPrinting) null else OtoGlyph.Print,
                        enabled = !state.isPrinting,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OtoTextButton(
                    label = stringResource(R.string.success_view_history),
                    onClick = onViewHistory,
                    color = BrandDeep,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }

    previewBitmap?.let { bmp ->
        if (receipt != null) {
            Dialog(
                onDismissRequest = { previewBitmap = null },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                val modalShape = RoundedCornerShape(28.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .otoShadow(shape = modalShape, elevation = 8.dp)
                        .clip(modalShape)
                        .background(Paper, modalShape)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.receipt_image_modal_title),
                                style = OtoType.ScreenTitle,
                                color = Ink,
                            )
                            Text(
                                text = stringResource(R.string.receipt_image_modal_subtitle),
                                style = OtoType.Meta,
                                color = InkMuted,
                            )
                        }
                        OtoIconButton(
                            glyph = OtoGlyph.Close,
                            contentDescription = stringResource(R.string.catalog_cancel),
                            onClick = { previewBitmap = null },
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .clip(RoundedCornerShape(18.dp))
                            .background(Ground)
                            .border(1.dp, Hairline, RoundedCornerShape(18.dp))
                            .padding(8.dp),
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = stringResource(R.string.receipt_image_modal_title),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OtoButton(
                            label = stringResource(R.string.receipt_image_download),
                            onClick = {
                                val fileName = "Struk-OtoNota-${System.currentTimeMillis()}.png"
                                val uri = ReceiptImageExporter.saveToGallery(context, bmp, fileName)
                                val msg = if (uri != null) {
                                    resources.getString(R.string.receipt_image_saved, fileName)
                                } else {
                                    resources.getString(R.string.receipt_image_save_failed)
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            style = OtoButtonStyle.Outlined,
                            modifier = Modifier.weight(1f),
                        )
                        OtoButton(
                            label = stringResource(R.string.receipt_image_share),
                            onClick = {
                                ReceiptImageExporter.shareImage(
                                    context = context,
                                    bitmap = bmp,
                                    receipt = receipt,
                                    shopName = effectiveShopName,
                                )
                            },
                            style = OtoButtonStyle.Stamp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    state.printError?.let { reason ->
        AlertDialog(
            onDismissRequest = onDismissPrintError,
            shape = RoundedCornerShape(28.dp),
            containerColor = Paper,
            title = {
                Text(
                    text = stringResource(R.string.history_print_again),
                    style = OtoType.ScreenTitle,
                    color = Ink,
                )
            },
            text = {
                Text(
                    text = stringResource(reason.messageRes()),
                    style = OtoType.Body,
                    color = InkMuted,
                )
            },
            confirmButton = {
                OtoButton(
                    label = stringResource(R.string.history_dismiss_error),
                    onClick = onDismissPrintError,
                    style = OtoButtonStyle.Primary,
                )
            },
        )
    }
}

private val DigitsOnlyInputTransformation = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) {
        revertAllChanges()
    }
}
