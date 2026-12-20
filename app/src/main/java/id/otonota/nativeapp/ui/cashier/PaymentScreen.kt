package id.otonota.nativeapp.ui.cashier

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.HairlineRule
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.RupiahOutputTransformation
import id.otonota.nativeapp.ui.components.SecondaryTopBar
import id.otonota.nativeapp.ui.components.StepperRail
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
import id.otonota.nativeapp.ui.theme.SuccessGreen
import id.otonota.nativeapp.ui.theme.SuccessWash
import id.otonota.nativeapp.ui.theme.otoShadow
import id.otonota.nativeapp.util.Rupiah
import kotlinx.coroutines.launch

@Composable
fun PaymentRoute(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onPrinted: (Long) -> Unit,
) {
    val resources = LocalResources.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val permissionState = rememberBluetoothPermissionState()
    val currentOnPrinted by rememberUpdatedState(onPrinted)
    var waitingForPermission by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel, resources) {
        viewModel.events.collect { event ->
            when (event) {
                is CashierEvent.Error -> launch {
                    snackbarHostState.showSnackbar(resources.getString(event.messageRes))
                }
                is CashierEvent.Printed -> currentOnPrinted(event.total)
            }
        }
    }
    LaunchedEffect(permissionState.resultCount) {
        if (waitingForPermission && permissionState.resultCount > 0) {
            waitingForPermission = false
            if (permissionState.status == BluetoothPermissionStatus.DENIED) {
                snackbarHostState.showSnackbar(resources.getString(R.string.bluetooth_permission_denied))
            } else {
                viewModel.print(requireCashCover = true)
            }
        }
    }

    PaymentScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        onSelectMethod = viewModel::selectPaymentMethod,
        onCashReceivedChange = viewModel::updateCashReceived,
        onPrintNow = {
            if (viewModel.validatePrint(requireCashCover = true) && !waitingForPermission) {
                if (permissionState.status == BluetoothPermissionStatus.DENIED) {
                    waitingForPermission = true
                    permissionState.request()
                } else {
                    viewModel.print(requireCashCover = true)
                }
            }
        },
    )
}

@Composable
fun PaymentScreen(
    state: CashierUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit,
    onCashReceivedChange: (String) -> Unit,
    onPrintNow: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    Scaffold(
        containerColor = Ground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SecondaryTopBar(
                title = stringResource(R.string.payment_title),
                onBack = onBack,
                bottomContent = {
                    StepperRail(
                        step1Done = true,
                        step2Done = true,
                        step3Done = true,
                        progressFraction = 1f,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                    )
                },
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .otoShadow(elevation = 8.dp)
                    .background(Paper)
                    .imePadding()
                    .navigationBarsPadding(),
            ) {
                HairlineRule(color = Hairline)
                OtoButton(
                    label = stringResource(if (state.isPrinting) R.string.action_printing else R.string.action_print_now),
                    onClick = onPrintNow,
                    style = OtoButtonStyle.Stamp,
                    glyph = if (state.isPrinting) null else OtoGlyph.Print,
                    enabled = !state.isPrinting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VehicleSummaryBanner(state)

            CouponCard {
                Column(modifier = Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.payment_items_title),
                            style = OtoType.SectionTitle,
                            color = Ink,
                            modifier = Modifier.weight(1f),
                        )
                        OtoTextButton(
                            label = stringResource(R.string.payment_edit_items),
                            onClick = onBack,
                            color = BrandDeep,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.lines.forEach { line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${line.quantity}× ${line.item.name}",
                                    style = OtoType.Body.copy(fontSize = 16.sp),
                                    color = Ink,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = Rupiah.format(line.subtotal),
                                    style = OtoType.Figure,
                                    color = Ink,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HairlineRule(color = Hairline)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.total_label),
                            style = OtoType.BodyStrong,
                            color = Ink,
                        )
                        Text(
                            text = Rupiah.format(state.total),
                            style = OtoType.Amount,
                            color = Ink,
                        )
                    }
                }
            }

            CouponCard {
                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.payment_method_title),
                        style = OtoType.SectionTitle,
                        color = Ink,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MethodPill(
                            label = stringResource(R.string.payment_method_cash),
                            selected = state.paymentMethod == PaymentMethod.CASH,
                            onClick = { onSelectMethod(PaymentMethod.CASH) },
                            modifier = Modifier.weight(1f),
                        )
                        MethodPill(
                            label = stringResource(R.string.payment_method_qris),
                            selected = state.paymentMethod == PaymentMethod.QRIS,
                            onClick = { onSelectMethod(PaymentMethod.QRIS) },
                            modifier = Modifier.weight(1f),
                        )
                        MethodPill(
                            label = stringResource(R.string.payment_method_transfer),
                            selected = state.paymentMethod == PaymentMethod.TRANSFER,
                            onClick = { onSelectMethod(PaymentMethod.TRANSFER) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            when (state.paymentMethod) {
                PaymentMethod.CASH -> CashCalculatorCard(
                    state = state,
                    onCashReceivedChange = onCashReceivedChange,
                )

                PaymentMethod.QRIS -> QrisInfoCard(total = state.total)

                PaymentMethod.TRANSFER -> TransferBankCard(
                    state = state,
                    onOpenSettings = onOpenSettings,
                    onCopyBank = {
                        val bank = state.bankName.trim().uppercase()
                        val account = state.bankAccount.trim()
                        val holder = state.bankHolder.trim().ifBlank { state.shopName }
                        val text = buildString {
                            if (bank.isNotEmpty()) appendLine("Bank: $bank")
                            appendLine("No. Rekening: $account")
                            if (holder.isNotEmpty()) appendLine("Atas Nama: $holder")
                            append("Nominal: ${Rupiah.format(state.total)}")
                        }
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Rekening Transfer", text))
                        Toast.makeText(
                            context,
                            resources.getString(R.string.payment_transfer_copied),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                )
            }
        }
    }
}

@Composable
private fun VehicleSummaryBanner(state: CashierUiState) {
    val shape = RoundedCornerShape(22.dp)
    val badgeShape = RoundedCornerShape(10.dp)
    val plate = state.plateNumber.trim().ifEmpty { stringResource(R.string.payment_no_plate_badge) }
    val bike = state.bikeModel.trim().ifEmpty { stringResource(R.string.payment_unknown_bike) }
    val customer = listOf(state.customerName.trim(), state.customerPhone.trim())
        .filter { it.isNotEmpty() }
        .joinToString(" · ")
        .ifEmpty { stringResource(R.string.payment_general_customer) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Ink, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .border(1.5.dp, Paper.copy(alpha = 0.7f), badgeShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = plate,
                style = OtoType.Plate.copy(fontSize = 15.sp),
                color = Paper,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bike,
                style = OtoType.BodyStrong.copy(fontSize = 16.sp),
                color = Paper,
            )
            Text(
                text = customer,
                style = OtoType.Meta.copy(fontSize = 13.5.sp),
                color = Paper.copy(alpha = 0.75f),
            )
        }
    }
}

@Composable
private fun MethodPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .otoShadow(shape = shape, elevation = if (selected) 5.dp else 0.dp)
            .clip(shape)
            .background(if (selected) Paper else Ground, shape)
            .border(1.5.dp, if (selected) Brand else Hairline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OtoType.Button,
            color = if (selected) Ink else InkMuted,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CashCalculatorCard(
    state: CashierUiState,
    onCashReceivedChange: (String) -> Unit,
) {
    val quickAmounts = listOf(0L, 100_000L, 150_000L, 200_000L)
    CouponCard {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.payment_cash_title),
                    style = OtoType.SectionTitle,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.payment_cash_subtitle),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickAmounts.forEach { preset ->
                    val target = if (preset == 0L) state.total else preset
                    val label = if (preset == 0L) {
                        stringResource(R.string.payment_cash_exact)
                    } else {
                        Rupiah.format(preset)
                    }
                    val selected = state.cashReceived == target && state.cashReceivedRaw.isNotEmpty()
                    val pillShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(pillShape)
                            .background(if (selected) BrandWash else Ground, pillShape)
                            .border(1.5.dp, if (selected) Brand else Hairline, pillShape)
                            .clickable { onCashReceivedChange(target.toString()) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = OtoType.Label.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = if (selected) BrandDeep else Ink,
                        )
                    }
                }
            }

            OtoTextField(
                value = state.cashReceivedRaw,
                onValueChange = onCashReceivedChange,
                label = stringResource(R.string.payment_cash_input_label),
                placeholder = "0",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                mono = true,
                prefixText = "Rp",
                inputTransformation = DigitsOnlyCashTransformation,
                outputTransformation = RupiahOutputTransformation,
            )

            val changeBoxShape = RoundedCornerShape(20.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(changeBoxShape)
                    .background(if (state.hasCashShortfall) StampRedWash else SuccessWash, changeBoxShape)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        if (state.hasCashShortfall) R.string.payment_shortfall_label else R.string.success_change_label,
                    ),
                    style = OtoType.BodyStrong.copy(fontSize = 16.sp),
                    color = if (state.hasCashShortfall) StampRed else SuccessGreen,
                )
                Text(
                    text = Rupiah.format(
                        if (state.hasCashShortfall) state.total - state.cashReceived else state.cashChange,
                    ),
                    style = OtoType.Amount.copy(fontSize = 23.sp),
                    color = Ink,
                )
            }
        }
    }
}

@Composable
private fun QrisInfoCard(total: Long) {
    CouponCard {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            val iconShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(iconShape)
                    .background(BrandWash, iconShape),
                contentAlignment = Alignment.Center,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.QrCode,
                    modifier = Modifier.size(24.dp),
                    tint = BrandDeep,
                    strokeWidth = 2.1.dp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.payment_qris_title),
                    style = OtoType.SectionTitle,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.payment_qris_body, Rupiah.format(total)),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }
        }
    }
}

@Composable
private fun TransferBankCard(
    state: CashierUiState,
    onOpenSettings: () -> Unit,
    onCopyBank: () -> Unit,
) {
    val hasBank = state.bankName.isNotBlank() && state.bankAccount.isNotBlank()
    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.payment_transfer_title),
                        style = OtoType.SectionTitle,
                        color = Ink,
                    )
                    Text(
                        text = stringResource(R.string.payment_transfer_subtitle),
                        style = OtoType.Meta,
                        color = InkMuted,
                    )
                }
                OtoTextButton(
                    label = stringResource(R.string.payment_transfer_change),
                    onClick = onOpenSettings,
                    color = BrandDeep,
                )
            }

            if (hasBank) {
                val darkShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(darkShape)
                        .background(Ink, darkShape)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val bankShape = RoundedCornerShape(50)
                        Box(
                            modifier = Modifier
                                .clip(bankShape)
                                .background(Brand, bankShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = state.bankName.trim().uppercase(),
                                style = OtoType.Label,
                                color = Ink,
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.payment_transfer_holder,
                                state.bankHolder.trim().ifBlank { state.shopName },
                            ),
                            style = OtoType.Meta,
                            color = Paper.copy(alpha = 0.8f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = state.bankAccount.trim().chunked(4).joinToString(" "),
                            style = OtoType.Amount.copy(fontSize = 21.sp),
                            color = Paper,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        val copyShape = RoundedCornerShape(50)
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(copyShape)
                                .background(Paper.copy(alpha = 0.14f), copyShape)
                                .clickable(onClick = onCopyBank)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OtoIcon(
                                glyph = OtoGlyph.Copy,
                                modifier = Modifier.size(17.dp),
                                tint = Paper,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.payment_transfer_copy),
                                style = OtoType.Label,
                                color = Paper,
                            )
                        }
                    }

                    HairlineRule(color = Paper.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.payment_transfer_amount),
                            style = OtoType.Meta,
                            color = Paper.copy(alpha = 0.78f),
                        )
                        Text(
                            text = Rupiah.format(state.total),
                            style = OtoType.Figure.copy(fontSize = 18.sp),
                            color = Brand,
                        )
                    }
                }
            } else {
                val emptyShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(emptyShape)
                        .background(Ground, emptyShape)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.payment_transfer_missing_title),
                        style = OtoType.BodyStrong,
                        color = Ink,
                    )
                    Text(
                        text = stringResource(R.string.payment_transfer_missing_body),
                        style = OtoType.Meta,
                        color = InkMuted,
                    )
                    OtoButton(
                        label = stringResource(R.string.payment_transfer_open_settings),
                        onClick = onOpenSettings,
                        style = OtoButtonStyle.Outlined,
                    )
                }
            }
        }
    }
}

private val DigitsOnlyCashTransformation = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) {
        revertAllChanges()
    }
}
