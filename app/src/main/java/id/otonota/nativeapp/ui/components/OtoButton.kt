package id.otonota.nativeapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.HairlineSoft
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed

/** Button roles matching the Brand Orange preview system. */
enum class OtoButtonStyle {
    /** The primary transaction/flow commitment: Cetak, Selesai. */
    Stamp,

    /** Destructive confirmation: Hapus. */
    Danger,

    /** Structural commitment that is not the stamp: Simpan, Transaksi baru. */
    Primary,

    /** Secondary action on white stock: Batal, Cetak ulang, Tampilkan/Lepas. */
    Outlined,

    /** Tertiary action that must stay quiet. */
    Quiet,
}

/**
 * Square-shouldered button on ticket stock. Pressing it presses a stamp: a short
 * scale depression plus a haptic tick, never a bounce.
 */
@Composable
fun OtoButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OtoButtonStyle = OtoButtonStyle.Primary,
    enabled: Boolean = true,
    glyph: OtoGlyph? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp),
    height: Dp = when (style) {
        OtoButtonStyle.Quiet -> 48.dp
        OtoButtonStyle.Outlined -> 52.dp
        else -> 56.dp
    },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(if (style == OtoButtonStyle.Stamp) 6.dp else 4.dp)
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.985f else 1f,
        label = "oto-button-scale",
    )

    val fill = when (style) {
        OtoButtonStyle.Stamp -> BrandDeep
        OtoButtonStyle.Danger -> StampRed
        OtoButtonStyle.Primary -> Ink
        OtoButtonStyle.Outlined, OtoButtonStyle.Quiet -> Paper
    }
    val content = when (style) {
        OtoButtonStyle.Stamp, OtoButtonStyle.Danger, OtoButtonStyle.Primary -> Paper
        OtoButtonStyle.Outlined -> Ink
        OtoButtonStyle.Quiet -> Ink
    }
    val border = when (style) {
        OtoButtonStyle.Stamp, OtoButtonStyle.Danger, OtoButtonStyle.Primary -> null
        OtoButtonStyle.Outlined -> Ink
        OtoButtonStyle.Quiet -> Hairline
    }

    val disabledFill = when (style) {
        OtoButtonStyle.Outlined, OtoButtonStyle.Quiet -> Paper
        else -> HairlineSoft
    }
    val disabledContent = InkMuted.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .widthIn(min = 104.dp)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (enabled) fill else disabledFill, shape)
            .then(
                if (border != null && enabled) {
                    Modifier.border(1.5.dp, border, shape)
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
                    modifier = Modifier.size(18.dp),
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

/**
 * A compact text action ("Atur", "Muat ulang") that still owns a 48dp target.
 * Used where a full button would out-shout the coupon it belongs to.
 */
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
            .clip(RoundedCornerShape(4.dp))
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
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OtoType.Button,
            color = if (enabled) color else InkMuted.copy(alpha = 0.6f),
        )
    }
}

/** 48dp+ square icon action, used for steppers, header tabs, and list actions. */
@Composable
fun OtoIconButton(
    glyph: OtoGlyph,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = Ink,
    background: Color = Paper,
    border: Color? = Hairline,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background, shape)
            .then(
                if (border != null) Modifier.border(1.5.dp, border, shape) else Modifier,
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
            modifier = Modifier.size(size * 0.46f),
            tint = if (enabled) tint else InkMuted.copy(alpha = 0.5f),
            strokeWidth = 2.2.dp,
        )
    }
}

/**
 * Full-width outlined strip button for secondary navigation/creation actions
 * ("Semua layanan", "Buat entri baru").
 */
@Composable
fun OtoActionStripButton(
    label: String,
    glyph: OtoGlyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(Paper, shape)
            .border(1.dp, Hairline, shape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = glyph,
            modifier = Modifier.size(16.dp),
            tint = BrandDeep,
            strokeWidth = 2.2.dp,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = OtoType.Button.copy(fontSize = 14.sp),
            color = BrandDeep,
        )
    }
}
