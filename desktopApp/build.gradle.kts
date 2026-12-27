plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    compilerOptions.jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(libs.versions.jvmTarget.get())
}
java {
    targetCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.coroutines.swing)
    implementation(libs.serialization.json)
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }

/** Question lots, word cards and sounds, shipped as plain files next to the program. */
val appResources = tasks.register<Sync>("appResources") {
    from(rootDir.resolve("assets")) {
        into("common/assets")
        exclude("**/README.md", "**/sample*.json")
        includeEmptyDirs = false
    }
    into(layout.buildDirectory.dir("appResources"))
}
tasks.matching { it.name == "prepareAppResources" }.configureEach { dependsOn(appResources) }

compose.desktop.application {
    mainClass = "com.toecly.desktop.MainKt"
    jvmArgs += listOf(
        "-Xmx512m",
        "-XX:+UseSerialGC", // the smallest memory use for a small heap
        "-Dskiko.gpu.priority=integrated", // a quiz does not need the power-hungry graphics card
    )

    nativeDistributions {
        packageName = "toecly" // toecly.exe, as before
        packageVersion = providers.gradleProperty("toecly.version").get()
        vendor = "Toecly"
        description = "Toecly"
        appResourcesRootDir = layout.dir(appResources.map { it.destinationDir })
        windows.iconFile = file("icons/toecly.ico")
    }

    buildTypes.release.proguard {
        version = "7.10.0"
        configurationFiles.from("proguard.pro")
    }
}
