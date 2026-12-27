package com.toecly.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.smallLeafPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val leafColors = listOf(ChameleonSkin.Lime, ChameleonSkin.Green, ChameleonSkin.Pink, ChameleonSkin.Sun, ChameleonSkin.Violet).map { it.body }

/** One leaf of a celebration. What [x] and [y] mean depends on who throws it. */
private class FlyingLeaf(random: Random, index: Int, val x: Float, val y: Float) {
    val color: Color = leafColors[index % leafColors.size]
    val size = 0.45f + random.nextFloat() * 0.45f
    val turn = random.nextFloat() * 360f
    val spin = (random.nextFloat() - 0.5f) * 900f
    val start = random.nextFloat()
}

private fun DrawScope.leaf(leaf: FlyingLeaf, at: Offset, time: Float, alpha: Float) = translate(at.x, at.y) {
    rotate(leaf.turn + leaf.spin * time, Offset.Zero) {
        scale(leaf.size * density, pivot = Offset.Zero) { drawPath(smallLeafPath, leaf.color, alpha) }
    }
}

/** Leaves thrown around a control, see [leafBurst]. */
@Stable
class LeafBurst {
    private val time = Animatable(0f)
    private var leaves = emptyList<FlyingLeaf>()

    suspend fun play(count: Int = 16) {
        val random = Random.Default
        leaves = List(count) { index ->
            // All around, a little more upwards.
            val angle = 2 * PI.toFloat() * (index + random.nextFloat()) / count
            val force = 60f + random.nextFloat() * 90f
            FlyingLeaf(random, index, cos(angle) * force * 1.3f, sin(angle) * force - 40f)
        }
        time.snapTo(0f)
        time.animateTo(1f, tween(850, easing = LinearEasing))
        time.snapTo(0f)
    }

    internal fun draw(scope: DrawScope, origin: Offset) = with(scope) {
        val now = time.value
        if (now == 0f) return@with
        val way = 1f - (1f - now) * (1f - now) * (1f - now)
        for (leaf in leaves) {
            val at = origin + Offset(leaf.x * way, leaf.y * way + 130f * now * now) * density
            leaf(leaf, at, now, alpha = ((1f - now) * 2.5f).coerceAtMost(1f))
        }
    }
}

/** Draws [burst] over the content and around it. [x] and [y] place its center, from 0 to 1. */
fun Modifier.leafBurst(burst: LeafBurst, x: Float = 0.5f, y: Float = 0.5f): Modifier = drawWithContent {
    drawContent()
    burst.draw(this, Offset(size.width * x, size.height * y))
}

private const val RAIN_LEAVES = 44

/** Leaves falling once over the whole area. */
@Composable
fun LeafRain(modifier: Modifier = Modifier) {
    if (!LocalIsLively.current) return
    val time = remember { Animatable(0f) }
    val leaves = remember { List(RAIN_LEAVES) { index -> FlyingLeaf(Random.Default, index, Random.nextFloat(), 0.7f + Random.nextFloat() * 0.6f) } }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(3_200, easing = LinearEasing)) }
    Canvas(modifier) {
        if (time.value == 0f || time.value == 1f) return@Canvas
        for (leaf in leaves) {
            val now = (time.value * 1.5f - leaf.start * 0.5f) * leaf.y
            if (now <= 0f) continue
            val sway = sin(now * 7f + leaf.turn) * 0.05f
            leaf(leaf, Offset(size.width * (leaf.x + sway), size.height * now * 1.1f - 40f * density), now, alpha = ((1f - now) * 4f).coerceIn(0f, 1f))
        }
    }
}
