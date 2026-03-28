// protection-backend: Optional Ktor-based policy/integrity service skeleton (T16)
// Status: Post-MVP enhancement placeholder.
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application {
    mainClass.set("com.cooorgi.protection.backend.BackendMainKt")
}

dependencies {
    implementation(project(":protection-common"))
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.json)
    implementation(libs.logback)

    testImplementation(libs.junit5.api)
    testRuntimeOnly(libs.junit5.engine)
    testImplementation(libs.ktor.server.test.host)
}

tasks.withType<Test> { useJUnitPlatform() }
