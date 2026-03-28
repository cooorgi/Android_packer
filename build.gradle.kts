// Root build file — module-level build files are in each subproject.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
}

// Shared version constants used across modules
extension<ExtraPropertiesExtension>("extra") {
    set("compileSdk", 34)
    set("minSdk", 24)
    set("targetSdk", 34)
}
