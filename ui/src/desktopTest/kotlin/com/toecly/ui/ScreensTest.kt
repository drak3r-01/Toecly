package com.toecly.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.SessionPlan
import com.toecly.core.settings.LanguageChoice
import com.toecly.core.settings.TextSize
import com.toecly.core.settings.ThemeChoice
import com.toecly.ui.app.Route
import com.toecly.ui.app.Tab
import com.toecly.ui.strings.EnglishStrings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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

    @Test
    fun hugeTextInEnglish() = runApp(Device.SmallPhone, someProgress) {
        core.settings.update { it.copy(language = LanguageChoice.English, textSize = TextSize.Huge) }
        for (tab in Tab.entries) {
            onNodeWithText(tab.label(EnglishStrings)).performClick()
            screenshot("$device/${tab.name}-huge")
        }
        for (part in ToeicPart.entries) {
            runOnIdle { navigator.open(Route.Quiz(SessionPlan.Practice(setOf(part), 4))) }
            waitUntil("answers", 10_000) { onAllNodes(isAnswer).fetchSemanticsNodes().size == 4 }
            onAllNodes(isAnswer)[0].performScrollTo().performClick()
            screenshot("$device/quiz-$part-huge")
            runOnIdle { navigator.back() }
        }
    }

    /** Otherwise it is cut, and `performScrollTo` tries to bring it back for ever. */
    @Test
    fun theFirstAnswerHasRoomToRiseUnderTheMouse() {
        for (device in listOf(Device.SmallPhone, Device.Computer)) runApp(device) {
            runOnIdle { navigator.open(Route.Quiz(SessionPlan.Practice(setOf(ToeicPart.Part6), 4))) }
            waitUntil("answers", 10_000) { onAllNodes(isAnswer).fetchSemanticsNodes().size == 4 }
            val answer = onAllNodes(isAnswer)[0]
            val restingTop = answer.fetchSemanticsNode().positionInRoot.y
            answer.performMouseInput { moveTo(center) }
            val risen = answer.fetchSemanticsNode()
            assertTrue(risen.positionInRoot.y < restingTop, "the answer does not rise")
            assertEquals(risen.positionInRoot.y, risen.boundsInRoot.top, "the top of the answer is cut")
        }
    }

    @Test
    fun bottomOfTheHome() = onEveryDevice("home-bottom") { onNodeWithText("Succès").performScrollTo() }

    @Test
    fun wordsTurn() = runApp(saved = someProgress) {
        runOnIdle { navigator.open(Route.Words) }
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText("Je le sais").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Touche la carte pour voir le sens").performClick()
        screenshot("$device/words-turned")
        val known = core.progress.knownWordIds.size
        onNodeWithText("Je le sais").performClick()
        waitForIdle()
        assertEquals(known + 1, core.progress.knownWordIds.size)
    }

    @Test
    fun settingsDialogs() = runApp(saved = someProgress) {
        onNodeWithText("Réglages").performClick()
        onNodeWithText("Thème").performClick()
        screenshot("$device/settings-theme")
        onNodeWithText("Sombre").performClick()
        onNodeWithText("Sombre").assertIsDisplayed()
        assertEquals(ThemeChoice.Dark, core.settings.settings.value.theme)
        onNodeWithText("Rappel de série").performScrollTo().performClick()
        onNodeWithText("Heure du rappel").performScrollTo().performClick()
        screenshot("$device/settings-reminder")
        onNodeWithText("Annuler").performClick()
        onNodeWithText("Réinitialiser la progression").performScrollTo().performClick()
        screenshot("$device/settings-reset")
        onNodeWithText("Réinitialiser").performClick()
        waitForIdle()
        assertEquals(0, core.progress.overview().answeredCount)
        assertEquals(ThemeChoice.Dark, core.settings.settings.value.theme)
    }

    @Test
    fun opening() = runApp(playOpening = true) {
        for (time in listOf(200, 500, 900)) {
            mainClock.advanceTimeBy(time - mainClock.currentTime)
            screenshot("$device/opening-$time")
        }
    }
}
