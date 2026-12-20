package id.otonota.nativeapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.domain.DisplayScale

val LocalDisplayScale = staticCompositionLocalOf { DisplayScale.STANDARD }

private val OtoNotaColors = lightColorScheme(
    primary = Brand,
    onPrimary = Ink,
    primaryContainer = BrandWash,
    onPrimaryContainer = BrandDeep,
    secondary = Ink,
    onSecondary = Paper,
    secondaryContainer = SupportWash,
    onSecondaryContainer = Ink,
    tertiary = BrandDeep,
    onTertiary = Paper,
    tertiaryContainer = BrandWash,
    onTertiaryContainer = BrandDeep,
    background = Ground,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = SupportWash,
    onSurfaceVariant = InkMuted,
    outline = Hairline,
    outlineVariant = HairlineSoft,
    error = StampRed,
    onError = Paper,
    errorContainer = StampRedWash,
    onErrorContainer = StampRedDeep,
)

val OtoNotaShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun OtoNotaTheme(
    displayScale: DisplayScale = DisplayScale.STANDARD,
    content: @Composable () -> Unit,
) {
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density * displayScale.uiScale,
        fontScale = currentDensity.fontScale * displayScale.textScale,
    )
    CompositionLocalProvider(
        LocalDisplayScale provides displayScale,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = OtoNotaColors,
            typography = OtoNotaTypography,
            shapes = OtoNotaShapes,
            content = content,
        )
    }
}

/**
 * Shared soft directional shadow for floating pills, cards, and active selections.
 */
fun Modifier.otoShadow(
    shape: Shape = RectangleShape,
    elevation: Dp = 2.dp,
): Modifier = if (elevation > 0.dp) {
    shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = Ink.copy(alpha = 0.08f),
        spotColor = Ink.copy(alpha = 0.14f),
    )
} else {
    this
}
