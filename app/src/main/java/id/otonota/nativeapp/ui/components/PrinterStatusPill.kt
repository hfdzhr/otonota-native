package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.PrinterStatus
import id.otonota.nativeapp.ui.theme.AmberDark
import id.otonota.nativeapp.ui.theme.AmberLight
import id.otonota.nativeapp.ui.theme.GreenDark
import id.otonota.nativeapp.ui.theme.GreenLight
import id.otonota.nativeapp.ui.theme.OtoType

/**
 * The only persistent status surface in the app: always the first element under
 * the app bar, always tappable, amber until a printer has been chosen.
 */
@Composable
fun PrinterStatusPill(
    status: PrinterStatus,
    printerName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background: Color
    val foreground: Color
    val label: String

    when (status) {
        PrinterStatus.SELECTED -> {
            background = GreenLight
            foreground = GreenDark
            label = stringResource(
                R.string.printer_status_selected,
                printerName ?: stringResource(R.string.printer_default_name),
            )
        }

        PrinterStatus.NOT_SELECTED -> {
            background = AmberLight
            foreground = AmberDark
            label = stringResource(R.string.printer_status_not_selected)
        }
    }

    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .clip(shape)
            .background(background, shape)
            .border(2.dp, foreground.copy(alpha = 0.4f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = OtoGlyph.Print,
            modifier = Modifier.size(20.dp),
            tint = foreground,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = OtoType.Label,
            color = foreground,
            modifier = Modifier.weight(1f),
        )
        OtoIcon(
            glyph = OtoGlyph.ChevronRight,
            modifier = Modifier.size(18.dp),
            tint = foreground,
        )
    }
}
