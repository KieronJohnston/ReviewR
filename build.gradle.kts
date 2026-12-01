// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // KSP
    alias(libs.plugins.ksp) apply false
    // Kotlin Serialization
    alias(libs.plugins.kotlin.serialization) apply false
}