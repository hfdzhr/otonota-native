package id.otonota.nativeapp.ui.success

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.CouponHead
import id.otonota.nativeapp.ui.components.HairlineRule
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.PerforationRule
import id.otonota.nativeapp.ui.theme.Carbon
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.util.Rupiah

/**
 * The coupon after it left the printer. The only things left to do are the two
 * a shopkeeper does with cash in hand: read the total, then work out the change.
 */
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
            .background(Ground)
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PerforationRule()
            CouponCard {
                CouponHead(
                    title = stringResource(R.string.receipt_header),
                    stamp = stringResource(R.string.success_printed),
                )
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.success_total_label).uppercase(),
                            style = OtoType.Label,
                            color = InkMuted,
                        )
                        Text(
                            text = Rupiah.format(state.total),
                            style = OtoType.AmountLarge.copy(
                                fontSize = TextUnit.Unspecified,
                                lineHeight = TextUnit.Unspecified,
                            ),
                            color = Carbon,
                            maxLines = 1,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 22.sp,
                                maxFontSize = 38.sp,
                                stepSize = 1.sp,
                            ),
                        )
                    }
                    HairlineRule()
                    OtoTextField(
                        value = state.receivedRaw,
                        onValueChange = onReceivedChange,
                        label = stringResource(R.string.success_received_label),
                        placeholder = stringResource(R.string.success_received_hint),
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                        mono = true,
                        inputTransformation = DigitsOnlyInputTransformation,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.success_change_label).uppercase(),
                            style = OtoType.Label,
                            color = if (state.hasShortfall) StampRed else InkMuted,
                        )
                        if (state.hasShortfall) {
                            Text(
                                text = stringResource(R.string.success_shortfall),
                                style = OtoType.BodyStrong,
                                color = StampRed,
                            )
                        } else {
                            Text(
                                text = Rupiah.format(state.change),
                                style = OtoType.Amount.copy(
                                    fontSize = TextUnit.Unspecified,
                                    lineHeight = TextUnit.Unspecified,
                                ),
                                color = Carbon,
                                maxLines = 1,
                                autoSize = TextAutoSize.StepBased(
                                    minFontSize = 20.sp,
                                    maxFontSize = 27.sp,
                                    stepSize = 1.sp,
                                ),
                            )
                        }
                    }
                }
            }
            PerforationRule()
            Text(
                text = stringResource(R.string.success_printed_detail),
                style = OtoType.Meta,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(2.dp))
            OtoButton(
                label = stringResource(R.string.success_new_transaction),
                onClick = onNewTransaction,
                style = OtoButtonStyle.Primary,
                glyph = OtoGlyph.Check,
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
