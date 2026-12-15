package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.SupportWash

/**
 * The printer line, sitting directly beneath the white app bar.
 *
 * It has exactly two states, derived from the saved printer name — the app holds
 * no socket between prints, so it can never claim the printer is connected
 * (ADR-0001). When a printer is chosen the line stays quiet white with an orange
 * printer glyph; when none is chosen it becomes a white strip with a red
 * bottom accent.
 */
@Composable
fun PrinterStatusBar(
    status: PrinterStatus,
    printerName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (status) {
        PrinterStatus.SELECTED -> Column(modifier = modifier.fillMaxWidth().background(Paper)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.Print,
                    modifier = Modifier.size(17.dp),
                    tint = BrandDeep,
                    strokeWidth = 1.9.dp,
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = stringResource(
                        R.string.printer_status_selected,
                        printerName ?: stringResource(R.string.printer_default_name),
                    ),
                    style = OtoType.Meta.copy(fontSize = 13.sp),
                    color = Ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                OtoIcon(
                    glyph = OtoGlyph.ChevronRight,
                    modifier = Modifier.size(16.dp),
                    tint = InkMuted,
                )
            }
            HairlineRule(color = SupportWash)
        }

        PrinterStatus.NOT_SELECTED -> Row(
            modifier = modifier
                .fillMaxWidth()
                .background(Paper)
                .clickable(onClick = onClick)
                .heightIn(min = 48.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OtoIcon(
                glyph = OtoGlyph.Print,
                modifier = Modifier.size(19.dp),
                tint = StampRed,
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.printer_status_not_selected),
                style = OtoType.BodyStrong.copy(fontSize = 14.sp),
                color = StampRed,
                modifier = Modifier.weight(1f),
            )
            OtoIcon(
                glyph = OtoGlyph.ChevronRight,
                modifier = Modifier.size(16.dp),
                tint = StampRed,
            )
        }
    }
}

/** 2dp red rule that closes the attention strip. */
@Composable
fun AttentionRule(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(StampRed)
            .heightIn(min = 2.dp),
    )
}
