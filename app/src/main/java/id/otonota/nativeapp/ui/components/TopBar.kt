package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow

@Composable
fun SecondaryTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backLabel: String = stringResource(R.string.action_back),
    trailing: (@Composable RowScope.() -> Unit)? = null,
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(50)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(elevation = 3.dp)
            .background(Paper)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(pillShape)
                    .background(SupportWash, pillShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBack()
                    }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OtoIcon(
                    glyph = OtoGlyph.ArrowBack,
                    modifier = Modifier.size(18.dp),
                    tint = Ink,
                    strokeWidth = 2.2.dp,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = backLabel,
                    style = OtoType.Label,
                    color = Ink,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = OtoType.ScreenTitle,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (trailing != null) {
                trailing(this)
            }
        }
        if (bottomContent != null) {
            bottomContent()
        }
        HairlineRule(color = Hairline)
    }
}
