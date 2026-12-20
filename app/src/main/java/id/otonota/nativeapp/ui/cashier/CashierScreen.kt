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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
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
import id.otonota.nativeapp.domain.PaymentMethod
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.domain.SampleCatalog
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.printer.EscPosReceiptBuilder
import id.otonota.nativeapp.store.DefaultCatalog
import id.otonota.nativeapp.ui.components.CatalogListRow
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.CouponEmptyHint
import id.otonota.nativeapp.ui.components.HairlineRule
import id.otonota.nativeapp.ui.components.OtoActionStripButton
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.PrinterStatusBar
import id.otonota.nativeapp.ui.components.ReceiptSheetCard
import id.otonota.nativeapp.ui.components.StepperRail
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandDeep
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
    val onCustomerPhoneChange: (String) -> Unit = {},
    val onClearVehicle: () -> Unit = {},
    val onSelectCatalogTab: (CashierCatalogTab) -> Unit = {},
    val onSelectPaymentMethod: (PaymentMethod) -> Unit = {},
    val onCashReceivedChange: (String) -> Unit = {},
    val onOpenHistory: () -> Unit = {},
    val onOpenPrinterSettings: () -> Unit = {},
    val onOpenAllServices: () -> Unit = {},
    val onOpenManagePicks: () -> Unit = {},
    val onGoToPayment: () -> Unit = {},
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
    onGoToPayment: () -> Unit = {},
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
    onCustomerPhoneChange = ::updateCustomerPhone,
    onClearVehicle = ::clearVehicle,
    onSelectCatalogTab = ::selectCatalogTab,
    onSelectPaymentMethod = ::selectPaymentMethod,
    onCashReceivedChange = ::updateCashReceived,
    onOpenHistory = onOpenHistory,
    onOpenPrinterSettings = onOpenPrinterSettings,
    onOpenAllServices = onOpenAllServices,
    onOpenManagePicks = onOpenManagePicks,
    onGoToPayment = onGoToPayment,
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
    onOpenPayment: () -> Unit = {},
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
            onGoToPayment = {
                if (viewModel.validatePrint(requireCashCover = false)) {
                    viewModel.preparePayment()
                    onOpenPayment()
                }
            },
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
        val wide = maxWidth >= 700.dp
        val preview = receiptPreview(state)

        Scaffold(
            containerColor = Ground,
            topBar = {
                CashierHeader(
                    shopName = state.shopName,
                    printerStatus = state.printerStatus,
                    printerName = state.printerName,
                    hasVehicleInput = state.hasVehicleInput,
                    hasItems = !state.isEmpty,
                    onOpenHistory = actions.onOpenHistory,
                    onOpenPrinterSettings = actions.onOpenPrinterSettings,
                )
            },
            bottomBar = {
                if (!wide) {
                    TotalBar(
                        itemCount = state.itemCount,
                        total = state.total,
                        actionLabel = stringResource(R.string.action_go_to_pay),
                        glyph = OtoGlyph.ArrowForward,
                        enabled = !state.isPrinting,
                        onAction = actions.onGoToPayment,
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

@Composable
private fun receiptPreview(state: CashierUiState): String? {
    val defaultShopName = stringResource(R.string.app_name)
    return remember(
        state.lines,
        state.plateNumber,
        state.bikeModel,
        state.customerName,
        state.customerPhone,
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
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                ReceiptSheetCard(previewText = preview, itemCount = state.itemCount)
            }
            TotalBar(
                itemCount = state.itemCount,
                total = state.total,
                actionLabel = stringResource(R.string.action_go_to_pay),
                glyph = OtoGlyph.ArrowForward,
                enabled = !state.isPrinting,
                onAction = actions.onGoToPayment,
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
    var receiptExpanded by rememberSaveable { mutableStateOf(true) }
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        VehicleCoupon(state = state, actions = actions)
        ServicePicksSection(state = state, actions = actions)
        if (showReceipt) {
            CollapsibleReceiptPreview(
                previewText = preview,
                itemCount = state.itemCount,
                expanded = receiptExpanded,
                onToggle = { receiptExpanded = !receiptExpanded },
            )
        }
    }
}

@Composable
private fun CashierHeader(
    shopName: String,
    printerStatus: PrinterStatus,
    printerName: String?,
    hasVehicleInput: Boolean,
    hasItems: Boolean,
    onOpenHistory: () -> Unit,
    onOpenPrinterSettings: () -> Unit,
) {
    val progress = when {
        hasItems -> 0.5f
        hasVehicleInput -> 0.25f
        else -> 0f
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .otoShadow(elevation = 3.dp)
            .background(Paper)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShopMark()
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shopName.ifBlank { stringResource(R.string.app_name) },
                    style = OtoType.ShopName,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.cashier_subtitle),
                    style = OtoType.Meta.copy(fontSize = 13.sp),
                    color = InkMuted,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(6.dp))
            HeaderHistoryPill(onClick = onOpenHistory)
            Spacer(Modifier.width(6.dp))
            HeaderSettingsIcon(onClick = onOpenPrinterSettings)
        }

        PrinterStatusBar(
            status = printerStatus,
            printerName = printerName,
            onClick = onOpenPrinterSettings,
        )

        StepperRail(
            step1Done = hasVehicleInput || hasItems,
            step2Done = hasItems,
            step3Done = false,
            progressFraction = progress,
        )
    }
}

@Composable
private fun ShopMark() {
    val appName = stringResource(R.string.app_name)
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(shape)
            .background(Ink, shape)
            .semantics { contentDescription = appName },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.app_monogram),
            style = OtoType.Stamp.copy(fontSize = 14.sp),
            color = Brand,
        )
    }
}

@Composable
private fun HeaderHistoryPill(onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(SupportWash, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = OtoGlyph.History,
            modifier = Modifier.size(19.dp),
            tint = Ink,
            strokeWidth = 2.dp,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.action_history),
            style = OtoType.Label,
            color = Ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun HeaderSettingsIcon(onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val desc = stringResource(R.string.action_printer_settings)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(SupportWash, CircleShape)
            .semantics { contentDescription = desc }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        OtoIcon(
            glyph = OtoGlyph.Settings,
            modifier = Modifier.size(20.dp),
            tint = Ink,
            strokeWidth = 2.dp,
        )
    }
}

@Composable
private fun VehicleCoupon(
    state: CashierUiState,
    actions: CashierActions,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_vehicle_title),
                        style = OtoType.SectionTitle,
                        color = Ink,
                    )
                    Text(
                        text = stringResource(R.string.section_vehicle_subtitle),
                        style = OtoType.Meta,
                        color = InkMuted,
                    )
                }
                OtoTextButton(
                    label = stringResource(R.string.action_clear_vehicle),
                    onClick = actions.onClearVehicle,
                    color = InkMuted,
                )
            }

            OtoTextField(
                value = state.plateNumber.replace(" ", ""),
                onValueChange = actions.onPlateNumberChange,
                label = stringResource(R.string.field_plate),
                placeholder = stringResource(R.string.field_plate_hint),
                mono = true,
                leadingBadge = stringResource(R.string.plate_badge),
                highContrastBorder = true,
                inputTransformation = PlateNumberInputTransformation,
                outputTransformation = PlateNumberOutputTransformation,
            )

            OtoTextField(
                value = state.customerName,
                onValueChange = actions.onCustomerNameChange,
                label = stringResource(R.string.field_customer),
                placeholder = stringResource(R.string.field_customer_hint),
                capitalization = KeyboardCapitalization.Words,
                leadingGlyph = OtoGlyph.User,
            )

            OtoTextField(
                value = state.bikeModel,
                onValueChange = actions.onBikeModelChange,
                label = stringResource(R.string.field_bike),
                placeholder = stringResource(R.string.field_bike_hint),
                capitalization = KeyboardCapitalization.Words,
                leadingGlyph = OtoGlyph.Bike,
            )

            OtoTextField(
                value = state.customerPhone,
                onValueChange = actions.onCustomerPhoneChange,
                label = stringResource(R.string.field_phone),
                placeholder = stringResource(R.string.field_phone_hint),
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done,
                leadingGlyph = OtoGlyph.Phone,
            )
        }
    }
}

@Composable
private fun ServicePicksSection(
    state: CashierUiState,
    actions: CashierActions,
) {
    val visibleItems = state.visibleCashierCatalog
    val hasSearch = state.catalogSearchQuery.isNotBlank()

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
                        text = stringResource(R.string.section_services_title),
                        style = OtoType.SectionTitle,
                        color = Ink,
                    )
                    Text(
                        text = stringResource(R.string.section_services_subtitle),
                        style = OtoType.Meta,
                        color = InkMuted,
                    )
                }
                OtoTextButton(
                    label = stringResource(R.string.cashier_picks_manage_title),
                    onClick = actions.onOpenManagePicks,
                    color = BrandDeep,
                )
            }

            OtoTextField(
                value = state.catalogSearchQuery,
                onValueChange = actions.onCatalogSearchChange,
                label = stringResource(R.string.all_services_search_label),
                placeholder = stringResource(R.string.all_services_search_hint),
                imeAction = ImeAction.Search,
                leadingGlyph = OtoGlyph.Search,
                trailing = if (hasSearch) {
                    {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SupportWash, CircleShape)
                                .clickable { actions.onCatalogSearchChange("") },
                            contentAlignment = Alignment.Center,
                        ) {
                            OtoIcon(
                                glyph = OtoGlyph.Close,
                                modifier = Modifier.size(16.dp),
                                tint = Ink,
                                strokeWidth = 2.2.dp,
                            )
                        }
                    }
                } else {
                    null
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterTabPill(
                    label = stringResource(R.string.tab_cashier_picks, state.cashierPicks.size),
                    selected = state.catalogTab == CashierCatalogTab.PICKS && !hasSearch,
                    onClick = { actions.onSelectCatalogTab(CashierCatalogTab.PICKS) },
                )
                FilterTabPill(
                    label = stringResource(R.string.tab_all_services, state.catalog.size),
                    selected = state.catalogTab == CashierCatalogTab.ALL && !hasSearch,
                    onClick = { actions.onSelectCatalogTab(CashierCatalogTab.ALL) },
                )
            }

            if (visibleItems.isEmpty()) {
                CouponEmptyHint(
                    title = stringResource(
                        if (state.catalog.isEmpty()) {
                            R.string.cashier_picks_empty_title
                        } else {
                            R.string.all_services_empty_search_title
                        },
                    ),
                    body = stringResource(
                        if (state.catalog.isEmpty()) {
                            R.string.cashier_picks_empty_hint
                        } else {
                            R.string.all_services_empty_search_hint
                        },
                    ),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    visibleItems.forEach { item ->
                        val line = state.lineOf(item.id)
                        val showPickBadge = (state.catalogTab == CashierCatalogTab.ALL || hasSearch) &&
                            state.cashierPickIds.contains(item.id)
                        CatalogListRow(
                            item = item,
                            quantity = line?.quantity ?: 0,
                            unitPrice = line?.unitPrice ?: item.price,
                            badgeText = if (showPickBadge) stringResource(R.string.cashier_pick_badge) else null,
                            onAdd = { actions.onAddItem(item) },
                            onIncrement = { actions.onIncrement(item.id) },
                            onDecrement = { actions.onDecrement(item.id) },
                            onEditPrice = { actions.onOpenLinePriceEditor(item.id) },
                        )
                    }
                }
            }

            OtoActionStripButton(
                label = if (hasSearch) {
                    stringResource(R.string.add_service_button_query, state.catalogSearchQuery.trim())
                } else {
                    stringResource(R.string.add_service_button_default)
                },
                glyph = OtoGlyph.Plus,
                onClick = { actions.onOpenAddCatalogItem(state.catalogSearchQuery) },
            )
        }
    }
}

@Composable
private fun FilterTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) Ink else Ground, shape)
            .border(1.5.dp, if (selected) Ink else Hairline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OtoType.Label,
            color = if (selected) Paper else InkMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun CollapsibleReceiptPreview(
    previewText: String?,
    itemCount: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CouponCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.receipt_preview_title),
                        style = OtoType.SectionTitle,
                        color = Ink,
                    )
                    Text(
                        text = if (itemCount > 0) {
                            stringResource(R.string.receipt_preview_ready, itemCount)
                        } else {
                            stringResource(R.string.receipt_empty_title)
                        },
                        style = OtoType.Meta,
                        color = InkMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Ground, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    OtoIcon(
                        glyph = OtoGlyph.ChevronDown,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(if (expanded) 0f else -90f),
                        tint = Ink,
                        strokeWidth = 2.2.dp,
                    )
                }
            }
        }
        if (expanded) {
            ReceiptSheetCard(previewText = previewText, itemCount = itemCount)
        }
    }
}

@Composable
private fun TotalBar(
    itemCount: Int,
    total: Long,
    actionLabel: String,
    glyph: OtoGlyph,
    enabled: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(elevation = 8.dp)
            .background(Paper),
    ) {
        HairlineRule(color = Hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (itemCount > 0) {
                        stringResource(R.string.dock_total_with_items, itemCount)
                    } else {
                        stringResource(R.string.dock_no_items)
                    },
                    style = OtoType.Meta.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    color = InkMuted,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = Rupiah.format(total),
                    style = OtoType.Amount.copy(
                        fontSize = TextUnit.Unspecified,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    color = Ink,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 18.sp,
                        maxFontSize = 26.sp,
                        stepSize = 1.sp,
                    ),
                )
            }
            Spacer(Modifier.width(12.dp))
            OtoButton(
                label = actionLabel,
                onClick = onAction,
                style = OtoButtonStyle.Stamp,
                glyph = glyph,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 18.dp),
                modifier = Modifier.widthIn(min = 148.dp),
            )
        }
    }
}

@Preview(name = "Kasir", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun CashierFilledPreview() {
    val catalog = SampleCatalog.items
    OtoNotaTheme {
        CashierScreen(
            state = CashierUiState(
                shopName = "Pancalan Motor",
                catalog = catalog,
                cashierPickIds = DefaultCatalog.defaultCashierPickIds,
                lines = listOf(
                    CartLine(catalog[0], 1),
                    CartLine(catalog[2], 1),
                ),
                plateNumber = "AB 1234 XY",
                bikeModel = "Yamaha NMAX",
                customerName = "Budi Santoso",
                printerName = "Xantri BT-58D",
            ),
            actions = CashierActions(),
        )
    }
}
