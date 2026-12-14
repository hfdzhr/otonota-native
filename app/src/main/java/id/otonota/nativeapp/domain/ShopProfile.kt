package id.otonota.nativeapp.domain

/**
 * The shop identity printed at the top of every receipt.
 *
 * Synced to the `settings/shop_profile` document so the native and Flutter
 * apps print the same name (ADR-0003). There is one shop per device: no shop
 * switcher, no accounts.
 */
data class ShopProfile(
    val shopName: String,
)
