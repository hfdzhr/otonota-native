package id.otonota.nativeapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.Support
import id.otonota.nativeapp.ui.theme.SupportWash

/**
 * 3-step linear progress rail with circular bullet points positioned directly
 * on the orange track line, centered over each step label.
 */
@Composable
fun StepperRail(
    step1Done: Boolean,
    step2Done: Boolean,
    step3Done: Boolean,
    progressFraction: Float,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        label = "stepper-progress",
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
        ) {
            val cy = size.height / 2f
            val colW = size.width / 3f
            val startX = colW * 0.5f
            val endX = colW * 2.5f
            val trackSpan = (endX - startX).coerceAtLeast(1f)
            val trackThickness = 4.dp.toPx()

            drawLine(
                color = SupportWash,
                start = Offset(startX, cy),
                end = Offset(endX, cy),
                strokeWidth = trackThickness,
                cap = StrokeCap.Round,
            )
            if (animatedProgress > 0f) {
                drawLine(
                    color = Brand,
                    start = Offset(startX, cy),
                    end = Offset(startX + trackSpan * animatedProgress, cy),
                    strokeWidth = trackThickness,
                    cap = StrokeCap.Round,
                )
            }

            val states = listOf(step1Done, step2Done, step3Done)
            val nodeXs = listOf(colW * 0.5f, colW * 1.5f, colW * 2.5f)
            val dotRadius = 6.dp.toPx()
            val whiteCutout = 8.5.dp.toPx()
            val washHalo = 10.dp.toPx()

            nodeXs.forEachIndexed { index, x ->
                val done = states[index]
                if (done) {
                    drawCircle(color = BrandWash, radius = washHalo, center = Offset(x, cy))
                }
                drawCircle(color = Paper, radius = whiteCutout, center = Offset(x, cy))
                drawCircle(
                    color = if (done) Brand else Support,
                    radius = dotRadius,
                    center = Offset(x, cy),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            StepLabel(
                text = stringResource(R.string.step_vehicle),
                active = step1Done,
                modifier = Modifier.weight(1f),
            )
            StepLabel(
                text = stringResource(R.string.step_services),
                active = step2Done,
                modifier = Modifier.weight(1f),
            )
            StepLabel(
                text = stringResource(R.string.step_payment),
                active = step3Done,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StepLabel(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = OtoType.Label.copy(
            fontSize = 12.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
        ),
        color = if (active) Ink else InkMuted,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
