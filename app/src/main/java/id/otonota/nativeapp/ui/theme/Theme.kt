package id.otonota.nativeapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// No dynamicColorScheme on purpose: the coupon stock is a fixed visual anchor
// for the cashier, so wallpaper-based colours are never used.
private val OtoNotaColors = lightColorScheme(
    primary = BrandDeep,
    onPrimary = Paper,
    primaryContainer = BrandWash,
    onPrimaryContainer = BrandDeep,
    secondary = Carbon,
    onSecondary = Paper,
    secondaryContainer = CarbonCopy,
    onSecondaryContainer = Carbon,
    tertiary = Brand,
    onTertiary = Ink,
    tertiaryContainer = BrandWash,
    onTertiaryContainer = BrandDeep,
    background = Ground,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = HairlineSoft,
    onSurfaceVariant = InkMuted,
    outline = Hairline,
    outlineVariant = HairlineSoft,
    error = StampRed,
    onError = Paper,
    errorContainer = StampRedWash,
    onErrorContainer = StampRedDeep,
)

// Coupon stock is crisp. Corners stay at ticket-square: 4dp for stock, 6dp for
// a dialog, never the 20–24dp rounding the previous system used.
val OtoNotaShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(6.dp),
)

@Composable
fun OtoNotaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OtoNotaColors,
        typography = OtoNotaTypography,
        shapes = OtoNotaShapes,
        content = content,
    )
}

/**
 * Shared soft surface shadow used in place of box borders across coupons,
 * cards, bars, and elevated controls.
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
        spotColor = Ink.copy(alpha = 0.16f),
    )
} else {
    this
}
