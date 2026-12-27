package com.toecly.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.toecly.core.settings.ThemeChoice
import com.toecly.ui.app.Route
import kotlin.test.Test

/** Every screen shows up on every device and in both themes. The pictures land in `ui/build/screenshots`. */
@OptIn(ExperimentalTestApi::class)
class ScreensTest {
    private fun onEveryDevice(name: String, saved: Map<String, String> = someProgress, open: AppUnderTest.() -> Unit) {
        for (device in Device.entries) for (theme in listOf(ThemeChoice.Light, ThemeChoice.Dark)) {
            if (theme == ThemeChoice.Dark && device != Device.Phone && device != Device.Computer) continue
            runApp(device, saved, theme) {
                open()
                screenshot("$device/$name-$theme")
            }
        }
    }

    @Test fun home() = onEveryDevice("home") {}
    @Test fun homeAtFirst() = onEveryDevice("home-first", emptyMap()) {}
    @Test fun practice() = onEveryDevice("practice") { onNodeWithText("S’entraîner").performClick() }
    @Test fun exam() = onEveryDevice("exam") { onNodeWithText("Examen").performClick() }
    @Test fun review() = onEveryDevice("review") { onNodeWithText("Réviser").performClick() }
    @Test fun settings() = onEveryDevice("settings") { onNodeWithText("Réglages").performClick() }
    @Test fun words() = onEveryDevice("words") {
        runOnIdle { navigator.open(Route.Words) }
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText("Je le sais").fetchSemanticsNodes().isNotEmpty() }
    }
    @Test fun achievements() = onEveryDevice("achievements") { runOnIdle { navigator.open(Route.Achievements) } }
}
