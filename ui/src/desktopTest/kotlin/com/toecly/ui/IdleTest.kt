package com.toecly.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.SessionPlan
import com.toecly.ui.app.Route
import com.toecly.ui.app.Tab
import com.toecly.ui.designsystem.AWAKE_MILLIS
import com.toecly.ui.strings.FrenchStrings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The app lives for a while by itself, then must draw nothing: endless animations once made computers run hot. */
@OptIn(ExperimentalTestApi::class)
class IdleTest {
    private fun assertStops(open: AppUnderTest.() -> Unit) = runApp(Device.Computer, someProgress, playOpening = true) {
        core.settings.update { it.copy(practiceTimer = false) }
        mainClock.advanceTimeBy(100)
        assertTrue(wantsFrame(), "the opening animation is not seen")
        mainClock.advanceTimeBy(2_000)
        open()
        mainClock.advanceTimeBy(AWAKE_MILLIS + 12_000)
        assertFalse(wantsFrame())
    }

    @Test fun tabs() = Tab.entries.forEach { tab -> assertStops { onNodeWithText(tab.label(FrenchStrings)).performClick() } }
    @Test fun words() = assertStops { runOnIdle { navigator.open(Route.Words) } }
    @Test fun achievements() = assertStops { runOnIdle { navigator.open(Route.Achievements) } }
    @Test fun question() = assertStops { runOnIdle { navigator.open(Route.Quiz(SessionPlan.Practice(setOf(ToeicPart.Part5), 5))) } }

    @Test fun animationsOff() = runApp(saved = someProgress, playOpening = true) {
        core.settings.update { it.copy(animations = false) }
        mainClock.advanceTimeBy(3_000) // the opening had started
        onNodeWithText(Tab.Exam.label(FrenchStrings)).performClick()
        mainClock.advanceTimeBy(1_500)
        assertFalse(wantsFrame())
    }
}
