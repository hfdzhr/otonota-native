package id.otonota.nativeapp.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.OtoNotaApplication
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.SampleCatalog
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.printer.EscPosReceiptBuilder
import id.otonota.nativeapp.store.DefaultCatalog
import id.otonota.nativeapp.ui.components.AttentionRule
import id.otonota.nativeapp.ui.components.CatalogListRow
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.CouponEmptyHint
import id.otonota.nativeapp.ui.components.CouponHead
import id.otonota.nativeapp.ui.components.HairlineRule
import id.otonota.nativeapp.ui.components.OtoActionStripButton
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.PrinterStatusBar
import id.otonota.nativeapp.ui.components.ReceiptSheetCard
import id.otonota.nativeapp.ui.components.SectionLabel
import id.otonota.nativeapp.ui.components.ServicePickCard
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Carbon
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow
import id.otonota.nativeapp.util.Rupiah
import kotlinx.coroutines.launch

/** Callbacks the cashier flow needs. Defaults keep previews trivial. */
data class CashierActions(
    val onAddItem: (CatalogItem) -> Unit = {},
    val onIncrement: (String) -> Unit = {},
    val onDecrement: (String) -> Unit = {},
    val onOpenLinePriceEditor: (String) -> Unit = {},
    val onLinePriceInputChange: (String) -> Unit = {},
    val onSaveLinePrice: () -> Unit = {},
    val onDismissLinePriceEditor: () -> Unit = {},
    val onPlateNumberChange: (String) -> Unit = {},
    val onBikeModelChange: (String) -> Unit = {},
    val onCustomerNameChange: (String) -> Unit = {},
    val onOpenHistory: () -> Unit = {},
    val onOpenPrinterSettings: () -> Unit = {},
    val onOpenAllServices: () -> Unit = {},
    val onOpenManagePicks: () -> Unit = {},
    val onPrint: () -> Unit = {},
    val onCatalogSearchChange: (String) -> Unit = {},
    val onToggleManageCatalog: () -> Unit = {},
    val onToggleCashierPick: (String) -> Unit = {},
    val onMoveCashierPick: (String, Boolean) -> Unit = { _, _ -> },
    val onOpenAddCatalogItem: (String) -> Unit = {},
    val onOpenEditCatalogItem: (CatalogItem) -> Unit = {},
    val onRequestDeleteCatalogItem: (CatalogItem) -> Unit = {},
    val onDismissCatalogEditor: () -> Unit = {},
    val onCatalogEditorNameChange: (String) -> Unit = {},
    val onCatalogEditorPriceChange: (String) -> Unit = {},
    val onCatalogEditorCategoryChange: (ServiceCategory) -> Unit = {},
    val onSaveCatalogItem: () -> Unit = {},
    val onConfirmDeleteCatalogItem: () -> Unit = {},
    val onCancelDeleteCatalogItem: () -> Unit = {},
)

@Composable
fun rememberCashierViewModel(viewModelStoreOwner: ViewModelStoreOwner? = null): CashierViewModel {
    val app = LocalContext.current.applicationContext as OtoNotaApplication
    val factory = remember(app) {
        CashierViewModel.factory(
            app.catalogStore,
            app.shopProfileStore,
            app.printerStore,
            app.receiptPrinter,
            app.receiptRepository,
        )
    }
    return if (viewModelStoreOwner != null) {
        viewModel(viewModelStoreOwner = viewModelStoreOwner, factory = factory)
    } else {
        viewModel(factory = factory)
    }
}

internal fun CashierViewModel.toActions(
    onOpenHistory: () -> Unit = {},
    onOpenPrinterSettings: () -> Unit = {},
    onOpenAllServices: () -> Unit = {},
    onOpenManagePicks: () -> Unit = {},
    onPrint: () -> Unit = {},
): CashierActions = CashierActions(
    onAddItem = ::addItem,
    onIncrement = ::increment,
    onDecrement = ::decrement,
    onOpenLinePriceEditor = ::openLinePriceEditor,
    onLinePriceInputChange = ::updateLinePriceInput,
    onSaveLinePrice = ::saveLinePrice,
    onDismissLinePriceEditor = ::dismissLinePriceEditor,
    onPlateNumberChange = ::updatePlateNumber,
    onBikeModelChange = ::updateBikeModel,
    onCustomerNameChange = ::updateCustomerName,
    onOpenHistory = onOpenHistory,
    onOpenPrinterSettings = onOpenPrinterSettings,
    onOpenAllServices = onOpenAllServices,
    onOpenManagePicks = onOpenManagePicks,
    onPrint = onPrint,
    onCatalogSearchChange = ::updateCatalogSearchQuery,
    onToggleManageCatalog = ::toggleManageCatalog,
    onToggleCashierPick = ::toggleCashierPick,
    onMoveCashierPick = ::moveCashierPick,
    onOpenAddCatalogItem = ::openAddCatalogItem,
    onOpenEditCatalogItem = ::openEditCatalogItem,
    onRequestDeleteCatalogItem = ::requestDeleteCatalogItem,
    onDismissCatalogEditor = ::dismissCatalogEditor,
    onCatalogEditorNameChange = ::updateCatalogEditorName,
    onCatalogEditorPriceChange = ::updateCatalogEditorPrice,
    onCatalogEditorCategoryChange = ::updateCatalogEditorCategory,
    onSaveCatalogItem = ::saveCatalogItem,
    onConfirmDeleteCatalogItem = ::confirmDeleteCatalogItem,
    onCancelDeleteCatalogItem = ::cancelDeleteCatalogItem,
)

@Composable
fun CashierRoute(
    onOpenHistory: () -> Unit = {},
    onOpenPrinterSettings: () -> Unit = {},
    onOpenAllServices: () -> Unit = {},
    onOpenManagePicks: () -> Unit = {},
    onPrinted: (Long) -> Unit = {},
    viewModel: CashierViewModel = rememberCashierViewModel(),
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
                viewModel.print()
            }
        }
    }
    CashierScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        actions = viewModel.toActions(
            onOpenHistory = onOpenHistory,
            onOpenPrinterSettings = onOpenPrinterSettings,
            onOpenAllServices = onOpenAllServices,
            onOpenManagePicks = onOpenManagePicks,
            onPrint = {
                if (viewModel.validatePrint() && !waitingForPermission) {
                    if (permissionState.status == BluetoothPermissionStatus.DENIED) {
                        waitingForPermission = true
                        permissionState.request()
                    } else {
                        viewModel.print()
                    }
                }
            },
        ),
    )
}

@Composable
fun CashierScreen(
    state: CashierUiState,
    actions: CashierActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Ground)) {
        // 700dp is the only breakpoint in the system: below it the carbon copy
        // sits under Pilihan Kasir, above it the screen splits into two panes.
        val wide = maxWidth >= 700.dp
        val preview = receiptPreview(state)

        Scaffold(
            containerColor = Ground,
            topBar = {
                CashierHeader(
                    shopName = state.shopName,
                    printerStatus = state.printerStatus,
                    printerName = state.printerName,
                    onOpenHistory = actions.onOpenHistory,
                    onOpenPrinterSettings = actions.onOpenPrinterSettings,
                )
            },
            bottomBar = {
                if (!wide) {
                    TotalBar(
                        total = state.total,
                        printEnabled = !state.isPrinting,
                        isPrinting = state.isPrinting,
                        onPrint = actions.onPrint,
                        modifier = Modifier
                            .imePadding()
                            .navigationBarsPadding(),
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (wide) {
                    WideCashierLayout(
                        state = state,
                        actions = actions,
                        preview = preview,
                    )
                } else {
                    CashierContent(
                        state = state,
                        actions = actions,
                        preview = preview,
                        showReceipt = true,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        CashierDialogs(state = state, actions = actions)
    }
}

@Composable
internal fun CollectCashierErrors(
    viewModel: CashierViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val resources = LocalResources.current
    LaunchedEffect(viewModel, resources) {
        viewModel.events.collect { event ->
            if (event is CashierEvent.Error) {
                launch {
                    snackbarHostState.showSnackbar(resources.getString(event.messageRes))
                }
            }
        }
    }
}

@Composable
internal fun CashierDialogs(
    state: CashierUiState,
    actions: CashierActions,
) {
    state.catalogEditor?.let { editor ->
        CatalogEditorDialog(
            editor = editor,
            onNameChange = actions.onCatalogEditorNameChange,
            onPriceChange = actions.onCatalogEditorPriceChange,
            onCategoryChange = actions.onCatalogEditorCategoryChange,
            onSave = actions.onSaveCatalogItem,
            onDismiss = actions.onDismissCatalogEditor,
        )
    }
    state.linePriceEditor?.let { editor ->
        state.lineOf(editor.itemId)?.let { line ->
            LinePriceDialog(
                editor = editor,
                itemName = line.item.name,
                catalogPrice = state.catalog.firstOrNull { it.id == editor.itemId }?.price ?: line.item.price,
                onPriceChange = actions.onLinePriceInputChange,
                onSave = actions.onSaveLinePrice,
                onDismiss = actions.onDismissLinePriceEditor,
            )
        }
    }
    state.pendingDeleteItem?.let { item ->
        CatalogDeleteConfirmDialog(
            item = item,
            isDeleting = state.isDeletingCatalogItem,
            onConfirm = actions.onConfirmDeleteCatalogItem,
            onDismiss = actions.onCancelDeleteCatalogItem,
        )
    }
}

/** The carbon copy's text, or null while the receipt is still empty. */
@Composable
private fun receiptPreview(state: CashierUiState): String? {
    val defaultShopName = stringResource(R.string.app_name)
    return remember(
        state.lines,
        state.plateNumber,
        state.bikeModel,
        state.customerName,
        state.shopName,
        defaultShopName,
    ) {
        if (state.lines.isEmpty()) {
            null
        } else {
            EscPosReceiptBuilder.previewText(
                receipt = state.draftReceipt(),
                shopName = state.shopName.ifBlank { defaultShopName },
                includeTimestamp = false,
            )
        }
    }
}

@Composable
private fun WideCashierLayout(
    state: CashierUiState,
    actions: CashierActions,
    preview: String?,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        CashierContent(
            state = state,
            actions = actions,
            preview = preview,
            showReceipt = false,
            modifier = Modifier.weight(6f).fillMaxHeight(),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Hairline),
        )
        Column(modifier = Modifier.weight(5f).fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                ReceiptSheetCard(previewText = preview, itemCount = state.itemCount)
            }
            TotalBar(
                total = state.total,
                printEnabled = !state.isPrinting,
                isPrinting = state.isPrinting,
                onPrint = actions.onPrint,
            )
        }
    }
}

@Composable
private fun CashierContent(
    state: CashierUiState,
    actions: CashierActions,
    preview: String?,
    showReceipt: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        VehicleCoupon(state = state, actions = actions)
        ServicePicksSection(state = state, actions = actions)
        if (showReceipt) {
            ReceiptSheetCard(previewText = preview, itemCount = state.itemCount)
        }
    }
}

@Composable
private fun CashierHeader(
    shopName: String,
    printerStatus: PrinterStatus,
    printerName: String?,
    onOpenHistory: () -> Unit,
    onOpenPrinterSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .otoShadow(elevation = 3.dp)
            .background(Paper)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShopMark()
            Spacer(Modifier.width(10.dp))
            Text(
                text = shopName.ifBlank { stringResource(R.string.app_name) },
                style = OtoType.ShopName,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            HeaderTab(
                glyph = OtoGlyph.History,
                contentDescription = stringResource(R.string.action_history),
                onClick = onOpenHistory,
            )
            HeaderTab(
                glyph = OtoGlyph.Settings,
                contentDescription = stringResource(R.string.action_printer_settings),
                onClick = onOpenPrinterSettings,
            )
        }
        HairlineRule(color = SupportWash)
        PrinterStatusBar(
            status = printerStatus,
            printerName = printerName,
            onClick = onOpenPrinterSettings,
        )
        if (printerStatus == PrinterStatus.NOT_SELECTED) {
            AttentionRule()
        }
    }
}

/** The monogram: text, not a logo file, tinted in brand orange wash. */
@Composable
private fun ShopMark() {
    val appName = stringResource(R.string.app_name)
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = Modifier
            .size(29.dp)
            .otoShadow(shape = shape, elevation = 1.5.dp)
            .clip(shape)
            .background(BrandWash, shape)
            .semantics { contentDescription = appName },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.app_monogram),
            style = OtoType.Stamp,
            color = BrandDeep,
        )
    }
}

@Composable
private fun HeaderTab(
    glyph: OtoGlyph,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val innerShape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .otoShadow(shape = innerShape, elevation = 1.5.dp)
                .clip(innerShape)
                .background(Paper, innerShape),
            contentAlignment = Alignment.Center,
        ) {
            OtoIcon(
                glyph = glyph,
                modifier = Modifier.size(19.dp),
                tint = Ink,
                strokeWidth = 2.dp,
            )
        }
    }
}

@Composable
private fun VehicleCoupon(
    state: CashierUiState,
    actions: CashierActions,
) {
    CouponCard {
        CouponHead(
            title = stringResource(R.string.section_vehicle),
            number = "01",
        )
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OtoTextField(
                value = state.plateNumber.replace(" ", ""),
                onValueChange = actions.onPlateNumberChange,
                label = stringResource(R.string.field_plate),
                placeholder = stringResource(R.string.field_plate_hint),
                mono = true,
                inputTransformation = PlateNumberInputTransformation,
                outputTransformation = PlateNumberOutputTransformation,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OtoTextField(
                    value = state.bikeModel,
                    onValueChange = actions.onBikeModelChange,
                    label = stringResource(R.string.field_bike),
                    placeholder = stringResource(R.string.field_bike_hint),
                    modifier = Modifier.weight(1f),
                )
                OtoTextField(
                    value = state.customerName,
                    onValueChange = actions.onCustomerNameChange,
                    label = stringResource(R.string.field_customer),
                    placeholder = stringResource(R.string.field_customer_hint),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ServicePicksSection(
    state: CashierUiState,
    actions: CashierActions,
) {
    val picks = state.cashierPicks
    val unpinnedLines = state.unpinnedSelectedLines

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CouponCard {
            CouponHead(
                title = stringResource(R.string.section_service),
                number = "02",
                trailing = {
                    HeaderAction(
                        label = stringResource(R.string.catalog_manage),
                        onClick = actions.onOpenManagePicks,
                    )
                },
            )
        }

        OtoActionStripButton(
            label = stringResource(R.string.cashier_all_services),
            glyph = OtoGlyph.ChevronRight,
            onClick = actions.onOpenAllServices,
        )

        if (picks.isEmpty()) {
            CouponCard {
                CouponEmptyHint(
                    title = stringResource(R.string.cashier_picks_empty_title),
                    body = stringResource(R.string.cashier_picks_empty_hint),
                )
            }
        } else {
            picks.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { item ->
                        val line = state.lineOf(item.id)
                        ServicePickCard(
                            item = item,
                            quantity = line?.quantity ?: 0,
                            unitPrice = line?.unitPrice ?: item.price,
                            onAdd = { actions.onAddItem(item) },
                            onIncrement = { actions.onIncrement(item.id) },
                            onDecrement = { actions.onDecrement(item.id) },
                            onEditPrice = { actions.onOpenLinePriceEditor(item.id) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (unpinnedLines.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            SectionLabel(text = stringResource(R.string.cashier_extra_selected_label))
            unpinnedLines.forEach { line ->
                CatalogListRow(
                    item = line.item,
                    quantity = line.quantity,
                    unitPrice = line.unitPrice,
                    onAdd = { actions.onAddItem(line.item) },
                    onIncrement = { actions.onIncrement(line.item.id) },
                    onDecrement = { actions.onDecrement(line.item.id) },
                    onEditPrice = { actions.onOpenLinePriceEditor(line.item.id) },
                )
            }
        }
    }
}

@Composable
private fun HeaderAction(label: String, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OtoType.Button.copy(fontSize = 14.sp),
            color = BrandDeep,
        )
    }
}

@Composable
private fun TotalBar(
    total: Long,
    printEnabled: Boolean,
    isPrinting: Boolean,
    onPrint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(elevation = 6.dp)
            .background(Paper),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(BrandDeep),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.total_label).uppercase(),
                    style = OtoType.Label.copy(fontSize = 10.5.sp),
                    color = InkMuted,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = Rupiah.format(total),
                    // Shrinks instead of clipping when the amount outgrows the
                    // bar on a narrow phone.
                    style = OtoType.Amount.copy(
                        fontSize = TextUnit.Unspecified,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    color = Carbon,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 18.sp,
                        maxFontSize = 27.sp,
                        stepSize = 1.sp,
                    ),
                )
            }
            Spacer(Modifier.width(12.dp))
            OtoButton(
                label = stringResource(if (isPrinting) R.string.action_printing else R.string.action_print),
                onClick = onPrint,
                style = OtoButtonStyle.Stamp,
                glyph = if (isPrinting) null else OtoGlyph.Print,
                enabled = printEnabled,
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier.widthIn(min = 132.dp),
            )
        }
    }
}

@Preview(name = "Kasir kosong", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun CashierEmptyPreview() {
    OtoNotaTheme {
        CashierScreen(
            state = CashierUiState(
                shopName = "Bengkel Maju Jaya",
                catalog = SampleCatalog.items,
                cashierPickIds = DefaultCatalog.defaultCashierPickIds,
            ),
            actions = CashierActions(),
        )
    }
}

@Preview(name = "Kasir terisi", showBackground = true, widthDp = 392, heightDp = 900)
@Composable
private fun CashierFilledPreview() {
    val catalog = SampleCatalog.items
    OtoNotaTheme {
        CashierScreen(
            state = CashierUiState(
                shopName = "Bengkel Maju Jaya",
                catalog = catalog,
                cashierPickIds = DefaultCatalog.defaultCashierPickIds,
                lines = listOf(
                    CartLine(catalog[0], 2),
                    CartLine(catalog[3], 1),
                ),
                plateNumber = "B 1234 XYZ",
                bikeModel = "Vario 125",
                customerName = "Pak Budi",
                printerName = "Xantri BT-58D",
            ),
            actions = CashierActions(),
        )
    }
}

@Preview(name = "Kasir tablet", showBackground = true, widthDp = 900, heightDp = 700)
@Composable
private fun CashierTabletPreview() {
    val catalog = SampleCatalog.items
    OtoNotaTheme {
        CashierScreen(
            state = CashierUiState(
                shopName = "Bengkel Maju Jaya",
                catalog = catalog,
                cashierPickIds = DefaultCatalog.defaultCashierPickIds,
                lines = listOf(
                    CartLine(catalog[1], 1),
                    CartLine(catalog[5], 2),
                ),
                printerName = "Xantri BT-58D",
            ),
            actions = CashierActions(),
        )
    }
}
