// protection-native: JNI bridge + C stub for .so DEX carrier (T22)
// Status: PoC placeholder — CMake build wired but C implementation is stub.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.cooorgi.protection.native"
    compileSdk = 34
    defaultConfig {
        minSdk = 24
        externalNativeBuild {
            cmake { cppFlags += "-std=c++17" }
        }
    }
    externalNativeBuild {
        cmake { path = file("CMakeLists.txt") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(project(":protection-common"))
}
