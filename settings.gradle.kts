pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AndroidPacker"

include(":protection-common")
include(":protection-build")
include(":protection-runtime")
include(":protection-loader")
include(":protection-native")
include(":protection-policy")
include(":protection-backend")
include(":sample-app")
include(":qa-lab")
