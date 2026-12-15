package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.ui.theme.CarbonCopyEdge

/**
 * Dashed perforation: the tear line that separates one coupon from the next, and
 * the top and bottom edge of the carbon copy. Drawn rather than imaged so it
 * stays hairline-crisp at any density. It belongs to coupon separation only —
 * never a general divider.
 */
@Composable
fun PerforationRule(
    modifier: Modifier = Modifier,
    color: Color = CarbonCopyEdge,
    dash: Dp = 7.dp,
    gap: Dp = 5.dp,
    thickness: Dp = 1.5.dp,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness),
    ) {
        val dashPx = dash.toPx()
        val gapPx = gap.toPx()
        val strokeWidth = size.height
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = color,
                start = Offset(x, strokeWidth / 2f),
                end = Offset((x + dashPx).coerceAtMost(size.width), strokeWidth / 2f),
                strokeWidth = strokeWidth,
            )
            x += dashPx + gapPx
        }
    }
}
