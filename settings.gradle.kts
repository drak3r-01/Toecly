pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Toecly"

include(":core") // business rules, pure Kotlin, no UI
include(":ui") // every screen, shared by Android and Windows (Compose Multiplatform)
include(":androidApp") // Android entry point: activity, reminders, storage
include(":desktopApp") // Windows entry point: window, storage, packaging
