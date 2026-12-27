package com.toecly.ui.platform

import androidx.compose.runtime.staticCompositionLocalOf

/** What the screens need from the system. Android and Windows each provide their own. */
interface Platform {
    val versionName: String

    /** A computer: keyboard shortcuts are shown, vibrations are not offered. */
    val hasKeyboard: Boolean

    /** False when the user turned animations off in the system. */
    val hasAnimations: Boolean get() = true

    /** Null when the system cannot show a daily reminder. */
    val reminders: ReminderScheduler?

    fun playAnswerSound(right: Boolean)

    /** Picks light or dark system bar icons, for what is drawn behind each bar. */
    fun setSystemBars(darkBehindStatusBar: Boolean, darkBehindNavigationBar: Boolean) {}
}

interface ReminderScheduler {
    /** Asks for the right to show notifications if needed, then tells whether it is granted. */
    suspend fun requestPermission(): Boolean

    /** Applies the reminder saved in the settings: sets the next alarm, or cancels it. */
    fun reschedule()
}

val LocalPlatform = staticCompositionLocalOf<Platform> { error("LocalPlatform is missing") }
