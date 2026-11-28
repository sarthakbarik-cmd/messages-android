buildscript {
    dependencies {
        // Use the same Kotlin version for AGP's built-in integration and Compose.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
}
