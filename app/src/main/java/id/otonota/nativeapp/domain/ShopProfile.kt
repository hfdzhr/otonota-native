package id.otonota.nativeapp.domain

/**
 * The shop identity, transfer details, and display scale preference.
 */
data class ShopProfile(
    val shopName: String,
    val shopAddress: String = "",
    val bankName: String = "",
    val bankAccount: String = "",
    val bankHolder: String = "",
    val displayScale: DisplayScale = DisplayScale.STANDARD,
)
