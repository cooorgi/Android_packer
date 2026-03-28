// protection-build: Gradle plugin + build-time task chain
plugins {
    `java-gradle-plugin`
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // AGP as compileOnly — consumers supply the real version
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)

    implementation(project(":protection-common"))
    implementation(libs.gson)
    implementation(libs.bcprov)
    implementation(libs.dexlib2)

    testImplementation(libs.junit5.api)
    testRuntimeOnly(libs.junit5.engine)
}

gradlePlugin {
    plugins {
        create("protectionBuild") {
            id = "com.cooorgi.protection.build"
            implementationClass = "com.cooorgi.protection.build.ProtectionBuildPlugin"
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
