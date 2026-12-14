package id.otonota.nativeapp.ui.success

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.theme.AlertRed
import id.otonota.nativeapp.ui.theme.AlertRedLight
import id.otonota.nativeapp.ui.theme.Canvas
import id.otonota.nativeapp.ui.theme.GreenAction
import id.otonota.nativeapp.ui.theme.GreenDark
import id.otonota.nativeapp.ui.theme.GreenLight
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OutlineSoft
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface
import id.otonota.nativeapp.util.Rupiah

@Composable
fun SuccessRoute(
    total: Long,
    onNewTransaction: () -> Unit,
) {
    val viewModel: SuccessViewModel = viewModel { SuccessViewModel(total) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = onNewTransaction)
    SuccessScreen(
        state = state,
        onReceivedChange = viewModel::updateReceived,
        onNewTransaction = onNewTransaction,
    )
}

@Composable
fun SuccessScreen(
    state: SuccessUiState,
    onReceivedChange: (String) -> Unit,
    onNewTransaction: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(GreenAction)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.success_printed),
                    style = OtoType.Headline,
                    color = Surface,
                )
                Text(
                    text = stringResource(R.string.success_printed_detail),
                    style = OtoType.Body,
                    color = Surface,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Surface)
                    .border(1.5.dp, OutlineSoft, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.success_total_label),
                    style = OtoType.Label,
                    color = InkMuted,
                )
                Text(
                    text = Rupiah.format(state.total),
                    style = OtoType.Display.copy(fontSize = TextUnit.Unspecified, lineHeight = TextUnit.Unspecified),
                    color = Ink,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 32.sp, stepSize = 1.sp),
                )
                OtoTextField(
                    value = state.receivedRaw,
                    onValueChange = onReceivedChange,
                    label = stringResource(R.string.success_received_label),
                    placeholder = stringResource(R.string.success_received_hint),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    inputTransformation = DigitsOnlyInputTransformation,
                )
                Spacer(Modifier.height(2.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (state.hasShortfall) AlertRedLight else GreenLight)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.success_change_label),
                        style = OtoType.Label,
                        color = if (state.hasShortfall) AlertRed else GreenDark,
                    )
                    if (state.hasShortfall) {
                        Text(
                            text = stringResource(R.string.success_shortfall),
                            style = OtoType.Body,
                            color = Ink,
                        )
                    } else {
                        Text(
                            text = Rupiah.format(state.change),
                            style = OtoType.Display.copy(fontSize = TextUnit.Unspecified, lineHeight = TextUnit.Unspecified),
                            color = GreenDark,
                            maxLines = 1,
                            autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 32.sp, stepSize = 1.sp),
                        )
                    }
                }
            }
            OtoButton(
                label = stringResource(R.string.success_new_transaction),
                onClick = onNewTransaction,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val DigitsOnlyInputTransformation = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) {
        revertAllChanges()
    }
}
