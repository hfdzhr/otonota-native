package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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

/** Clean white rounded-24 card lifted with soft directional shadow. */
@Composable
fun CouponCard(
    modifier: Modifier = Modifier,
    background: Color = Paper,
    elevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(shape = shape, elevation = elevation)
            .clip(shape)
            .background(background, shape),
        content = content,
    )
}

@Composable
fun CouponHead(
    title: String,
    modifier: Modifier = Modifier,
    stamp: String? = null,
    stampColor: Color = BrandDeep,
    titleColor: Color = Ink,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = OtoType.SectionTitle,
            color = titleColor,
            modifier = Modifier.weight(1f),
        )
        if (stamp != null) {
            StateStamp(text = stamp, color = stampColor)
            Spacer(Modifier.width(8.dp))
        }
        if (trailing != null) {
            trailing(this)
        }
    }
}

@Composable
fun StateStamp(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = BrandDeep,
    background: Color = BrandWash,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .padding(horizontal = 11.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = OtoType.Stamp,
            color = color,
        )
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = OtoType.Label,
            color = InkMuted,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing(this)
        }
    }
}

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
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = OtoType.BodyStrong,
            color = Ink,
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

@Composable
fun ReceiptEmptyHint() {
    CouponEmptyHint(
        title = stringResource(R.string.receipt_empty_title),
        body = stringResource(R.string.receipt_empty_body),
    )
}
