package id.otonota.nativeapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.R

/** Measurement voice: every figure that will be printed on the receipt. */
val Mono = FontFamily.Monospace

/** Human language in the interface; the receipt and measured values stay monospace. */
val InstrumentSans = FontFamily(
    Font(R.font.instrument_sans_regular, FontWeight.Normal),
    Font(R.font.instrument_sans_medium, FontWeight.Medium),
    Font(R.font.instrument_sans_semibold, FontWeight.SemiBold),
    Font(R.font.instrument_sans_bold, FontWeight.Bold),
)

// Two voices: Instrument Sans carries language, the system monospace carries
// numbers. Weight stays between Medium and Bold instead of shouting everywhere.
val OtoNotaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = Mono,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Mono,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium,
    ),
    bodyMedium = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
    ),
)

/**
 * Named roles. A screen picks a role instead of hand-tuning size and weight, so
 * the three coupons of the cashier flow stay in one hierarchy.
 */
object OtoType {
    /** Shop name in the header; the one place the identity is spoken. */
    val ShopName = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 19.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    )

    /** Screen titles on riwayat, pengaturan, and dialogs. */
    val ScreenTitle = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    )

    /** Item names, field values, prose. */
    val Body = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium,
    )

    /** Item names that carry a decision, and dialog body. */
    val BodyStrong = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    )

    /** Uppercase micro-label: coupon heads and field labels. */
    val Label = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
    )

    /** Timestamps, addresses, helper hints. */
    val Meta = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    )

    /** Timestamps and printed codes, in the measurement voice. */
    val MetaMono = TextStyle(
        fontFamily = Mono,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    )

    /** A plate number wherever it is read rather than typed. */
    val Plate = TextStyle(
        fontFamily = Mono,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
    )

    /** Button copy. Sentence case, tracked, never lighter than Bold. */
    val Button = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.3.sp,
    )

    /** The state stamp printed on a coupon. */
    val Stamp = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
    )

    /** Plate number input: monospace, because it is a printed field. */
    val Field = TextStyle(
        fontFamily = Mono,
        fontSize = 23.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
    )

    /** The receipt itself, drawn at the printer's 32-column measure. */
    val Receipt = TextStyle(
        fontFamily = Mono,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.2).sp,
    )

    /** Prices in the price board and totals in lists. */
    val Figure = TextStyle(
        fontFamily = Mono,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    )

    /** The amount that closes the transaction. */
    val Amount = TextStyle(
        fontFamily = Mono,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp,
    )

    /** The same amount on the success coupon. */
    val AmountLarge = TextStyle(
        fontFamily = Mono,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp,
    )
}
