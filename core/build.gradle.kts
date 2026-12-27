import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    // Android and Windows both run on the JVM, so one target serves them.
    jvm {
        compilerOptions.jvmTarget = JvmTarget.fromTarget(libs.versions.jvmTarget.get())
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.coroutines.core)
            api(libs.datetime)
            implementation(libs.serialization.json)
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
    }
}

val assets = rootDir.resolve("assets")

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging.exceptionFormat = TestExceptionFormat.FULL // names the wrong question
    // The tests read the bundled lots: a changed JSON file must run them again.
    inputs.dir(assets)
    systemProperty("toecly.assets", assets.path)
}

tasks.register<Test>("checkContent") {
    group = "verification"
    description = "Checks the question and word lots of assets/ only, after editing one."
    val jvmTest = tasks.named<Test>("jvmTest").get()
    testClassesDirs = jvmTest.testClassesDirs
    classpath = jvmTest.classpath
    filter.includeTestsMatching("*BundledContentTest")
}
