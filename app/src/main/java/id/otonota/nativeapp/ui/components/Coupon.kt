package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.otoShadow

/** Ticket stock: white, 4dp corners, soft shadow with no border. */
@Composable
fun CouponCard(
    modifier: Modifier = Modifier,
    background: Color = Paper,
    elevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(4.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(shape = shape, elevation = elevation)
            .clip(shape)
            .background(background, shape),
        content = content,
    )
}

/**
 * The head of a coupon: a deep-orange (or support-grey on Struk) number tab,
 * the section title, and at most one state stamp.
 */
@Composable
fun CouponHead(
    title: String,
    modifier: Modifier = Modifier,
    number: String? = null,
    stamp: String? = null,
    stampColor: Color = BrandDeep,
    tabColor: Color = BrandDeep,
    tabTextColor: Color = Paper,
    titleColor: Color = Ink,
    ruleColor: Color = Hairline,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (number != null) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .fillMaxHeight()
                        .background(tabColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = number,
                        style = OtoType.Stamp,
                        color = tabTextColor,
                    )
                }
                Spacer(Modifier.width(11.dp))
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = title.uppercase(),
                style = OtoType.Label,
                color = titleColor,
                modifier = Modifier.weight(1f),
            )
            if (stamp != null) {
                StateStamp(text = stamp, color = stampColor, rotated = true)
                Spacer(Modifier.width(12.dp))
            }
            if (trailing != null) {
                trailing(this)
            }
        }
        HairlineRule(color = ruleColor)
    }
}

/** A rubber stamp pressed onto the coupon: tinted, tracked, slightly askew. */
@Composable
fun StateStamp(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = BrandDeep,
    background: Color = BrandWash,
    rotated: Boolean = false,
) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = modifier
            .then(if (rotated) Modifier.rotate(-2f) else Modifier)
            .clip(shape)
            .background(background, shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = text.uppercase(),
            style = OtoType.Stamp,
            color = color,
        )
    }
}

/** `///` marker that opens a section outside a coupon, plus an optional action. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "///",
            style = OtoType.Label,
            color = BrandDeep,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = text.uppercase(),
            style = OtoType.Label,
            color = InkMuted,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing(this)
        }
    }
}

/** 1dp structural rule in the coupon's own hairline colour. */
@Composable
fun HairlineRule(
    modifier: Modifier = Modifier,
    color: Color = Hairline,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color),
    )
}

/** Dashed leader between a name and its price, as on a painted price board. */
@Composable
fun LeaderRule(
    modifier: Modifier = Modifier,
    color: Color = Hairline,
    width: Dp = 18.dp,
) {
    Canvas(modifier = modifier.width(width).height(1.5.dp)) {
        var x = 0f
        val dashPx = 3.dp.toPx()
        val gapPx = 3.dp.toPx()
        while (x < size.width) {
            drawLine(
                color = color,
                start = Offset(x, 0f),
                end = Offset((x + dashPx).coerceAtMost(size.width), 0f),
                strokeWidth = size.height,
            )
            x += dashPx + gapPx
        }
    }
}

/** Centred hint for a coupon that has nothing in it yet. */
@Composable
fun CouponEmptyHint(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    color: Color = InkMuted,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = OtoType.BodyStrong,
            color = color,
            textAlign = TextAlign.Center,
        )
        Text(
            text = body,
            style = OtoType.Meta,
            color = color,
            textAlign = TextAlign.Center,
        )
    }
}

/** Kept for the empty receipt: the same sentence the old system used. */
@Composable
fun ReceiptEmptyHint() {
    CouponEmptyHint(
        title = stringResource(R.string.receipt_empty_title),
        body = stringResource(R.string.receipt_empty_body),
    )
}
