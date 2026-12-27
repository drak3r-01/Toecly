import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "com.toecly.ui"
        compileSdk {
            version = release(libs.versions.androidCompileSdk.get().toInt()) { minorApiLevel = libs.versions.androidCompileSdkMinor.get().toInt() }
        }
        minSdk = libs.versions.androidMinSdk.get().toInt()
        compilerOptions.jvmTarget = JvmTarget.fromTarget(libs.versions.jvmTarget.get())
        androidResources.enable = true // the fonts
    }
    jvm("desktop") {
        compilerOptions.jvmTarget = JvmTarget.fromTarget(libs.versions.jvmTarget.get())
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core"))
            api(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.resources)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.viewmodel.navigation3)
            implementation(libs.navigation3.ui)
        }
        val desktopTest = getByName("desktopTest")
        desktopTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
            implementation(libs.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.toecly.ui.resources"
}

val assets = rootDir.resolve("assets")
val screenshots = layout.buildDirectory.dir("screenshots")

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging.exceptionFormat = TestExceptionFormat.FULL
    maxParallelForks = Runtime.getRuntime().availableProcessors()
    inputs.dir(assets)
    outputs.dir(screenshots)
    systemProperty("toecly.assets", assets.path)
    systemProperty("toecly.screenshots", screenshots.get().asFile.path)
}
