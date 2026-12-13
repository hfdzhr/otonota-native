package id.otonota.nativeapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// No dynamicColorScheme on purpose: the brand palette is a fixed visual anchor
// for the cashier, so wallpaper-based colours are never used.
private val OtoNotaLightColors = lightColorScheme(
    primary = GreenAction,
    onPrimary = Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
    secondary = Amber,
    onSecondary = Color.White,
    secondaryContainer = AmberLight,
    onSecondaryContainer = AmberDark,
    background = Canvas,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = Outline,
    outlineVariant = OutlineSoft,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedLight,
    onErrorContainer = AlertRed,
)

@Composable
fun OtoNotaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OtoNotaLightColors,
        typography = OtoNotaTypography,
        content = content,
    )
}
