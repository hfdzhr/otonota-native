package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class OtoGlyph {
    ArrowBack,
    ArrowForward,
    ArrowUp,
    ArrowDown,
    Close,
    Check,
    ChevronRight,
    ChevronDown,
    Plus,
    Minus,
    Trash,
    History,
    Settings,
    Print,
    Receipt,
    AddHint,
    User,
    Bike,
    Phone,
    Search,
    Edit,
    Copy,
    Share,
    Download,
    QrCode,
    CategoryOil,
    CategoryTire,
    CategoryBattery,
    CategoryWash,
    CategoryOnSite,
    CategoryService,
    CategoryOther,
}

@Composable
fun OtoIcon(
    glyph: OtoGlyph,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    strokeWidth: Dp = 2.dp,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val m = minOf(w, h)
        val sw = strokeWidth.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cx = w / 2f
        val cy = h / 2f

        when (glyph) {
            OtoGlyph.ArrowBack -> {
                drawLine(tint, Offset(w * 0.72f, cy), Offset(w * 0.28f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.48f, h * 0.28f), Offset(w * 0.28f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.28f, cy), Offset(w * 0.48f, h * 0.72f), sw, StrokeCap.Round)
            }

            OtoGlyph.ArrowForward -> {
                drawLine(tint, Offset(w * 0.22f, cy), Offset(w * 0.78f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.54f, h * 0.26f), Offset(w * 0.78f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, cy), Offset(w * 0.54f, h * 0.74f), sw, StrokeCap.Round)
            }

            OtoGlyph.ArrowUp -> {
                drawLine(tint, Offset(w * 0.24f, h * 0.62f), Offset(cx, h * 0.36f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.36f), Offset(w * 0.76f, h * 0.62f), sw, StrokeCap.Round)
            }

            OtoGlyph.ArrowDown -> {
                drawLine(tint, Offset(w * 0.24f, h * 0.38f), Offset(cx, h * 0.64f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.64f), Offset(w * 0.76f, h * 0.38f), sw, StrokeCap.Round)
            }

            OtoGlyph.Close -> {
                drawLine(tint, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.72f, h * 0.72f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.28f, h * 0.72f), sw, StrokeCap.Round)
            }

            OtoGlyph.Check -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.52f), Offset(w * 0.42f, h * 0.72f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.72f), Offset(w * 0.78f, h * 0.30f), sw, StrokeCap.Round)
            }

            OtoGlyph.ChevronRight -> {
                drawLine(tint, Offset(w * 0.40f, h * 0.26f), Offset(w * 0.62f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, cy), Offset(w * 0.40f, h * 0.74f), sw, StrokeCap.Round)
            }

            OtoGlyph.ChevronDown -> {
                drawLine(tint, Offset(w * 0.26f, h * 0.40f), Offset(cx, h * 0.62f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.62f), Offset(w * 0.74f, h * 0.40f), sw, StrokeCap.Round)
            }

            OtoGlyph.Plus -> {
                drawLine(tint, Offset(w * 0.25f, cy), Offset(w * 0.75f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.25f), Offset(cx, h * 0.75f), sw, StrokeCap.Round)
            }

            OtoGlyph.Minus -> {
                drawLine(tint, Offset(w * 0.25f, cy), Offset(w * 0.75f, cy), sw, StrokeCap.Round)
            }

            OtoGlyph.Trash -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.30f), Offset(w * 0.80f, h * 0.30f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.30f), Offset(w * 0.40f, h * 0.20f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.60f, h * 0.30f), Offset(w * 0.60f, h * 0.20f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.20f), Offset(w * 0.60f, h * 0.20f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.29f, h * 0.30f), Offset(w * 0.35f, h * 0.86f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.71f, h * 0.30f), Offset(w * 0.65f, h * 0.86f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.35f, h * 0.86f), Offset(w * 0.65f, h * 0.86f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.42f), Offset(cx, h * 0.74f), sw, StrokeCap.Round)
            }

            OtoGlyph.History -> {
                drawCircle(tint, radius = m * 0.34f, center = Offset(cx, cy), style = stroke)
                drawLine(tint, Offset(cx, cy), Offset(cx, cy - m * 0.18f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy), Offset(cx + m * 0.15f, cy + m * 0.08f), sw, StrokeCap.Round)
            }

            OtoGlyph.Settings -> {
                val xs = w * 0.18f
                val xe = w * 0.82f
                val ys = listOf(h * 0.28f, h * 0.50f, h * 0.72f)
                val knobs = listOf(w * 0.62f, w * 0.38f, w * 0.58f)
                ys.forEachIndexed { index, y ->
                    drawLine(tint, Offset(xs, y), Offset(xe, y), sw, StrokeCap.Round)
                    drawCircle(tint, radius = sw * 1.7f, center = Offset(knobs[index], y))
                }
            }

            OtoGlyph.Print -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.30f, h * 0.14f),
                    size = Size(w * 0.40f, h * 0.24f),
                    cornerRadius = CornerRadius(sw),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.36f),
                    size = Size(w * 0.72f, h * 0.34f),
                    cornerRadius = CornerRadius(m * 0.10f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.30f, h * 0.62f),
                    size = Size(w * 0.40f, h * 0.24f),
                    cornerRadius = CornerRadius(sw),
                    style = stroke,
                )
            }

            OtoGlyph.Receipt -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.26f, h * 0.12f),
                    size = Size(w * 0.48f, h * 0.62f),
                    cornerRadius = CornerRadius(m * 0.06f),
                    style = stroke,
                )
                val teeth = 4
                val left = w * 0.26f
                val toothWidth = w * 0.48f / teeth
                repeat(teeth) { index ->
                    val x = left + toothWidth * index
                    drawLine(tint, Offset(x, h * 0.74f), Offset(x + toothWidth / 2f, h * 0.86f), sw, StrokeCap.Round)
                    drawLine(tint, Offset(x + toothWidth / 2f, h * 0.86f), Offset(x + toothWidth, h * 0.74f), sw, StrokeCap.Round)
                }
                drawLine(tint, Offset(w * 0.38f, h * 0.30f), Offset(w * 0.62f, h * 0.30f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.38f, h * 0.44f), Offset(w * 0.62f, h * 0.44f), sw, StrokeCap.Round)
            }

            OtoGlyph.AddHint -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    cornerRadius = CornerRadius(m * 0.16f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.34f, cy), Offset(w * 0.66f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.34f), Offset(cx, h * 0.66f), sw, StrokeCap.Round)
            }

            OtoGlyph.User -> {
                drawCircle(tint, radius = m * 0.17f, center = Offset(cx, h * 0.34f), style = stroke)
                val arc = Path().apply {
                    moveTo(w * 0.22f, h * 0.84f)
                    cubicTo(w * 0.22f, h * 0.58f, w * 0.78f, h * 0.58f, w * 0.78f, h * 0.84f)
                }
                drawPath(arc, tint, style = stroke)
            }

            OtoGlyph.Bike -> {
                drawCircle(tint, radius = m * 0.15f, center = Offset(w * 0.25f, h * 0.70f), style = stroke)
                drawCircle(tint, radius = m * 0.15f, center = Offset(w * 0.75f, h * 0.70f), style = stroke)
                drawLine(tint, Offset(w * 0.25f, h * 0.70f), Offset(w * 0.46f, h * 0.44f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.44f), Offset(w * 0.66f, h * 0.44f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.32f), Offset(w * 0.75f, h * 0.70f), sw, StrokeCap.Round)
            }

            OtoGlyph.Phone -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.28f, h * 0.14f),
                    size = Size(w * 0.44f, h * 0.72f),
                    cornerRadius = CornerRadius(m * 0.12f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.44f, h * 0.74f), Offset(w * 0.56f, h * 0.74f), sw, StrokeCap.Round)
            }

            OtoGlyph.Search -> {
                drawCircle(tint, radius = m * 0.29f, center = Offset(w * 0.44f, h * 0.44f), style = stroke)
                drawLine(tint, Offset(w * 0.66f, h * 0.66f), Offset(w * 0.84f, h * 0.84f), sw, StrokeCap.Round)
            }

            OtoGlyph.Edit -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.80f, h * 0.82f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.24f, h * 0.68f), Offset(w * 0.66f, h * 0.26f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.74f), Offset(w * 0.74f, h * 0.32f), sw, StrokeCap.Round)
            }

            OtoGlyph.Copy -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.34f, h * 0.34f),
                    size = Size(w * 0.50f, h * 0.50f),
                    cornerRadius = CornerRadius(m * 0.08f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.20f, h * 0.62f), Offset(w * 0.20f, h * 0.20f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.62f, h * 0.20f), sw, StrokeCap.Round)
            }

            OtoGlyph.Share -> {
                drawCircle(tint, radius = m * 0.11f, center = Offset(w * 0.74f, h * 0.24f), style = stroke)
                drawCircle(tint, radius = m * 0.11f, center = Offset(w * 0.26f, cy), style = stroke)
                drawCircle(tint, radius = m * 0.11f, center = Offset(w * 0.74f, h * 0.76f), style = stroke)
                drawLine(tint, Offset(w * 0.36f, cy - h * 0.06f), Offset(w * 0.64f, h * 0.29f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, cy + h * 0.06f), Offset(w * 0.64f, h * 0.71f), sw, StrokeCap.Round)
            }

            OtoGlyph.Download -> {
                drawLine(tint, Offset(cx, h * 0.18f), Offset(cx, h * 0.66f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.48f), Offset(cx, h * 0.66f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.68f, h * 0.48f), Offset(cx, h * 0.66f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.80f, h * 0.82f), sw, StrokeCap.Round)
            }

            OtoGlyph.QrCode -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.28f, h * 0.28f),
                    cornerRadius = CornerRadius(sw * 0.6f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.56f, h * 0.16f),
                    size = Size(w * 0.28f, h * 0.28f),
                    cornerRadius = CornerRadius(sw * 0.6f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.56f),
                    size = Size(w * 0.28f, h * 0.28f),
                    cornerRadius = CornerRadius(sw * 0.6f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.58f, h * 0.58f),
                    size = Size(w * 0.24f, h * 0.24f),
                    cornerRadius = CornerRadius(sw * 0.6f),
                    style = stroke,
                )
            }

            OtoGlyph.CategoryOil -> {
                val droplet = Path().apply {
                    moveTo(cx, h * 0.14f)
                    cubicTo(w * 0.86f, h * 0.46f, w * 0.80f, h * 0.86f, cx, h * 0.86f)
                    cubicTo(w * 0.20f, h * 0.86f, w * 0.14f, h * 0.46f, cx, h * 0.14f)
                    close()
                }
                drawPath(droplet, tint)
            }

            OtoGlyph.CategoryTire -> {
                drawCircle(tint, radius = m * 0.36f, center = Offset(cx, cy), style = Stroke(sw * 1.6f))
                drawCircle(tint, radius = m * 0.14f, center = Offset(cx, cy), style = Stroke(sw * 1.2f))
            }

            OtoGlyph.CategoryBattery -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.32f),
                    size = Size(w * 0.68f, h * 0.46f),
                    cornerRadius = CornerRadius(m * 0.08f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.38f, h * 0.18f),
                    size = Size(w * 0.10f, h * 0.14f),
                    cornerRadius = CornerRadius(sw),
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.56f, h * 0.18f),
                    size = Size(w * 0.10f, h * 0.14f),
                    cornerRadius = CornerRadius(sw),
                )
            }

            OtoGlyph.CategoryWash -> {
                drawCircle(tint, radius = m * 0.20f, center = Offset(w * 0.36f, h * 0.58f))
                drawCircle(tint, radius = m * 0.13f, center = Offset(w * 0.66f, h * 0.40f))
                drawCircle(tint, radius = m * 0.09f, center = Offset(w * 0.70f, h * 0.72f))
            }

            OtoGlyph.CategoryOnSite -> {
                drawCircle(
                    tint,
                    radius = m * 0.22f,
                    center = Offset(cx, h * 0.40f),
                    style = Stroke(sw * 1.4f),
                )
                val pin = Path().apply {
                    moveTo(w * 0.32f, h * 0.50f)
                    lineTo(w * 0.68f, h * 0.50f)
                    lineTo(cx, h * 0.88f)
                    close()
                }
                drawPath(pin, tint)
            }

            OtoGlyph.CategoryService -> {
                val nut = Path().apply {
                    val radius = m * 0.36f
                    repeat(6) { index ->
                        val angle = Math.toRadians(60.0 * index - 90.0)
                        val x = cx + (radius * Math.cos(angle)).toFloat()
                        val y = cy + (radius * Math.sin(angle)).toFloat()
                        if (index == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(nut, tint, style = Stroke(sw * 1.4f, join = StrokeJoin.Round))
                drawCircle(tint, radius = m * 0.10f, center = Offset(cx, cy))
            }

            OtoGlyph.CategoryOther -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.22f),
                    size = Size(w * 0.56f, h * 0.56f),
                    cornerRadius = CornerRadius(m * 0.14f),
                    style = stroke,
                )
            }
        }
    }
}
