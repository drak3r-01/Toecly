package com.toecly.ui.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** Every animation of the app. All of them end: never use an infinite transition. */
object ToeclyMotion {
    /** Skin change after an answer or in the settings. */
    fun <T> skin(): FiniteAnimationSpec<T> = tween(durationMillis = 280)

    /** A new skin spreading over the whole chameleon. */
    fun <T> wave(): FiniteAnimationSpec<T> = tween(durationMillis = 480)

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

    /** Tongue shooting at an answer: too fast to bounce. */
    fun <T> strike(): FiniteAnimationSpec<T> = tween(durationMillis = 120)

    /** A joint of the chameleon going back in place. */
    fun <T> settle(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.6f, stiffness = 320f)

    /** Anything that jumps when it changes: an icon, a number, a check mark. */
    fun <T> bounce(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.4f, stiffness = 500f)

    /** A card, an answer or a dialog growing on screen. */
    fun <T> sprout(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.68f, stiffness = 380f)

    /** A score, a bar or the chameleon going from an old result to a new one. */
    const val GAIN_MILLIS = 900
    fun <T> gain(): FiniteAnimationSpec<T> = tween(GAIN_MILLIS, easing = FastOutSlowInEasing)

    /** The two edges of the leaf behind a selected option: the first one leaves early, so the leaf stretches. */
    fun <T> leadingEdge(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.75f, stiffness = 900f)
    fun <T> trailingEdge(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 260f)
}
