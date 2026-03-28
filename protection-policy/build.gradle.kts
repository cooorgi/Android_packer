plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    api(project(":protection-common"))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.kotlin.test)
}

tasks.withType<Test> { useJUnitPlatform() }
