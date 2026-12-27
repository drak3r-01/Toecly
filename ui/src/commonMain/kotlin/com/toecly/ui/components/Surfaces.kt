package com.toecly.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.LocalAttention
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.path
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/** A card, tappable when [onClick] is given. */
@Composable
fun LeafCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = ToeclyTheme.colors.card,
    contentColor: Color = ToeclyTheme.colors.ink,
    shape: Shape = LeafShapes.large,
    padding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
    gap: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val surface = if (onClick == null) Modifier.clip(shape).background(color) else Modifier.pressable(shape, onClick, color = color)
    CompositionLocalProvider(LocalContentColor provides contentColor, LocalTextStyle provides ToeclyTheme.typography.body) {
        Column(modifier.then(surface).padding(padding), Arrangement.spacedBy(gap), content = content)
    }
}

/** A leaf drawn behind the score or the logo. [x] and [y] place its stem, in dp, from the top start corner. */
class JungleLeaf(val x: Float, val y: Float, val angle: Float, val scale: Float, val isFront: Boolean = false, val fromEnd: Boolean = false)

/** Dark background whose leaves unfold, then move in a breeze now and then. Keep it for the score header and the splash. */
@Composable
fun Modifier.jungle(leaves: List<JungleLeaf>, shape: Shape): Modifier {
    val colors = ToeclyTheme.colors
    val isLively = LocalIsLively.current
    val isAwake = LocalAttention.current.isAwake
    val unfolded = remember { Animatable(if (isLively) 0f else 1f) }
    val breeze = remember { Animatable(0f) }
    LaunchedEffect(Unit) { unfolded.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 90f)) }
    LaunchedEffect(isLively, isAwake) {
        while (isLively && isAwake) {
            delay(Random.nextLong(4_000, 8_000))
            breeze.snapTo(0f)
            breeze.animateTo(1f, tween(2_400, easing = LinearEasing))
        }
        breeze.animateTo(if (breeze.value > 0.5f) 1f else 0f, tween(400))
    }
    return clip(shape).background(colors.jungle).drawWithCache {
        drawLeaves(leaves, colors.leaf, colors.leafHigh, unfolded::value, breeze::value)
    }
}

private fun CacheDrawScope.drawLeaves(
    leaves: List<JungleLeaf>,
    back: Color,
    front: Color,
    unfolded: () -> Float,
    breeze: () -> Float,
): DrawResult = onDrawBehind {
    val air = breeze()
    leaves.forEachIndexed { index, leaf ->
        // The breeze reaches one leaf after the other, and dies down.
        val sway = sin((air * 3f - index * 0.25f) * 2f * PI.toFloat()) * sin(air * PI.toFloat()) * 3.5f
        val fold = (1f - unfolded()) * if (leaf.fromEnd) 40f else -40f
        val x = if (leaf.fromEnd) size.width - leaf.x.dp.toPx() else leaf.x.dp.toPx()
        translate(x, leaf.y.dp.toPx()) {
            rotate(leaf.angle + sway + fold, pivot = Offset.Zero) {
                scale(leaf.scale * density, pivot = Offset.Zero) { drawPath(leafPath, if (leaf.isFront) front else back) }
            }
        }
    }
}

private val leafPath = path("M0 0C30 -70 110 -90 190 -60C160 10 80 50 0 0Z")
