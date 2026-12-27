package com.toecly.ui.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

/** False when animations are turned off, in the app or in the system: nothing moves without a reason. */
val LocalIsLively = staticCompositionLocalOf { true }

/** What the chameleons notice: where the finger or the mouse is, and whether someone is still there. */
@Stable
class Attention {
    /** In the window. Null a moment after the last move. */
    var pointer: Offset? by mutableStateOf(null)
        internal set

    /** False once nobody has touched anything for a while. Nothing may be drawn from then on. */
    var isAwake: Boolean by mutableStateOf(true)
        internal set

    internal var signs by mutableIntStateOf(0)

    /** False while the opening animation hides the first screen, whose own entrance waits for it. */
    var isCurtainUp: Boolean by mutableStateOf(true)

    suspend fun awaitCurtain() {
        snapshotFlow { isCurtainUp }.first { it }
    }
}

val LocalAttention = compositionLocalOf { Attention() }

private const val FORGET_POINTER_MILLIS = 2_500L

/** How long the app keeps moving by itself. Kept short: endless animations once made computers run hot. */
internal const val AWAKE_MILLIS = 20_000L

/** Feeds [attention] with all that happens in the app, without taking anything from the controls. */
@Composable
fun Modifier.watchedBy(attention: Attention): Modifier {
    LaunchedEffect(attention) {
        snapshotFlow { attention.signs }.collectLatest {
            attention.isAwake = true
            delay(FORGET_POINTER_MILLIS)
            attention.pointer = null
            delay(AWAKE_MILLIS - FORGET_POINTER_MILLIS)
            attention.isAwake = false
        }
    }
    return onPreviewKeyEvent {
        attention.signs++
        false
    }.pointerInput(attention) {
        awaitPointerEventScope {
            while (true) {
                attention.pointer = awaitPointerEvent(PointerEventPass.Initial).changes.first().position
                attention.signs++
            }
        }
    }
}

/** Follows the pointer with the eye, looks towards [gaze] otherwise. */
@Composable
private fun EyeLife(pose: ChameleonPose, gaze: Offset, place: CanvasPlace) {
    val attention = LocalAttention.current
    LaunchedEffect(pose, gaze) {
        snapshotFlow { attention.pointer }.collectLatest { pointer ->
            val way = pointer?.let(place::toCanvas)?.minus(CHAMELEON_EYE)
            // The nearer the pointer, the smaller the move of the pupil.
            val target = if (way == null) gaze else way * (MAX_GAZE / way.getDistance().coerceAtLeast(120f))
            pose.look.animateTo(target, ToeclyMotion.gaze())
        }
    }
}

/**
 * What a chameleon does by itself: small gestures one after the other while someone is there, then it
 * falls asleep and stops moving. Between two gestures no frame is drawn.
 */
@Composable
internal fun ChameleonLife(pose: ChameleonPose, mood: ChameleonMood, gaze: Offset, canSleep: Boolean, canUseTongue: Boolean, place: CanvasPlace) {
    EyeLife(pose, gaze, place)
    val isAwake = LocalAttention.current.isAwake
    val tongueIsFree by rememberUpdatedState(canUseTongue)
    LaunchedEffect(pose, mood, isAwake) {
        when {
            mood == ChameleonMood.Asleep -> if (isAwake) live(firstPause = 300L) { pose.sleepOn() }
            isAwake -> {
                if (pose.lid.value > 0.5f) uninterrupted { pose.wakeUp() }
                live(firstPause = 1_500L) { pose.fidget(it, tongueIsFree) }
            }
            canSleep && mood == ChameleonMood.Calm -> uninterrupted { pose.fallAsleep() }
        }
    }
}

/** A head alone only blinks. */
@Composable
internal fun HeadLife(pose: ChameleonPose, place: CanvasPlace) {
    EyeLife(pose, ChameleonDefaults.GazeAhead, place)
    val isAwake = LocalAttention.current.isAwake
    LaunchedEffect(pose, isAwake) { if (isAwake) live(firstPause = 1_000L) { pose.blink(it.nextInt(1, 3)) } }
}

/** Repeats [gesture] with pauses, until the caller is cancelled. */
private suspend fun live(firstPause: Long, gesture: suspend (Random) -> Unit): Nothing {
    // Several chameleons on a screen must not move together.
    delay(firstPause + Random.nextLong(1_500))
    while (true) {
        uninterrupted { gesture(Random.Default) }
        delay(Random.nextLong(500, 1_900))
    }
}

/** Another gesture, such as an answer to a touch, may cut this one: life goes on afterwards. */
private suspend fun uninterrupted(gesture: suspend () -> Unit) {
    try {
        gesture()
    } catch (e: CancellationException) {
        currentCoroutineContext().ensureActive()
    }
}
