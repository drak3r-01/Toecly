package com.toecly.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.toecly.ui.designsystem.LocalAttention
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyMotion
import kotlinx.coroutines.delay

private const val SPROUT_STEP_MILLIS = 45L

/**
 * Grows into place when it first appears, from [x] and [y] away. The items of a screen follow one
 * another in [order]. It takes its room at once: nothing around it moves.
 */
@Composable
fun Modifier.sprout(order: Int = 0, x: Dp = 0.dp, y: Dp = 30.dp, scale: Float = 0.92f): Modifier {
    if (!LocalIsLively.current) return this
    val grown = remember { Animatable(0f) }
    val attention = LocalAttention.current
    LaunchedEffect(Unit) {
        attention.awaitCurtain()
        delay(order * SPROUT_STEP_MILLIS)
        grown.animateTo(1f, ToeclyMotion.sprout())
    }
    return graphicsLayer {
        val left = 1f - grown.value
        alpha = (grown.value * 1.6f).coerceIn(0f, 1f)
        translationX = x.toPx() * left
        translationY = y.toPx() * left
        scaleX = 1f - (1f - scale) * left
        scaleY = scaleX
        transformOrigin = TransformOrigin(0.5f, 1f)
    }
}

/** Pops up from nothing when it first appears: an icon, a badge. */
@Composable
fun Modifier.popUp(delayMillis: Long = 0): Modifier {
    if (!LocalIsLively.current) return this
    val size = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis)
        size.animateTo(1f, ToeclyMotion.bounce())
    }
    return graphicsLayer {
        scaleX = size.value.coerceAtLeast(0f)
        scaleY = scaleX
    }
}

/** Swells for a moment each time [key] changes. */
@Composable
fun Modifier.bounceOn(key: Any?, strength: Float = 7f): Modifier {
    if (!LocalIsLively.current) return this
    val size = remember { Animatable(1f) }
    val seen = remember { arrayOf(key) }
    LaunchedEffect(key) {
        if (seen[0] == key) return@LaunchedEffect
        seen[0] = key
        size.animateTo(1f, ToeclyMotion.bounce(), initialVelocity = strength)
    }
    return graphicsLayer {
        scaleX = size.value
        scaleY = size.value
    }
}

internal const val SCREEN_CHANGE_MILLIS = 260L

/**
 * What to show for [target]: it goes there from the value last seen on this screen, even if the
 * screen was left meanwhile. Coming back from a session, the user sees what it changed.
 *
 * @param first where it starts the very first time.
 */
@Composable
fun rememberGain(target: Float, first: Float = 0f, onArrived: suspend () -> Unit = {}): State<Float> {
    var seen by rememberSaveable { mutableFloatStateOf(first) }
    val shown = remember { Animatable(seen) }
    val isLively = LocalIsLively.current
    val arrived by rememberUpdatedState(onArrived)
    val attention = LocalAttention.current
    LaunchedEffect(target, isLively) {
        if (!isLively) shown.snapTo(target)
        if (shown.value != target) {
            attention.awaitCurtain()
            delay(SCREEN_CHANGE_MILLIS)
            seen = target
            shown.animateTo(target, ToeclyMotion.gain())
            arrived()
        }
    }
    return shown.asState()
}
