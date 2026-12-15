package id.otonota.nativeapp.ui.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.OtoNotaApplication
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.permission.BluetoothPermissionPolicy
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.SecondaryTopBar
import id.otonota.nativeapp.ui.components.SectionLabel
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import kotlinx.coroutines.launch

@Composable
fun PrinterSettingsRoute(
    onBack: () -> Unit,
    viewModel: PrinterSettingsViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as OtoNotaApplication).let { app ->
            PrinterSettingsViewModel.factory(
                printerStore = app.printerStore,
                pairedPrinterSource = app.pairedPrinterSource,
                shopProfileStore = app.shopProfileStore,
            )
        },
    ),
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val activity = context.findActivity()
    val permissionState = rememberBluetoothPermissionState()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var hasRequestedPermission by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel, resources) {
        viewModel.events.collect { event ->
            when (event) {
                is PrinterSettingsEvent.Message -> launch {
                    snackbarHostState.showSnackbar(resources.getString(event.messageRes))
                }
            }
        }
    }

    LaunchedEffect(permissionState.status) {
        viewModel.onPermissionStatusChanged(permissionState.status)
    }

    // ADR-0002: ask once when the cashier opens printer settings if not granted yet.
    LaunchedEffect(Unit) {
        if (permissionState.status == BluetoothPermissionStatus.DENIED && !hasRequestedPermission) {
            hasRequestedPermission = true
            permissionState.request()
        }
    }

    val permanentlyDenied = hasRequestedPermission &&
        permissionState.status == BluetoothPermissionStatus.DENIED &&
        activity != null &&
        BluetoothPermissionPolicy.requiredPermissions(Build.VERSION.SDK_INT)
            .none { activity.shouldShowRequestPermissionRationale(it) }

    val openAppSettings = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        )
        context.startActivity(intent)
    }

    PrinterSettingsScreen(
        state = state,
        permanentlyDenied = permanentlyDenied,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onShopNameChange = viewModel::updateShopName,
        onSaveShopName = viewModel::saveShopName,
        onSelectPrinter = viewModel::selectPrinter,
        onRefresh = {
            when {
                permissionState.status != BluetoothPermissionStatus.DENIED ->
                    viewModel.refreshPairedDevices()
                permanentlyDenied -> openAppSettings()
                else -> {
                    hasRequestedPermission = true
                    permissionState.request()
                }
            }
        },
        onRequestPermission = {
            if (permanentlyDenied) {
                openAppSettings()
            } else {
                hasRequestedPermission = true
                permissionState.request()
            }
        },
    )
}

@Composable
fun PrinterSettingsScreen(
    state: PrinterSettingsUiState,
    permanentlyDenied: Boolean,
    onBack: () -> Unit,
    onShopNameChange: (String) -> Unit,
    onSaveShopName: () -> Unit,
    onSelectPrinter: (SavedPrinter) -> Unit,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        containerColor = Ground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SecondaryTopBar(
                title = stringResource(R.string.printer_settings_title),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SectionLabel(text = stringResource(R.string.shop_profile_section))
            }
            item {
                ShopProfileCard(
                    shopName = state.shopNameInput,
                    canSave = state.canSaveShopName,
                    onShopNameChange = onShopNameChange,
                    onSave = onSaveShopName,
                )
            }
            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel(text = stringResource(R.string.printer_saved_section))
            }
            item {
                SavedPrinterCard(savedPrinter = state.savedPrinter)
            }
            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel(
                    text = stringResource(R.string.printer_paired_section),
                    trailing = {
                        OtoTextButton(
                            label = stringResource(R.string.printer_refresh),
                            onClick = onRefresh,
                        )
                    },
                )
            }
            when (state.devicesStatus) {
                PairedDevicesStatus.LOADING -> Unit

                PairedDevicesStatus.PERMISSION_REQUIRED -> item {
                    PermissionRequiredCard(
                        permanentlyDenied = permanentlyDenied,
                        onRequestPermission = onRequestPermission,
                    )
                }

                PairedDevicesStatus.BLUETOOTH_UNAVAILABLE -> item {
                    InfoCard(
                        title = stringResource(R.string.printer_bluetooth_unavailable),
                        body = null,
                    )
                }

                PairedDevicesStatus.BLUETOOTH_DISABLED -> item {
                    InfoCard(
                        title = stringResource(R.string.printer_bluetooth_disabled_title),
                        body = stringResource(R.string.printer_bluetooth_disabled_body),
                    )
                }

                PairedDevicesStatus.READY -> {
                    if (state.pairedDevices.isEmpty()) {
                        item {
                            InfoCard(
                                title = stringResource(R.string.printer_paired_empty_title),
                                body = stringResource(R.string.printer_paired_empty_body),
                            )
                        }
                    } else {
                        items(state.pairedDevices, key = { it.address }) { device ->
                            PairedDeviceRow(
                                device = device,
                                selected = state.savedPrinter?.address == device.address,
                                onClick = { onSelectPrinter(device) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopProfileCard(
    shopName: String,
    canSave: Boolean,
    onShopNameChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OtoTextField(
                value = shopName,
                onValueChange = onShopNameChange,
                label = stringResource(R.string.shop_name_label),
                placeholder = stringResource(R.string.shop_name_hint),
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            )
            OtoButton(
                label = stringResource(R.string.shop_name_save),
                onClick = onSave,
                style = OtoButtonStyle.Primary,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SavedPrinterCard(savedPrinter: SavedPrinter?) {
    CouponCard {
        if (savedPrinter == null) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.Print,
                    modifier = Modifier.size(19.dp),
                    tint = InkMuted,
                    strokeWidth = 1.8.dp,
                )
                Spacer(Modifier.width(11.dp))
                Text(
                    text = stringResource(R.string.printer_saved_none),
                    style = OtoType.Body,
                    color = InkMuted,
                )
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.Print,
                    modifier = Modifier.size(20.dp),
                    tint = BrandDeep,
                    strokeWidth = 1.9.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = savedPrinter.name,
                        style = OtoType.BodyStrong,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = savedPrinter.address,
                        style = OtoType.MetaMono,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.printer_saved_status_note),
                        style = OtoType.Meta,
                        color = InkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRequiredCard(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.printer_permission_title),
                style = OtoType.ScreenTitle,
                color = Ink,
            )
            Text(
                text = stringResource(
                    if (permanentlyDenied) {
                        R.string.bluetooth_permission_denied
                    } else {
                        R.string.printer_permission_body
                    },
                ),
                style = OtoType.Body,
                color = InkMuted,
            )
            OtoButton(
                label = stringResource(
                    if (permanentlyDenied) {
                        R.string.printer_open_app_settings
                    } else {
                        R.string.printer_grant_permission
                    },
                ),
                onClick = onRequestPermission,
                style = OtoButtonStyle.Primary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    body: String?,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = OtoType.BodyStrong,
                color = Ink,
            )
            if (body != null) {
                Text(
                    text = body,
                    style = OtoType.Body,
                    color = InkMuted,
                )
            }
        }
    }
}

/**
 * One paired device. Selection is shown with the brand wash and stamp badge
 * rather than a bright fill, so a chosen printer reads as "this line is
 * marked" — the same idea as a ticked line on a paper list.
 */
@Composable
private fun PairedDeviceRow(
    device: SavedPrinter,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(if (selected) BrandWash else Paper, shape)
            .border(1.dp, if (selected) BrandDeep else Hairline, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = if (selected) OtoGlyph.Check else OtoGlyph.Print,
            modifier = Modifier.size(20.dp),
            tint = if (selected) BrandDeep else InkMuted,
            strokeWidth = 2.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = device.name,
                style = if (selected) OtoType.BodyStrong else OtoType.Body,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = device.address,
                style = OtoType.MetaMono,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.printer_selected_badge).uppercase(),
                style = OtoType.Stamp,
                color = BrandDeep,
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .border(1.5.dp, BrandDeep, RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview(name = "Pengaturan printer", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun PrinterSettingsPreview() {
    OtoNotaTheme {
        PrinterSettingsScreen(
            state = PrinterSettingsUiState(
                shopNameInput = "Bengkel Maju Jaya",
                savedShopName = "Bengkel Maju Jaya",
                savedPrinter = SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55"),
                devicesStatus = PairedDevicesStatus.READY,
                pairedDevices = listOf(
                    SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55"),
                    SavedPrinter("RPP02N", "66:77:88:99:AA:BB"),
                ),
            ),
            permanentlyDenied = false,
            onBack = {},
            onShopNameChange = {},
            onSaveShopName = {},
            onSelectPrinter = {},
            onRefresh = {},
            onRequestPermission = {},
        )
    }
}
