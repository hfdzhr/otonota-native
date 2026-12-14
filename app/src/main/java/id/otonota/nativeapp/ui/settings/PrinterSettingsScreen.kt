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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.permission.BluetoothPermissionPolicy
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.printer.AndroidPairedPrinterSource
import id.otonota.nativeapp.store.DataStorePrinterStore
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.theme.AmberDark
import id.otonota.nativeapp.ui.theme.AmberLight
import id.otonota.nativeapp.ui.theme.Canvas
import id.otonota.nativeapp.ui.theme.GreenDark
import id.otonota.nativeapp.ui.theme.GreenLight
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.Outline
import id.otonota.nativeapp.ui.theme.OutlineSoft
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface
import id.otonota.nativeapp.ui.theme.SurfaceVariant

@Composable
fun PrinterSettingsRoute(
    onBack: () -> Unit,
    viewModel: PrinterSettingsViewModel = viewModel(
        factory = PrinterSettingsViewModel.factory(
            DataStorePrinterStore(LocalContext.current.applicationContext),
            AndroidPairedPrinterSource(LocalContext.current.applicationContext),
        ),
    ),
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val permissionState = rememberBluetoothPermissionState()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var hasRequestedPermission by rememberSaveable { mutableStateOf(false) }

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
        onBack = onBack,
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
    onSelectPrinter: (SavedPrinter) -> Unit,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    Scaffold(
        containerColor = Canvas,
        topBar = { PrinterSettingsTopBar(onBack = onBack) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.printer_saved_section),
                    style = OtoType.Label,
                    color = InkMuted,
                )
            }
            item {
                SavedPrinterCard(savedPrinter = state.savedPrinter)
            }
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.printer_paired_section),
                        style = OtoType.Label,
                        color = InkMuted,
                        modifier = Modifier.weight(1f),
                    )
                    RefreshButton(onClick = onRefresh)
                }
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
private fun PrinterSettingsTopBar(onBack: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val backDescription = stringResource(R.string.action_back)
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
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceVariant)
                    .semantics { contentDescription = backDescription }
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBack()
                    },
                contentAlignment = Alignment.Center,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.ArrowBack,
                    modifier = Modifier.size(22.dp),
                    tint = Ink,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.printer_settings_title),
                style = OtoType.Title,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
private fun SavedPrinterCard(savedPrinter: SavedPrinter?) {
    val shape = RoundedCornerShape(16.dp)
    if (savedPrinter == null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(AmberLight, shape)
                .border(2.dp, AmberDark.copy(alpha = 0.4f), shape)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OtoIcon(
                glyph = OtoGlyph.Print,
                modifier = Modifier.size(24.dp),
                tint = AmberDark,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.printer_saved_none),
                style = OtoType.Body,
                color = AmberDark,
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(GreenLight, shape)
                .border(2.dp, GreenDark.copy(alpha = 0.4f), shape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OtoIcon(
                    glyph = OtoGlyph.Print,
                    modifier = Modifier.size(24.dp),
                    tint = GreenDark,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = savedPrinter.name,
                        style = OtoType.Body,
                        color = GreenDark,
                    )
                    Text(
                        text = savedPrinter.address,
                        style = OtoType.Caption,
                        color = GreenDark,
                    )
                }
            }
            Text(
                text = stringResource(R.string.printer_saved_status_note),
                style = OtoType.Caption,
                color = GreenDark,
            )
        }
    }
}

@Composable
private fun RefreshButton(onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(Surface, shape)
            .border(1.5.dp, Outline, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.printer_refresh),
            style = OtoType.Label,
            color = Ink,
        )
    }
}

@Composable
private fun PermissionRequiredCard(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface, shape)
            .border(1.6.dp, OutlineSoft, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.printer_permission_title),
            style = OtoType.Title,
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

@Composable
private fun InfoCard(
    title: String,
    body: String?,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface, shape)
            .border(1.6.dp, OutlineSoft, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = OtoType.Title,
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

@Composable
private fun PairedDeviceRow(
    device: SavedPrinter,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (selected) Ink else OutlineSoft
    val borderWidth = if (selected) 2.dp else 1.5.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(Surface, shape)
            .border(borderWidth, borderColor, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) Ink else SurfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            OtoIcon(
                glyph = if (selected) OtoGlyph.Check else OtoGlyph.Print,
                modifier = Modifier.size(20.dp),
                tint = if (selected) Surface else Ink,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = OtoType.Body,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = device.address,
                style = OtoType.Caption,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.printer_selected_badge),
                style = OtoType.Label,
                color = Surface,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Ink)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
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
                savedPrinter = SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55"),
                devicesStatus = PairedDevicesStatus.READY,
                pairedDevices = listOf(
                    SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55"),
                    SavedPrinter("RPP02N", "66:77:88:99:AA:BB"),
                ),
            ),
            permanentlyDenied = false,
            onBack = {},
            onSelectPrinter = {},
            onRefresh = {},
            onRequestPermission = {},
        )
    }
}
