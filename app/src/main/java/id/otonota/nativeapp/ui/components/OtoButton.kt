package id.otonota.nativeapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.ui.theme.GreenAction
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.Outline
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface

/** Button roles from DESIGN.md. Fill, border and radius differ per role. */
enum class OtoButtonStyle {
    /** Charcoal fill, white text: single-action confirmations. */
    Primary,

    /** Confirmation Green: the print action and nothing else. */
    Print,

    /** White fill with a structural border: secondary actions. */
    Outlined,

    /** Low-opacity white on the success screen. */
    Ghost,
}

/**
 * Heavy, tactile button. Every press fires a light haptic tick and a small scale
 * depression — the register-key feel the shop counter expects.
 */
@Composable
fun OtoButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OtoButtonStyle = OtoButtonStyle.Primary,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    height: Dp = when (style) {
        OtoButtonStyle.Outlined -> 58.dp
        else -> 64.dp
    },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        label = "oto-button-scale",
    )

    val container = when (style) {
        OtoButtonStyle.Primary -> Ink
        OtoButtonStyle.Print -> GreenAction
        OtoButtonStyle.Outlined -> Surface
        OtoButtonStyle.Ghost -> Color.White.copy(alpha = 0.20f)
    }
    val content = when (style) {
        OtoButtonStyle.Outlined -> Ink
        else -> Color.White
    }
    val effectiveContainer = if (enabled) container else container.copy(alpha = 0.38f)
    val effectiveContent = if (enabled) content else content.copy(alpha = 0.65f)

    Box(
        modifier = modifier
            .widthIn(min = 120.dp)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(effectiveContainer, shape)
            .then(
                if (style == OtoButtonStyle.Outlined) {
                    Modifier.border(1.7.dp, Outline, shape)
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
        Text(
            text = label,
            style = OtoType.Button,
            color = effectiveContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
