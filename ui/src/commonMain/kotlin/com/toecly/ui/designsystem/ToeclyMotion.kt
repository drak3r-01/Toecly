package com.toecly.ui.designsystem

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** Every animation of the app. All of them end: never use an infinite transition. */
object ToeclyMotion {
    /** Skin change after an answer or in the settings. */
    fun <T> skin(): FiniteAnimationSpec<T> = tween(durationMillis = 280)

    /** Pupil following the answer being touched. */
    fun <T> gaze(): FiniteAnimationSpec<T> = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)

    /** Tongue shooting out, with a small overshoot. */
    fun <T> tongue(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.55f, stiffness = 900f)

    /** Chameleon walking along the branch, progress bars filling. */
    fun <T> walk(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 180f)

    /** Button pressed: scale to 0.97 and back. */
    fun <T> press(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.6f, stiffness = 1_200f)

    /** Correction panel and screens coming in. */
    fun <T> enter(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.85f, stiffness = 420f)
}
