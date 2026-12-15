plugins {
    // Bumps the built-in Kotlin version used by AGP (KGP 2.2.10 is too old to
    // read Compose 1.13 / kotlinx 1.13 metadata, which is Kotlin 2.4).
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
}
