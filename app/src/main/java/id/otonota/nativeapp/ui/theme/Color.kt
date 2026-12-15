package id.otonota.nativeapp.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Orange palette (docs/prototypes/brand-orange-preview.html).
// White header & stock on cool grey ground, BrandDeep (#98420C) for the main
// commitment action and numbered tabs, Brand (#F08131) for the brand mark,
// Carbon (#403B48) on CarbonCopy (#E1DFE6) for printed figures and receipt copy,
// and Danger (#A72C2C) strictly for destructive actions and missing-printer warnings.
val Brand = Color(0xFFF08131)
val BrandDeep = Color(0xFF98420C)
val BrandWash = Color(0xFFFFF0E3)

val Support = Color(0xFFA9AAAE)
val SupportWash = Color(0xFFE8E9EB)

val StampRed = Color(0xFFA72C2C)
val StampRedWash = Color(0xFFFCEAE8)
val StampRedDeep = Color(0xFFA72C2C)

val Carbon = Color(0xFF403B48)
val CarbonCopy = Color(0xFFE1DFE6)
val CarbonCopyEdge = Support

val Ink = Color(0xFF24262B)
val InkMuted = Color(0xFF555961)
val InkHint = Color(0xFF555961)

val Paper = Color(0xFFFFFFFF)
val Ground = Color(0xFFEDEEF0)
val Hairline = Color(0xFFB9BBC0)
val HairlineSoft = SupportWash

/** Only ever the "siap" dot in the printer status line. */
val ReadyGreen = Color(0xFF2F6B4F)
