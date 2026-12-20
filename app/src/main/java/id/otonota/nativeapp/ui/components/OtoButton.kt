package id.otonota.nativeapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.HairlineSoft
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow

enum class OtoButtonStyle {
    /** Primary orange pill CTA with black ink for high contrast: Bayar & Cetak, Cetak Struk Sekarang. */
    Stamp,
    /** Destructive pill confirmation: Hapus. */
    Danger,
    /** Solid black pill button for settings save actions. */
    Primary,
    /** Secondary white pill with subtle border: Batal, Simpan Gambar, Bagikan, Cetak Ulang. */
    Outlined,
    /** Tertiary quiet pill. */
    Quiet,
}

@Composable
fun OtoButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OtoButtonStyle = OtoButtonStyle.Primary,
    enabled: Boolean = true,
    glyph: OtoGlyph? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    height: Dp = when (style) {
        OtoButtonStyle.Quiet -> 48.dp
        OtoButtonStyle.Outlined -> 52.dp
        else -> 56.dp
    },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(50)
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        label = "oto-button-scale",
    )

    val fill = when (style) {
        OtoButtonStyle.Stamp -> Brand
        OtoButtonStyle.Danger -> StampRed
        OtoButtonStyle.Primary -> Ink
        OtoButtonStyle.Outlined -> Paper
        OtoButtonStyle.Quiet -> SupportWash
    }
    val content = when (style) {
        OtoButtonStyle.Stamp -> Ink
        OtoButtonStyle.Danger, OtoButtonStyle.Primary -> Paper
        OtoButtonStyle.Outlined, OtoButtonStyle.Quiet -> Ink
    }
    val borderColor = if (style == OtoButtonStyle.Outlined && enabled) Hairline else null

    val disabledFill = HairlineSoft
    val disabledContent = InkMuted.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .widthIn(min = 104.dp)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .otoShadow(shape = shape, elevation = if (enabled && (style == OtoButtonStyle.Stamp || style == OtoButtonStyle.Outlined)) 3.dp else 0.dp)
            .clip(shape)
            .background(if (enabled) fill else disabledFill, shape)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.5.dp, borderColor, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (glyph != null) {
                OtoIcon(
                    glyph = glyph,
                    modifier = Modifier.size(19.dp),
                    tint = if (enabled) content else disabledContent,
                    strokeWidth = 2.2.dp,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = OtoType.Button,
                color = if (enabled) content else disabledContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun OtoTextButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = BrandDeep,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            )
            .clickable(enabled = enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OtoType.Button,
            color = if (enabled) color else InkMuted.copy(alpha = 0.6f),
            maxLines = 1,
        )
    }
}

@Composable
fun OtoIconButton(
    glyph: OtoGlyph,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = Ink,
    background: Color = SupportWash,
    borderColor: Color? = null,
    elevation: Dp = 0.dp,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .size(size)
            .otoShadow(shape = CircleShape, elevation = if (enabled) elevation else 0.dp)
            .clip(CircleShape)
            .background(background, CircleShape)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.5.dp, borderColor, CircleShape)
                } else {
                    Modifier
                },
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(enabled = enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        OtoIcon(
            glyph = glyph,
            modifier = Modifier.size(size * 0.44f),
            tint = if (enabled) tint else InkMuted.copy(alpha = 0.5f),
            strokeWidth = 2.2.dp,
        )
    }
}

@Composable
fun OtoActionStripButton(
    label: String,
    glyph: OtoGlyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Paper,
    elevation: Dp = 0.dp,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .otoShadow(shape = shape, elevation = elevation)
            .clip(shape)
            .background(background, shape)
            .border(1.5.dp, Hairline, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = glyph,
            modifier = Modifier.size(19.dp),
            tint = BrandDeep,
            strokeWidth = 2.2.dp,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = OtoType.Button,
            color = Ink,
        )
    }
}
