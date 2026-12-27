package com.toecly.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.toecly.core.settings.Settings
import com.toecly.ui.platform.LocalPlatform
import com.toecly.ui.platform.Platform

/** Vibration and sound given with an answer, when the settings allow them. */
class AnswerFeedback(private val settings: Settings, private val haptics: HapticFeedback, private val platform: Platform) {
    /** After a correction. */
    fun play(right: Boolean) {
        if (settings.haptics) haptics.performHapticFeedback(if (right) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
        if (settings.sounds) platform.playAnswerSound(right)
    }

    /** After a choice that is not corrected yet. */
    fun tick() {
        if (settings.haptics) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }
}

@Composable
fun rememberAnswerFeedback(settings: Settings): AnswerFeedback {
    val haptics = LocalHapticFeedback.current
    val platform = LocalPlatform.current
    return remember(settings, haptics, platform) { AnswerFeedback(settings, haptics, platform) }
}
