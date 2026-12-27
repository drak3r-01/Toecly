import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Release signing: read from key.properties at the root (see README). Without it, the debug key is used.
val signing = Properties().apply {
    val file = rootProject.file("key.properties")
    if (file.exists()) file.inputStream().use(::load)
}
val hasReleaseKey = signing.containsKey("storeFile")

android {
    // The application id and MainActivity are those of the Flutter app (1.x): changing them would
    // lose the updates, the saved progress and the icons pinned on the home screen.
    namespace = "com.toecly.toecly"
    compileSdk {
        version = release(libs.versions.androidCompileSdk.get().toInt()) { minorApiLevel = libs.versions.androidCompileSdkMinor.get().toInt() }
    }

    defaultConfig {
        applicationId = "com.toecly.toecly"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        targetSdk = libs.versions.androidTargetSdk.get().toInt()
        versionName = providers.gradleProperty("toecly.version").get()
        versionCode = providers.gradleProperty("toecly.build").get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
    }

    buildFeatures.buildConfig = true // the version shown in the settings

    // Question lots, word cards and sounds, shared with Windows. Documentation and samples stay out.
    sourceSets.getByName("main").assets.directories += rootDir.resolve("assets").path
    androidResources.ignoreAssetsPatterns += listOf("!README.md", "!sample*")

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = rootProject.file(signing.getProperty("storeFile"))
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName(if (hasReleaseKey) "release" else "debug")
        }
    }
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core)
    implementation(libs.androidx.core.splashscreen)
    testImplementation(kotlin("test-junit"))
    androidTestImplementation(kotlin("test-junit"))
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
}
