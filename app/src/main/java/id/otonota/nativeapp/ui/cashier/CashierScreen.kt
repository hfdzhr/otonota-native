package id.otonota.nativeapp.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.OtoNotaApplication
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.ui.components.AddServiceTile
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.PrinterStatusPill
import id.otonota.nativeapp.ui.components.ReceiptSheetCard
import id.otonota.nativeapp.ui.components.ServiceTile
import id.otonota.nativeapp.ui.theme.Canvas
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.Outline
import id.otonota.nativeapp.ui.theme.OutlineSoft
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface
import id.otonota.nativeapp.ui.theme.SurfaceVariant
import id.otonota.nativeapp.util.Rupiah
import kotlinx.coroutines.launch

/** Callbacks the cashier screen needs. Defaults keep previews trivial. */
data class CashierActions(
    val onAddItem: (CatalogItem) -> Unit = {},
    val onIncrement: (String) -> Unit = {},
    val onDecrement: (String) -> Unit = {},
    val onPlateNumberChange: (String) -> Unit = {},
    val onBikeModelChange: (String) -> Unit = {},
    val onCustomerNameChange: (String) -> Unit = {},
    val onOpenHistory: () -> Unit = {},
    val onOpenPrinterSettings: () -> Unit = {},
    val onPrint: () -> Unit = {},
    val onToggleManageCatalog: () -> Unit = {},
    val onOpenAddCatalogItem: () -> Unit = {},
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
fun CashierRoute(
    onOpenHistory: () -> Unit = {},
    onOpenPrinterSettings: () -> Unit = {},
    onPrinted: (Long) -> Unit = {},
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val app = context.applicationContext as OtoNotaApplication
    val viewModel: CashierViewModel = viewModel(
        factory = CashierViewModel.factory(
            app.catalogStore, app.shopProfileStore, app.printerStore,
            app.receiptPrinter, app.receiptRepository,
        ),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val permissionState = rememberBluetoothPermissionState()
    val currentOnPrinted by rememberUpdatedState(onPrinted)
    val scope = rememberCoroutineScope()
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
        actions = CashierActions(
            onAddItem = viewModel::addItem,
            onIncrement = viewModel::increment,
            onDecrement = viewModel::decrement,
            onPlateNumberChange = viewModel::updatePlateNumber,
            onBikeModelChange = viewModel::updateBikeModel,
            onCustomerNameChange = viewModel::updateCustomerName,
            onOpenHistory = {
                if (app.receiptRepository != null) {
                    onOpenHistory()
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar(resources.getString(R.string.message_history_not_ready))
                    }
                }
            },
            onOpenPrinterSettings = onOpenPrinterSettings,
            onToggleManageCatalog = viewModel::toggleManageCatalog,
            onOpenAddCatalogItem = viewModel::openAddCatalogItem,
            onOpenEditCatalogItem = viewModel::openEditCatalogItem,
            onRequestDeleteCatalogItem = viewModel::requestDeleteCatalogItem,
            onDismissCatalogEditor = viewModel::dismissCatalogEditor,
            onCatalogEditorNameChange = viewModel::updateCatalogEditorName,
            onCatalogEditorPriceChange = viewModel::updateCatalogEditorPrice,
            onCatalogEditorCategoryChange = viewModel::updateCatalogEditorCategory,
            onSaveCatalogItem = viewModel::saveCatalogItem,
            onConfirmDeleteCatalogItem = viewModel::confirmDeleteCatalogItem,
            onCancelDeleteCatalogItem = viewModel::cancelDeleteCatalogItem,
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
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Canvas)) {
        // 700dp is the only breakpoint in the system: below it the receipt sits
        // under the catalog, above it the screen splits into two panes.
        val wide = maxWidth >= 700.dp

        Scaffold(
            containerColor = Canvas,
            topBar = {
                CashierTopBar(
                    shopName = state.shopName,
                    onHistory = actions.onOpenHistory,
                    onPrinterSettings = actions.onOpenPrinterSettings,
                )
            },
            bottomBar = {
                if (!wide) {
                    TotalBar(
                        total = state.total,
                        printEnabled = !state.isPrinting,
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
                        onPrint = actions.onPrint,
                        onPrinterPillClick = actions.onOpenPrinterSettings,
                    )
                } else {
                    CatalogPane(
                        state = state,
                        actions = actions,
                        columns = 2,
                        includeReceipt = true,
                        onPrinterPillClick = actions.onOpenPrinterSettings,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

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
        state.pendingDeleteItem?.let { item ->
            CatalogDeleteConfirmDialog(
                item = item,
                isDeleting = state.isDeletingCatalogItem,
                onConfirm = actions.onConfirmDeleteCatalogItem,
                onDismiss = actions.onCancelDeleteCatalogItem,
            )
        }
    }
}

@Composable
private fun WideCashierLayout(
    state: CashierUiState,
    actions: CashierActions,
    onPrint: () -> Unit,
    onPrinterPillClick: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        CatalogPane(
            state = state,
            actions = actions,
            columns = 3,
            includeReceipt = false,
            onPrinterPillClick = onPrinterPillClick,
            modifier = Modifier.weight(6f).fillMaxHeight(),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(OutlineSoft),
        )
        Column(modifier = Modifier.weight(5f).fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                ReceiptSheetCard(
                    lines = state.lines,
                    onIncrement = actions.onIncrement,
                    onDecrement = actions.onDecrement,
                )
            }
            TotalBar(
                total = state.total,
                printEnabled = !state.isPrinting,
                onPrint = onPrint,
            )
        }
    }
}

@Composable
private fun CatalogPane(
    state: CashierUiState,
    actions: CashierActions,
    columns: Int,
    includeReceipt: Boolean,
    onPrinterPillClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            PrinterStatusPill(
                status = state.printerStatus,
                printerName = state.printerName,
                onClick = onPrinterPillClick,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            VehicleInfoCard(state = state, actions = actions)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            CatalogSectionHeader(
                isManaging = state.isManagingCatalog,
                showManageButton = state.catalog.isNotEmpty() || state.isManagingCatalog,
                onToggleManage = actions.onToggleManageCatalog,
            )
        }
        if (state.catalog.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.catalog_empty_hint),
                    style = OtoType.Body,
                    color = InkMuted,
                )
            }
        }
        items(state.catalog, key = { it.id }) { item ->
            ServiceTile(
                item = item,
                quantity = state.quantityOf(item.id),
                isManaging = state.isManagingCatalog,
                onClick = {
                    if (state.isManagingCatalog) {
                        actions.onOpenEditCatalogItem(item)
                    } else {
                        actions.onAddItem(item)
                    }
                },
                onDelete = { actions.onRequestDeleteCatalogItem(item) },
            )
        }
        if (!state.isManagingCatalog || state.catalog.isEmpty()) {
            item(key = "add-service-tile") {
                AddServiceTile(onClick = actions.onOpenAddCatalogItem)
            }
        }
        if (includeReceipt) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ReceiptSheetCard(
                    lines = state.lines,
                    onIncrement = actions.onIncrement,
                    onDecrement = actions.onDecrement,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun CatalogSectionHeader(
    isManaging: Boolean,
    showManageButton: Boolean,
    onToggleManage: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.section_service),
            style = OtoType.Label,
            color = InkMuted,
            modifier = Modifier.weight(1f),
        )
        if (showManageButton) {
            val shape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(shape)
                    .background(if (isManaging) Ink else Surface, shape)
                    .then(
                        if (isManaging) Modifier else Modifier.border(1.5.dp, Outline, shape),
                    )
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleManage()
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        if (isManaging) R.string.catalog_manage_done else R.string.catalog_manage,
                    ),
                    style = OtoType.Label,
                    color = if (isManaging) Surface else Ink,
                )
            }
        }
    }
}

@Composable
private fun VehicleInfoCard(
    state: CashierUiState,
    actions: CashierActions,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface, shape)
            .border(1.6.dp, OutlineSoft, shape)
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.section_vehicle),
            style = OtoType.Label,
            color = InkMuted,
        )
        Spacer(Modifier.height(12.dp))
        OtoTextField(
            value = state.plateNumber.replace(" ", ""),
            onValueChange = actions.onPlateNumberChange,
            label = stringResource(R.string.field_plate),
            placeholder = stringResource(R.string.field_plate_hint),
            inputTransformation = PlateNumberInputTransformation,
            outputTransformation = PlateNumberOutputTransformation,
        )
        Spacer(Modifier.height(12.dp))
        OtoTextField(
            value = state.bikeModel,
            onValueChange = actions.onBikeModelChange,
            label = stringResource(R.string.field_bike),
            placeholder = stringResource(R.string.field_bike_hint),
        )
        Spacer(Modifier.height(12.dp))
        OtoTextField(
            value = state.customerName,
            onValueChange = actions.onCustomerNameChange,
            label = stringResource(R.string.field_customer),
            placeholder = stringResource(R.string.field_customer_hint),
        )
    }
}

@Composable
private fun CashierTopBar(
    shopName: String,
    onHistory: () -> Unit,
    onPrinterSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Charcoal badge, not amber: the printer pill already owns the one
            // amber signal allowed per screen (The One Signal Rule).
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Ink),
                contentAlignment = Alignment.Center,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.CategoryService,
                    modifier = Modifier.size(22.dp),
                    tint = Surface,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = shopName,
                style = OtoType.Title,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TopBarIconButton(
                glyph = OtoGlyph.History,
                contentDescription = stringResource(R.string.action_history),
                onClick = onHistory,
            )
            Spacer(Modifier.width(8.dp))
            TopBarIconButton(
                glyph = OtoGlyph.Settings,
                contentDescription = stringResource(R.string.action_printer_settings),
                onClick = onPrinterSettings,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(OutlineSoft),
        )
    }
}

@Composable
private fun TopBarIconButton(
    glyph: OtoGlyph,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant)
            .semantics { this.contentDescription = contentDescription }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        OtoIcon(
            glyph = glyph,
            modifier = Modifier.size(22.dp),
            tint = Ink,
        )
    }
}

@Composable
private fun TotalBar(
    total: Long,
    printEnabled: Boolean,
    onPrint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Outline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.total_label),
                    style = OtoType.Label,
                    color = InkMuted,
                )
                Text(
                    text = Rupiah.format(total),
                    // Shrinks instead of clipping when the amount outgrows the
                    // bar on a narrow phone (DESIGN.md display role).
                    style = OtoType.Display.copy(
                        fontSize = TextUnit.Unspecified,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    color = Ink,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 20.sp,
                        maxFontSize = 32.sp,
                        stepSize = 1.sp,
                    ),
                )
            }
            Spacer(Modifier.width(16.dp))
            OtoButton(
                label = stringResource(R.string.action_print),
                onClick = onPrint,
                style = OtoButtonStyle.Print,
                enabled = printEnabled,
                modifier = Modifier.width(160.dp),
            )
        }
    }
}

@Preview(name = "Kasir kosong", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun CashierEmptyPreview() {
    OtoNotaTheme {
        CashierScreen(state = CashierUiState(), actions = CashierActions())
    }
}

@Preview(name = "Kasir terisi", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun CashierFilledPreview() {
    val catalog = CashierUiState().catalog
    OtoNotaTheme {
        CashierScreen(
            state = CashierUiState(
                lines = listOf(
                    CartLine(catalog[0], 2),
                    CartLine(catalog[5], 1),
                ),
                plateNumber = "B 1234 XYZ",
                bikeModel = "Honda Vario",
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
    val catalog = CashierUiState().catalog
    OtoNotaTheme {
        CashierScreen(
            state = CashierUiState(
                lines = listOf(
                    CartLine(catalog[1], 1),
                    CartLine(catalog[3], 1),
                ),
            ),
            actions = CashierActions(),
        )
    }
}
