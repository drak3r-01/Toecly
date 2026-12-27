package com.toecly.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import com.toecly.core.ToeclyCore
import com.toecly.core.content.FolderContentSource
import com.toecly.core.settings.LanguageChoice
import com.toecly.core.settings.ThemeChoice
import com.toecly.core.storage.InMemoryStore
import com.toecly.ui.app.Navigator
import com.toecly.ui.app.ToeclyApp
import com.toecly.ui.platform.Platform
import com.toecly.ui.platform.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.File
import javax.imageio.ImageIO
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** A screen to test on, in dp. */
enum class Device(val width: Int, val height: Int, val hasKeyboard: Boolean) {
    Phone(412, 915, false),
    SmallPhone(360, 640, false),
    PhoneOnItsSide(915, 412, false),
    Computer(1280, 800, true),
}

class FakePlatform(override val hasKeyboard: Boolean) : Platform {
    override val versionName = "2.0.0"
    override val reminders = if (hasKeyboard) null else object : ReminderScheduler {
        override suspend fun requestPermission() = true
        override fun reschedule() = Unit
    }
    val soundsPlayed = mutableListOf<Boolean>()
    override fun playAnswerSound(right: Boolean) {
        soundsPlayed += right
    }
}

/** The day is always the same, and time only passes with the clock of the test. */
@OptIn(ExperimentalCoroutinesApi::class)
private class TestClock(private val scheduler: TestCoroutineScheduler) : Clock {
    override fun now(): Instant = Instant.parse("2026-12-26T10:00:00Z") + scheduler.currentTime.milliseconds
}

@OptIn(ExperimentalTestApi::class)
class AppUnderTest(
    private val test: SkikoComposeUiTest,
    val device: Device,
    val core: ToeclyCore,
    val platform: FakePlatform,
    val navigator: Navigator,
) :
    ComposeUiTest by test {
    /** Something is still moving. With a stopped clock, pending frames are not reported. */
    fun wantsFrame(): Boolean {
        mainClock.autoAdvance = true
        return hasPendingWork().also { mainClock.autoAdvance = false }
    }

    /** Saves what is on screen in `ui/build/screenshots`. */
    fun screenshot(name: String) {
        waitForIdle()
        val file = File(System.getProperty("toecly.screenshots"), "$name.png").apply { parentFile.mkdirs() }
        ImageIO.write(test.captureToImage().toAwtImage(), "png", file)
    }
}

/** Runs the real app with the real questions, in French, on a store holding [saved]. */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
fun runApp(
    device: Device = Device.Phone,
    saved: Map<String, String> = emptyMap(),
    theme: ThemeChoice = ThemeChoice.Light,
    playOpening: Boolean = false,
    test: AppUnderTest.() -> Unit,
) {
    val dispatcher = UnconfinedTestDispatcher()
    val core = ToeclyCore(FolderContentSource(File(System.getProperty("toecly.assets"))), InMemoryStore(saved), TestClock(dispatcher.scheduler))
    core.settings.update { it.copy(theme = theme, language = LanguageChoice.French) }
    val platform = FakePlatform(device.hasKeyboard)
    val navigator = Navigator()
    Dispatchers.setMain(dispatcher)
    try {
        runSkikoComposeUiTest(Size(device.width * 2f, device.height * 2f), Density(2f)) {
            mainClock.autoAdvance = !playOpening // the test moves the clock itself to see the opening
            setContent { ToeclyApp(core, platform, playOpening, navigator) }
            AppUnderTest(this, device, core, platform, navigator).test()
        }
    } finally {
        Dispatchers.resetMain()
    }
}
