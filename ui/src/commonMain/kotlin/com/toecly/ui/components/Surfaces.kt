package com.toecly.ui.components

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
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.path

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

/** Dark background with its static leaves. Keep it for the score header and the splash. */
@Composable
fun Modifier.jungle(leaves: List<JungleLeaf>, shape: Shape): Modifier {
    val colors = ToeclyTheme.colors
    return clip(shape).background(colors.jungle).drawWithCache {
        drawLeaves(leaves, back = colors.leaf, front = colors.leafHigh)
    }
}

private fun CacheDrawScope.drawLeaves(leaves: List<JungleLeaf>, back: Color, front: Color): DrawResult = onDrawBehind {
    for (leaf in leaves) {
        val x = if (leaf.fromEnd) size.width - leaf.x.dp.toPx() else leaf.x.dp.toPx()
        translate(x, leaf.y.dp.toPx()) {
            rotate(leaf.angle, pivot = Offset.Zero) {
                scale(leaf.scale * density, pivot = Offset.Zero) { drawPath(leafPath, if (leaf.isFront) front else back) }
            }
        }
    }
}

private val leafPath = path("M0 0C30 -70 110 -90 190 -60C160 10 80 50 0 0Z")
