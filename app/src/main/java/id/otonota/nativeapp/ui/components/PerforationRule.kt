package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.ui.theme.Surface

/**
 * The signature torn-paper edge of the thermal receipt. It fills the container's
 * own colour into zigzag teeth so the shape reads as negative space, and it is
 * never reused as a general divider (DESIGN.md).
 */
@Composable
fun ReceiptEdge(
    modifier: Modifier = Modifier,
    color: Color = Surface,
    height: Dp = 8.dp,
    toothWidth: Dp = 12.dp,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val teeth = (size.width / toothWidth.toPx()).toInt().coerceAtLeast(2)
        val step = size.width / teeth
        val path = Path().apply {
            moveTo(0f, 0f)
            var x = 0f
            repeat(teeth) {
                lineTo(x + step / 2f, size.height)
                lineTo(x + step, 0f)
                x += step
            }
            lineTo(size.width, 0f)
            close()
        }
        drawPath(path, color)
    }
}
