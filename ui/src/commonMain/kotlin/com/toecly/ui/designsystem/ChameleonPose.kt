package com.toecly.ui.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * The joints of a [Chameleon], in units of its 400 x 270 canvas. It stands still when all are at zero.
 * They are only read while drawing, so moving them recomposes nothing. Every gesture ends.
 */
@Stable
class ChameleonPose {
    /** 1 closes the eye. */
    internal val lid = Animatable(0f)

    /** Where the pupil is, from the center of the eye. */
    internal val look = Animatable(ChameleonDefaults.GazeAhead, Offset.VectorConverter)

    /** Added to [look] when it looks around by itself. */
    internal val wander = Animatable(Offset.Zero, Offset.VectorConverter)

    /** Positive unrolls the tail, negative rolls it tighter. */
    internal val unroll = Animatable(0f)

    /** Swings the tail, in degrees. */
    internal val swing = Animatable(0f)

    /** Tilts the head, in degrees. Positive looks down. */
    internal val nod = Animatable(0f)

    /** Height above the branch. */
    internal val lift = Animatable(0f)

    /** Positive stretches the body upwards, negative flattens it. */
    internal val stretch = Animatable(0f)

    /** Steps walked. The legs are straight at each whole number. */
    internal val stride = Animatable(0f)

    /** 0 = hidden, 1 = at [tongueTarget]. */
    internal val tongue = Animatable(0f)
    internal var tongueTarget by mutableStateOf(ChameleonDefaults.TongueAhead)
    internal var hasCatch by mutableStateOf(false)

    /** Progress of a "z" leaving the head of a sleeping chameleon. */
    internal val dream = Animatable(0f)

    /** One gesture at a time: a new one interrupts the one before. */
    private val gestures = MutatorMutex()

    /** @param isAsleep the closed eye, the low head and the rolled tail are left as they are. */
    private suspend fun gesture(isAsleep: Boolean = false, block: suspend CoroutineScope.() -> Unit) = gestures.mutate {
        coroutineScope {
            // What an interrupted gesture left halfway goes back in place, unless this one moves it.
            val joints = listOf(lift, stretch, swing, tongue) + if (isAsleep) emptyList() else listOf(lid, nod, unroll)
            for (joint in joints) if (joint.value != 0f) launch(start = CoroutineStart.UNDISPATCHED) { joint.animateTo(0f, ToeclyMotion.settle()) }
            if (wander.value != Offset.Zero) launch(start = CoroutineStart.UNDISPATCHED) { wander.animateTo(Offset.Zero, ToeclyMotion.settle()) }
            stride.snapTo(0f)
            dream.snapTo(0f)
            hasCatch = false
            block()
        }
    }

    suspend fun settle() = gesture {}

    suspend fun blink(times: Int = 1) = repeat(times) {
        lid.animateTo(1f, tween(70))
        lid.animateTo(0f, tween(110))
    }

    /** A small gesture made while waiting. [canUseTongue] is false when the tongue is already out. */
    suspend fun fidget(random: Random, canUseTongue: Boolean) = gesture {
        launch { breathe() }
        when (random.nextInt(if (canUseTongue) 7 else 6)) {
            0, 1 -> blink(random.nextInt(1, 3))
            2 -> {
                launch { unroll.swingTo(0.2f, 520, 900) }
                swing.swingTo(-14f, 420, 700)
            }
            3 -> {
                val side = if (random.nextBoolean()) Offset(-18f, -4f) else Offset(-8f, -13f)
                launch { nod.swingTo(-6f, 260, 700) }
                wander.animateTo(side, tween(240, easing = FastOutSlowInEasing))
                wander.animateTo(side, tween(500))
                blink()
                wander.animateTo(Offset.Zero, tween(260, easing = FastOutSlowInEasing))
            }
            4 -> {
                launch { swing.swingTo(12f, 300, 500) }
                step(2, 700)
            }
            5 -> {
                launch { blink() }
                nod.swingTo(8f, 260, 460)
            }
            else -> flickTongue()
        }
    }

    private suspend fun breathe() {
        stretch.animateTo(0.032f, tween(700, easing = FastOutSlowInEasing))
        stretch.animateTo(0f, tween(900, easing = FastOutSlowInEasing))
    }

    private suspend fun flickTongue() {
        tongue.animateTo(1f, ToeclyMotion.strike())
        tongue.animateTo(0f, tween(150))
    }

    /** Walks [steps] steps in [millis], on the spot: whoever draws the chameleon moves it. */
    suspend fun walk(steps: Int, millis: Int) = gesture { step(steps, millis) }

    private suspend fun step(steps: Int, millis: Int) {
        stride.snapTo(0f)
        stride.animateTo(steps.toFloat(), tween(millis, easing = FastOutSlowInEasing))
        stride.snapTo(0f)
    }

    /** Jumps for joy, the tail unrolling in the air. */
    suspend fun hop(times: Int = 1, height: Float = 26f) = gesture { jump(times, height) }

    private suspend fun jump(times: Int, height: Float) = repeat(times) {
        stretch.animateTo(-0.07f, tween(70))
        coroutineScope {
            launch { unroll.swingTo(0.14f, 170, 330) }
            launch { stretch.animateTo(0.07f, tween(120)) }
            lift.animateTo(height, tween(150))
            lift.animateTo(0f, tween(150, easing = { it * it }))
        }
        stretch.animateTo(-0.06f, tween(60))
        stretch.animateTo(0f, ToeclyMotion.settle())
    }

    /** For a good result: hops, swings its tail and nods in rhythm. */
    suspend fun dance() = gesture {
        jump(2, 30f)
        repeat(3) { beat ->
            val side = if (beat % 2 == 0) 1f else -1f
            coroutineScope {
                launch { swing.swingTo(14f * side, 170, 190) }
                launch { stretch.swingTo(-0.05f, 170, 190) }
                nod.swingTo(-7f * side, 170, 190)
            }
        }
        jump(1, 36f)
    }

    /** The tongue shoots out to [target], sticks to it and brings a leaf back. */
    suspend fun catch(target: Offset) = gesture {
        tongue.snapTo(0f)
        tongueTarget = target
        nod.animateTo(-3f, tween(50))
        tongue.animateTo(1f, ToeclyMotion.strike())
        hasCatch = true
        launch { nod.animateTo(0f, ToeclyMotion.settle()) }
        tongue.animateTo(0f, tween(190, easing = FastOutSlowInEasing))
        hasCatch = false
        tongueTarget = ChameleonDefaults.TongueAhead
        jump(1, 24f)
    }

    /** Disappointed: the head and the tail drop, then come back up. */
    suspend fun droop() = gesture {
        launch { unroll.swingTo(-0.05f, 260, 900) }
        launch { stretch.swingTo(-0.05f, 220, 800) }
        nod.animateTo(9f, tween(220, easing = FastOutSlowInEasing))
        nod.animateTo(9f, tween(500))
        nod.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
    }

    /** What it does when it is touched. */
    suspend fun enjoy(random: Random) = gesture {
        when (random.nextInt(3)) {
            0 -> {
                launch { flickTongue() }
                jump(1, 30f)
            }
            1 -> {
                launch { nod.swingTo(-8f, 200, 700) }
                unroll.animateTo(0.3f, tween(360, easing = FastOutSlowInEasing))
                unroll.animateTo(0f, spring(0.35f, 180f))
            }
            else -> repeat(2) {
                launch { swing.swingTo(12f, 130, 130) }
                nod.swingTo(6f, 130, 130)
                launch { swing.swingTo(-12f, 130, 130) }
                nod.swingTo(-6f, 130, 130)
            }
        }
    }

    /** Closes its eye, rolls its tail and breathes a few more times before it stops moving. */
    suspend fun fallAsleep() = gesture(isAsleep = true) {
        launch { nod.animateTo(5f, tween(900, easing = FastOutSlowInEasing)) }
        launch { unroll.animateTo(-0.03f, tween(900, easing = FastOutSlowInEasing)) }
        lid.animateTo(1f, tween(700))
        repeat(3) { snooze() }
    }

    suspend fun sleepOn() = gesture(isAsleep = true) { snooze() }

    private suspend fun snooze() = coroutineScope {
        launch {
            dream.snapTo(0f)
            dream.animateTo(1f, tween(1_900, easing = LinearEasing))
            dream.snapTo(0f)
        }
        stretch.animateTo(0.03f, tween(1_100, easing = FastOutSlowInEasing))
        stretch.animateTo(0f, tween(1_100, easing = FastOutSlowInEasing))
    }

    /** Stretches, if it was asleep. */
    suspend fun wakeUp() {
        if (lid.value < 0.5f) return settle()
        gesture {
            launch { unroll.swingTo(0.12f, 200, 400) }
            stretch.swingTo(0.08f, 180, 300)
            blink()
        }
    }
}

/** Goes to [peak] and back to rest. */
private suspend fun Animatable<Float, *>.swingTo(peak: Float, millisOut: Int, millisBack: Int) {
    animateTo(peak, tween(millisOut, easing = FastOutSlowInEasing))
    animateTo(0f, tween(millisBack, easing = FastOutSlowInEasing))
}
