package id.otonota.nativeapp.domain

/**
 * Display density and text size presets so both younger operators (compact)
 * and older mechanics 50+ (large / extra large) can read comfortably.
 */
enum class DisplayScale(
    val uiScale: Float,
    val textScale: Float,
) {
    COMPACT(uiScale = 0.90f, textScale = 0.88f),
    STANDARD(uiScale = 1.00f, textScale = 1.00f),
    LARGE(uiScale = 1.08f, textScale = 1.14f),
    EXTRA_LARGE(uiScale = 1.16f, textScale = 1.28f),
}
