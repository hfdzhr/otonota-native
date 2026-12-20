package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.StampRedWash

/**
 * Clean pill printer status bar inside the header, with NO bullet dot.
 */
@Composable
fun PrinterStatusBar(
    status: PrinterStatus,
    printerName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(50)
    val isMissing = status == PrinterStatus.NOT_SELECTED
    val bgColor = if (isMissing) StampRedWash else Ground
    val iconTint = if (isMissing) StampRed else BrandDeep
    val textColor = if (isMissing) StampRed else Ink

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(pillShape)
            .background(bgColor, pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = OtoGlyph.Print,
            modifier = Modifier.size(18.dp),
            tint = iconTint,
            strokeWidth = 2.dp,
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = if (isMissing) {
                stringResource(R.string.printer_status_not_selected)
            } else {
                stringResource(
                    R.string.printer_status_selected,
                    printerName ?: stringResource(R.string.printer_default_name),
                )
            },
            style = OtoType.Label,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.printer_change_action),
            style = OtoType.Label,
            color = if (isMissing) StampRed else BrandDeep,
        )
    }
}

@Composable
fun AttentionRule(modifier: Modifier = Modifier) {
    Box(modifier = modifier)
}
