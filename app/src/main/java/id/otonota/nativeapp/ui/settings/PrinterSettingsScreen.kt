package id.otonota.nativeapp.ui.settings

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.BuildConfig
import id.otonota.nativeapp.OtoNotaApplication
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.DisplayScale
import id.otonota.nativeapp.domain.IndonesianVoiceStatus
import id.otonota.nativeapp.domain.QrisNotificationDiagnostic
import id.otonota.nativeapp.domain.QrisNotificationDiagnosticResult
import id.otonota.nativeapp.domain.QrisNotificationIgnoreReason
import id.otonota.nativeapp.domain.SavedPrinter
import id.otonota.nativeapp.permission.BluetoothPermissionPolicy
import id.otonota.nativeapp.permission.BluetoothPermissionStatus
import id.otonota.nativeapp.permission.rememberBluetoothPermissionState
import id.otonota.nativeapp.qrisvoice.BaleMerchantNotificationListenerService
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.HairlineRule
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.SecondaryTopBar
import id.otonota.nativeapp.ui.components.StateStamp
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.StampRedWash
import id.otonota.nativeapp.ui.theme.SuccessGreen
import id.otonota.nativeapp.ui.theme.SuccessWash
import id.otonota.nativeapp.ui.theme.Support
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow
import id.otonota.nativeapp.util.Rupiah
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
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
                qrisVoiceStore = app.qrisVoiceStore,
                qrisVoiceStatusSource = app.qrisVoiceStatusSource,
                qrisVoiceAnnouncer = app.qrisVoiceAnnouncer,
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

    LifecycleResumeEffect(viewModel) {
        viewModel.refreshQrisVoiceEnvironment()
        onPauseOrDispose { }
    }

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

    val openNotificationAccessSettings = {
        val listenerComponent = ComponentName(
            context,
            BaleMerchantNotificationListenerService::class.java,
        ).flattenToString()
        context.startFirstAvailableActivity(
            listOf(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).apply {
                    putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, listenerComponent)
                },
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
                Intent(Settings.ACTION_SETTINGS),
            ),
        )
    }

    val openTtsSettings = {
        context.startFirstAvailableActivity(
            buildList {
                if (state.qrisVoiceStatus == IndonesianVoiceStatus.MISSING_DATA) {
                    add(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))
                }
                add(Intent("com.android.settings.TTS_SETTINGS"))
                add(Intent(Settings.ACTION_SETTINGS))
            },
        )
    }

    PrinterSettingsScreen(
        state = state,
        permanentlyDenied = permanentlyDenied,
        appVersionLabel = stringResource(
            R.string.settings_app_version,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE,
        ),
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onShopNameChange = viewModel::updateShopName,
        onShopAddressChange = viewModel::updateShopAddress,
        onSaveShopName = viewModel::saveShopName,
        onBankNameChange = viewModel::updateBankName,
        onBankAccountChange = viewModel::updateBankAccount,
        onBankHolderChange = viewModel::updateBankHolder,
        onSaveBankInfo = viewModel::saveBankInfo,
        onSelectDisplayScale = viewModel::setDisplayScale,
        onQrisVoiceToggle = viewModel::setQrisVoiceEnabled,
        onQrisVoiceAutoBoostToggle = viewModel::setQrisVoiceAutoBoost,
        onTestQrisVoice = viewModel::testQrisVoice,
        onClearQrisDiagnostics = viewModel::clearQrisDiagnostics,
        onOpenNotificationAccessSettings = openNotificationAccessSettings,
        onOpenTtsSettings = openTtsSettings,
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
    appVersionLabel: String = "",
    onBack: () -> Unit,
    onShopNameChange: (String) -> Unit,
    onShopAddressChange: (String) -> Unit = {},
    onSaveShopName: () -> Unit,
    onBankNameChange: (String) -> Unit = {},
    onBankAccountChange: (String) -> Unit = {},
    onBankHolderChange: (String) -> Unit = {},
    onSaveBankInfo: () -> Unit = {},
    onSelectDisplayScale: (DisplayScale) -> Unit = {},
    onQrisVoiceToggle: (Boolean) -> Unit = {},
    onQrisVoiceAutoBoostToggle: (Boolean) -> Unit = {},
    onTestQrisVoice: () -> Unit = {},
    onClearQrisDiagnostics: () -> Unit = {},
    onOpenNotificationAccessSettings: () -> Unit = {},
    onOpenTtsSettings: () -> Unit = {},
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
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                DisplayScaleSettingsCard(
                    selectedScale = state.displayScale,
                    onSelect = onSelectDisplayScale,
                )
            }
            item {
                ShopProfileCard(
                    shopName = state.shopNameInput,
                    shopAddress = state.shopAddressInput,
                    canSave = state.canSaveShopName,
                    onShopNameChange = onShopNameChange,
                    onShopAddressChange = onShopAddressChange,
                    onSave = onSaveShopName,
                )
            }
            item {
                BankTransferSettingsCard(
                    bankName = state.bankNameInput,
                    bankAccount = state.bankAccountInput,
                    bankHolder = state.bankHolderInput,
                    canSave = state.canSaveBankInfo,
                    onBankNameChange = onBankNameChange,
                    onBankAccountChange = onBankAccountChange,
                    onBankHolderChange = onBankHolderChange,
                    onSave = onSaveBankInfo,
                )
            }
            item {
                QrisVoiceSettingsCard(
                    enabled = state.qrisVoiceEnabled,
                    autoBoostVolume = state.qrisVoiceAutoBoost,
                    hasNotificationAccess = state.hasNotificationAccess,
                    voiceStatus = state.qrisVoiceStatus,
                    isMediaVolumeZero = state.isMediaVolumeZero,
                    diagnostics = state.qrisDiagnostics,
                    onToggle = onQrisVoiceToggle,
                    onAutoBoostToggle = onQrisVoiceAutoBoostToggle,
                    onTestVoice = onTestQrisVoice,
                    onClearDiagnostics = onClearQrisDiagnostics,
                    onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
                    onOpenTtsSettings = onOpenTtsSettings,
                )
            }
            item {
                CouponCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.printer_paired_section),
                                    style = OtoType.SectionTitle,
                                    color = Ink,
                                )
                                Text(
                                    text = if (state.savedPrinter != null) {
                                        stringResource(R.string.printer_status_selected, state.savedPrinter.name)
                                    } else {
                                        stringResource(R.string.printer_saved_none)
                                    },
                                    style = OtoType.Meta,
                                    color = InkMuted,
                                )
                            }
                            OtoTextButton(
                                label = stringResource(R.string.printer_refresh),
                                onClick = onRefresh,
                                color = BrandDeep,
                            )
                        }

                        when (state.devicesStatus) {
                            PairedDevicesStatus.LOADING -> Unit
                            PairedDevicesStatus.PERMISSION_REQUIRED -> PermissionRequiredContent(
                                permanentlyDenied = permanentlyDenied,
                                onRequestPermission = onRequestPermission,
                            )
                            PairedDevicesStatus.BLUETOOTH_UNAVAILABLE -> InfoBox(
                                title = stringResource(R.string.printer_bluetooth_unavailable),
                                body = null,
                            )
                            PairedDevicesStatus.BLUETOOTH_DISABLED -> InfoBox(
                                title = stringResource(R.string.printer_bluetooth_disabled_title),
                                body = stringResource(R.string.printer_bluetooth_disabled_body),
                            )
                            PairedDevicesStatus.READY -> {
                                if (state.pairedDevices.isEmpty()) {
                                    InfoBox(
                                        title = stringResource(R.string.printer_paired_empty_title),
                                        body = stringResource(R.string.printer_paired_empty_body),
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        state.pairedDevices.forEach { device ->
                                            PairedDeviceRadioPill(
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
            }
            item {
                if (appVersionLabel.isNotBlank()) {
                    Text(
                        text = appVersionLabel,
                        style = OtoType.MetaMono,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                } else {
                    Spacer(Modifier.size(4.dp))
                }
            }
        }
    }
}

@Composable
private fun QrisVoiceSettingsCard(
    enabled: Boolean,
    autoBoostVolume: Boolean,
    hasNotificationAccess: Boolean,
    voiceStatus: IndonesianVoiceStatus,
    isMediaVolumeZero: Boolean,
    diagnostics: List<QrisNotificationDiagnostic>,
    onToggle: (Boolean) -> Unit,
    onAutoBoostToggle: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onClearDiagnostics: () -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    onOpenTtsSettings: () -> Unit,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.qris_voice_section_title),
                    style = OtoType.SectionTitle,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.qris_voice_section_subtitle),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }

            QrisVoiceSwitchRow(
                label = stringResource(R.string.qris_voice_toggle_label),
                description = stringResource(R.string.qris_voice_toggle_desc),
                checked = enabled,
                onToggle = onToggle,
            )

            QrisVoiceSwitchRow(
                label = stringResource(R.string.qris_voice_auto_boost_label),
                description = stringResource(R.string.qris_voice_auto_boost_desc),
                checked = autoBoostVolume,
                onToggle = onAutoBoostToggle,
            )

            NotificationAccessStatusSection(
                hasNotificationAccess = hasNotificationAccess,
                onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
            )

            when (voiceStatus) {
                IndonesianVoiceStatus.CHECKING -> InfoBox(
                    title = stringResource(R.string.qris_voice_status_checking),
                    body = null,
                )

                IndonesianVoiceStatus.READY -> ReadyStatusBanner(
                    text = stringResource(R.string.qris_voice_status_ready),
                    trailing = {
                        StateStamp(
                            text = stringResource(R.string.qris_voice_locale_badge),
                            color = SuccessGreen,
                            background = Paper,
                        )
                    },
                )

                IndonesianVoiceStatus.MISSING_DATA -> QrisVoiceSetupWarning(
                    title = stringResource(R.string.qris_voice_status_missing_title),
                    body = stringResource(R.string.qris_voice_status_missing_body),
                    onOpenTtsSettings = onOpenTtsSettings,
                )

                IndonesianVoiceStatus.ENGINE_UNAVAILABLE -> QrisVoiceSetupWarning(
                    title = stringResource(R.string.qris_voice_status_unavailable_title),
                    body = stringResource(R.string.qris_voice_status_unavailable_body),
                    onOpenTtsSettings = onOpenTtsSettings,
                )
            }

            if (isMediaVolumeZero) {
                val warnShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(warnShape)
                        .background(StampRedWash, warnShape)
                        .border(1.dp, StampRed.copy(alpha = 0.25f), warnShape)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.qris_voice_volume_zero_title),
                        style = OtoType.BodyStrong,
                        color = StampRed,
                    )
                    Text(
                        text = stringResource(R.string.qris_voice_volume_zero_body),
                        style = OtoType.Meta,
                        color = Ink,
                    )
                }
            }

            OtoButton(
                label = stringResource(R.string.qris_voice_test_button),
                onClick = onTestVoice,
                style = OtoButtonStyle.Stamp,
                enabled = voiceStatus != IndonesianVoiceStatus.ENGINE_UNAVAILABLE,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.qris_voice_test_sample_hint),
                style = OtoType.Meta,
                color = InkMuted,
            )

            HairlineRule()

            QrisDiagnosticsSection(
                diagnostics = diagnostics,
                onClearDiagnostics = onClearDiagnostics,
            )
        }
    }
}

@Composable
private fun QrisDiagnosticsSection(
    diagnostics: List<QrisNotificationDiagnostic>,
    onClearDiagnostics: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.qris_voice_diagnostics_title),
                    style = OtoType.BodyStrong,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.qris_voice_diagnostics_subtitle),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }
            OtoTextButton(
                label = stringResource(R.string.qris_voice_diagnostics_clear),
                onClick = onClearDiagnostics,
                color = BrandDeep,
                enabled = diagnostics.isNotEmpty(),
            )
        }

        if (diagnostics.isEmpty()) {
            InfoBox(
                title = stringResource(R.string.qris_voice_diagnostics_empty),
                body = null,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                diagnostics.forEach { entry ->
                    QrisDiagnosticRow(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun QrisDiagnosticRow(entry: QrisNotificationDiagnostic) {
    val cardShape = RoundedCornerShape(16.dp)
    val timeText = remember(entry.receivedAtMillis) {
        DIAGNOSTIC_TIME_FORMAT.format(
            Instant.ofEpochMilli(entry.receivedAtMillis).atZone(ZoneId.systemDefault()),
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Ground, cardShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            when (val result = entry.result) {
                is QrisNotificationDiagnosticResult.Spoken -> StateStamp(
                    text = stringResource(
                        R.string.qris_voice_diagnostics_status_spoken,
                        Rupiah.format(result.amount),
                    ),
                    color = SuccessGreen,
                    background = SuccessWash,
                )

                is QrisNotificationDiagnosticResult.Ignored -> StateStamp(
                    text = stringResource(R.string.qris_voice_diagnostics_status_ignored),
                    color = InkMuted,
                    background = SupportWash,
                )
            }
            Text(
                text = timeText,
                style = OtoType.MetaMono,
                color = InkMuted,
            )
        }

        Text(
            text = entry.title.ifBlank { stringResource(R.string.qris_voice_diagnostics_no_title) },
            style = OtoType.BodyStrong,
            color = Ink,
        )
        Text(
            text = entry.text.ifBlank { stringResource(R.string.qris_voice_diagnostics_no_text) },
            style = OtoType.Meta,
            color = InkMuted,
        )

        val result = entry.result
        if (result is QrisNotificationDiagnosticResult.Ignored) {
            Text(
                text = stringResource(ignoreReasonStringRes(result.reason)),
                style = OtoType.Meta,
                color = BrandDeep,
            )
        }
    }
}

private fun ignoreReasonStringRes(reason: QrisNotificationIgnoreReason): Int = when (reason) {
    QrisNotificationIgnoreReason.ONGOING -> R.string.qris_voice_ignore_ongoing
    QrisNotificationIgnoreReason.GROUP_SUMMARY -> R.string.qris_voice_ignore_group_summary
    QrisNotificationIgnoreReason.EMPTY_TEXT -> R.string.qris_voice_ignore_empty_text
    QrisNotificationIgnoreReason.EXCLUDED_KEYWORD -> R.string.qris_voice_ignore_excluded_keyword
    QrisNotificationIgnoreReason.NOT_INCOMING_PAYMENT -> R.string.qris_voice_ignore_not_incoming
    QrisNotificationIgnoreReason.AMOUNT_NOT_FOUND -> R.string.qris_voice_ignore_amount_not_found
    QrisNotificationIgnoreReason.DUPLICATE -> R.string.qris_voice_ignore_duplicate
}

private val DIAGNOSTIC_TIME_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", Locale.forLanguageTag("id-ID"))

@Composable
private fun QrisVoiceSwitchRow(
    label: String,
    description: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val toggleShape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(toggleShape)
            .background(Ground, toggleShape)
            .clickable(role = Role.Switch) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle(!checked)
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = OtoType.BodyStrong,
                color = Ink,
            )
            Text(
                text = description,
                style = OtoType.Meta,
                color = InkMuted,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Paper,
                checkedTrackColor = Brand,
                uncheckedThumbColor = Paper,
                uncheckedTrackColor = Support,
                uncheckedBorderColor = Support,
            ),
        )
    }
}

@Composable
private fun NotificationAccessStatusSection(
    hasNotificationAccess: Boolean,
    onOpenNotificationAccessSettings: () -> Unit,
) {
    if (hasNotificationAccess) {
        ReadyStatusBanner(
            text = stringResource(R.string.qris_voice_notification_access_granted),
            trailing = {
                OtoTextButton(
                    label = stringResource(R.string.qris_voice_notification_access_manage),
                    onClick = onOpenNotificationAccessSettings,
                    color = SuccessGreen,
                )
            },
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoBox(
                title = stringResource(R.string.qris_voice_notification_access_missing_title),
                body = stringResource(R.string.qris_voice_notification_access_missing_body),
            )
            InfoBox(
                title = stringResource(R.string.qris_voice_restricted_settings_title),
                body = stringResource(R.string.qris_voice_restricted_settings_body),
            )
            OtoButton(
                label = stringResource(R.string.qris_voice_open_notification_access),
                onClick = onOpenNotificationAccessSettings,
                style = OtoButtonStyle.Outlined,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ReadyStatusBanner(
    text: String,
    trailing: @Composable () -> Unit,
) {
    val readyShape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(readyShape)
            .background(SuccessWash, readyShape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OtoIcon(
            glyph = OtoGlyph.Check,
            modifier = Modifier.size(16.dp),
            tint = SuccessGreen,
            strokeWidth = 2.4.dp,
        )
        Text(
            text = text,
            style = OtoType.Meta,
            color = SuccessGreen,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
private fun QrisVoiceSetupWarning(
    title: String,
    body: String,
    onOpenTtsSettings: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoBox(title = title, body = body)
        OtoButton(
            label = stringResource(R.string.qris_voice_open_tts_settings),
            onClick = onOpenTtsSettings,
            style = OtoButtonStyle.Outlined,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ShopProfileCard(
    shopName: String,
    shopAddress: String,
    canSave: Boolean,
    onShopNameChange: (String) -> Unit,
    onShopAddressChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.shop_profile_section),
                    style = OtoType.SectionTitle,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.shop_profile_subtitle),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }
            OtoTextField(
                value = shopName,
                onValueChange = onShopNameChange,
                label = stringResource(R.string.shop_name_label),
                placeholder = stringResource(R.string.shop_name_hint),
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            )
            OtoTextField(
                value = shopAddress,
                onValueChange = onShopAddressChange,
                label = stringResource(R.string.shop_address_label),
                placeholder = stringResource(R.string.shop_address_hint),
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
private fun BankTransferSettingsCard(
    bankName: String,
    bankAccount: String,
    bankHolder: String,
    canSave: Boolean,
    onBankNameChange: (String) -> Unit,
    onBankAccountChange: (String) -> Unit,
    onBankHolderChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.bank_section_title),
                    style = OtoType.SectionTitle,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.bank_section_subtitle),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }
            OtoTextField(
                value = bankName,
                onValueChange = onBankNameChange,
                label = stringResource(R.string.bank_name_label),
                placeholder = stringResource(R.string.bank_name_hint),
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Next,
            )
            OtoTextField(
                value = bankAccount,
                onValueChange = onBankAccountChange,
                label = stringResource(R.string.bank_account_label),
                placeholder = stringResource(R.string.bank_account_hint),
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
                mono = true,
            )
            OtoTextField(
                value = bankHolder,
                onValueChange = onBankHolderChange,
                label = stringResource(R.string.bank_holder_label),
                placeholder = stringResource(R.string.bank_holder_hint),
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            )
            OtoButton(
                label = stringResource(R.string.bank_save),
                onClick = onSave,
                style = OtoButtonStyle.Primary,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DisplayScaleSettingsCard(
    selectedScale: DisplayScale,
    onSelect: (DisplayScale) -> Unit,
) {
    CouponCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.text_size_section_title),
                    style = OtoType.SectionTitle,
                    color = Ink,
                )
                Text(
                    text = stringResource(R.string.text_size_section_subtitle),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DisplayScalePill(
                        title = stringResource(R.string.display_scale_compact_title),
                        subtitle = stringResource(R.string.display_scale_compact_desc),
                        selected = selectedScale == DisplayScale.COMPACT,
                        onClick = { onSelect(DisplayScale.COMPACT) },
                        modifier = Modifier.weight(1f),
                    )
                    DisplayScalePill(
                        title = stringResource(R.string.display_scale_standard_title),
                        subtitle = stringResource(R.string.display_scale_standard_desc),
                        selected = selectedScale == DisplayScale.STANDARD,
                        onClick = { onSelect(DisplayScale.STANDARD) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DisplayScalePill(
                        title = stringResource(R.string.display_scale_large_title),
                        subtitle = stringResource(R.string.display_scale_large_desc),
                        selected = selectedScale == DisplayScale.LARGE,
                        onClick = { onSelect(DisplayScale.LARGE) },
                        modifier = Modifier.weight(1f),
                    )
                    DisplayScalePill(
                        title = stringResource(R.string.display_scale_xlarge_title),
                        subtitle = stringResource(R.string.display_scale_xlarge_desc),
                        selected = selectedScale == DisplayScale.EXTRA_LARGE,
                        onClick = { onSelect(DisplayScale.EXTRA_LARGE) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            val previewShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(previewShape)
                    .background(Ground, previewShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.display_scale_preview_label),
                    style = OtoType.BodyStrong.copy(fontSize = 15.sp),
                    color = Ink,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.display_scale_preview_price),
                    style = OtoType.Figure,
                    color = BrandDeep,
                )
            }
        }
    }
}

@Composable
private fun DisplayScalePill(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .heightIn(min = 66.dp)
            .otoShadow(shape = shape, elevation = if (selected) 5.dp else 0.dp)
            .clip(shape)
            .background(if (selected) Paper else Ground, shape)
            .border(1.5.dp, if (selected) Brand else Hairline, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) Brand else Paper, CircleShape)
                .border(2.dp, if (selected) Brand else Support, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                OtoIcon(
                    glyph = OtoGlyph.Check,
                    modifier = Modifier.size(13.dp),
                    tint = Ink,
                    strokeWidth = 2.5.dp,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = OtoType.BodyStrong.copy(fontSize = 15.sp),
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = OtoType.Meta.copy(fontSize = 12.sp),
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PermissionRequiredContent(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoBox(
            title = stringResource(R.string.printer_permission_title),
            body = stringResource(
                if (permanentlyDenied) R.string.bluetooth_permission_denied else R.string.printer_permission_body,
            ),
        )
        OtoButton(
            label = stringResource(
                if (permanentlyDenied) R.string.printer_open_app_settings else R.string.printer_grant_permission,
            ),
            onClick = onRequestPermission,
            style = OtoButtonStyle.Stamp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun InfoBox(title: String, body: String?) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Ground, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = title, style = OtoType.BodyStrong, color = Ink)
        if (body != null) {
            Text(text = body, style = OtoType.Meta, color = InkMuted)
        }
    }
}

@Composable
private fun PairedDeviceRadioPill(
    device: SavedPrinter,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .otoShadow(shape = shape, elevation = if (selected) 5.dp else 0.dp)
            .clip(shape)
            .background(if (selected) Paper else Ground, shape)
            .border(1.5.dp, if (selected) Brand else Hairline, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) Brand else Paper, CircleShape)
                .border(2.dp, if (selected) Brand else Support, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                OtoIcon(
                    glyph = OtoGlyph.Check,
                    modifier = Modifier.size(15.dp),
                    tint = Ink,
                    strokeWidth = 2.5.dp,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = OtoType.BodyStrong.copy(fontSize = androidx.compose.ui.unit.TextUnit.Unspecified),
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
    }
}

private fun Context.startFirstAvailableActivity(intents: List<Intent>) {
    for (intent in intents) {
        val launched = try {
            startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
        if (launched) break
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview(name = "Pengaturan", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun PrinterSettingsPreview() {
    OtoNotaTheme {
        PrinterSettingsScreen(
            state = PrinterSettingsUiState(
                shopNameInput = "Pancalan Motor",
                savedShopName = "Pancalan Motor",
                bankNameInput = "BCA",
                bankAccountInput = "1234567890",
                bankHolderInput = "Pancalan Motor",
                savedPrinter = SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55"),
                devicesStatus = PairedDevicesStatus.READY,
                pairedDevices = listOf(
                    SavedPrinter("Xantri BT-58D", "00:11:22:33:44:55"),
                    SavedPrinter("EPPOS EP58D", "66:77:88:99:AA:BB"),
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
