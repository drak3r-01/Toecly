package com.toecly.ui.app

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.vector.ImageVector
import com.toecly.core.session.SessionPlan
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.strings.Strings

/** A full screen of the app. */
sealed interface Route {
    /** The five tabs. */
    data object Main : Route
    data class Quiz(val plan: SessionPlan, val resume: Boolean = false) : Route
    data class Exam(val resume: Boolean) : Route
    data object Words : Route
    data object Achievements : Route
}

enum class Tab(val icon: ImageVector, val label: (Strings) -> String) {
    Home(ToeclyIcons.Home, Strings::home),
    Practice(ToeclyIcons.Practice, Strings::practice),
    Exam(ToeclyIcons.Timer, Strings::exam),
    Review(ToeclyIcons.Review, Strings::review),
    Settings(ToeclyIcons.Settings, Strings::settings),
}

/** Screens opened one over the other, the visible one last. */
class Navigator {
    val backStack = mutableStateListOf<Route>(Route.Main)

    fun open(route: Route) {
        // A double tap must not open the same screen twice.
        if (backStack.last() != route) backStack += route
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
