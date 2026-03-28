// qa-lab: functional tests, smoke tests, and test matrix runner
// Does NOT depend on Android runtime — pure JVM test harness.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":protection-common"))
    testImplementation(project(":protection-policy"))
    testImplementation(libs.junit5.api)
    testRuntimeOnly(libs.junit5.engine)
}

tasks.withType<Test> { useJUnitPlatform() }
