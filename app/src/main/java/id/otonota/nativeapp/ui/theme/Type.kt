package id.otonota.nativeapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Deliberately larger and heavier than Material defaults: the app is used by an
// older cashier in a bright workshop. The Weight Floor Rule (DESIGN.md) forbids
// anything lighter than w600, and body text never drops below 17sp.
val OtoNotaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.5.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.5.sp,
    ),
)

/**
 * Named text roles from DESIGN.md. Screens pick a role instead of hand-tuning
 * size and weight, so the hierarchy stays consistent across the app.
 */
object OtoType {
    /** Giant totals: bottom bar and success screen. */
    val Display = TextStyle(
        fontSize = 32.sp,
        lineHeight = 35.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp,
    )

    /** Full-attention confirmation labels, uppercase. */
    val Headline = TextStyle(
        fontSize = 28.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.5.sp,
    )

    /** App bar title, dialog titles, section headers. */
    val Title = TextStyle(
        fontSize = 22.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.2).sp,
    )

    /** Cart line names, service tile names, input text. */
    val Body = TextStyle(
        fontSize = 17.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Bold,
    )

    /** Uppercase section labels and status pill text. */
    val Label = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.5.sp,
    )

    /** The only role allowed below 15sp: timestamps, counts, helper hints. */
    val Caption = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
    )

    /** Button copy: uppercase, heavy, tracked. */
    val Button = TextStyle(
        fontSize = 20.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.5.sp,
    )
}
