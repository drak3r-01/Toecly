package com.toecly.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.util.lerp
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyMotion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** The leaf behind the selected option of a group. It stretches from the old option to the new one. */
@Stable
class SlidingLeaf internal constructor(first: Any?) {
    internal val spots = mutableStateMapOf<Any?, Rect>()
    internal var group: LayoutCoordinates? = null
    private var shown by mutableStateOf(first)
    private var from by mutableStateOf<Rect?>(null)
    private val lead = Animatable(1f)
    private val trail = Animatable(1f)

    private val place: Rect?
        get() {
            val to = spots[shown] ?: return null
            val from = from ?: return to
            fun edge(start: Float, end: Float, isAhead: Boolean) = lerp(start, end, if (isAhead) lead.value else trail.value)
            val goesRight = to.left > from.left
            val goesDown = to.top > from.top
            return Rect(
                edge(from.left, to.left, !goesRight),
                edge(from.top, to.top, !goesDown),
                edge(from.right, to.right, goesRight),
                edge(from.bottom, to.bottom, goesDown),
            )
        }

    internal suspend fun moveTo(option: Any?) {
        if (option == shown) return
        from = place
        lead.snapTo(0f)
        trail.snapTo(0f)
        shown = option
        coroutineScope {
            launch { lead.animateTo(1f, ToeclyMotion.leadingEdge()) }
            launch { trail.animateTo(1f, ToeclyMotion.trailingEdge()) }
        }
        from = null
    }

    internal fun jumpTo(option: Any?) {
        from = null
        shown = option
    }

    internal fun draw(scope: DrawScope, color: Color, shape: Shape, restColor: Color) = with(scope) {
        if (restColor != Color.Transparent) for (spot in spots.values) leaf(spot, restColor, shape)
        place?.let { leaf(it, color, shape) }
    }

    private fun DrawScope.leaf(place: Rect, color: Color, shape: Shape) = translate(place.left, place.top) {
        drawOutline(shape.createOutline(place.size, layoutDirection, this), color)
    }
}

@Composable
fun rememberSlidingLeaf(selected: Any?): SlidingLeaf {
    val leaf = remember { SlidingLeaf(selected) }
    val isLively = LocalIsLively.current
    LaunchedEffect(selected) { if (isLively) leaf.moveTo(selected) else leaf.jumpTo(selected) }
    return leaf
}

/** For the group: draws [leaf] behind the options. [restColor] is the background of each option. */
fun Modifier.slidingLeaf(leaf: SlidingLeaf, color: Color, shape: Shape, restColor: Color = Color.Transparent): Modifier =
    onPlaced { leaf.group = it }.drawBehind { leaf.draw(this, color, shape, restColor) }

/** For an option: where the leaf stops when [option] is selected. */
fun Modifier.leafSpot(leaf: SlidingLeaf, option: Any?): Modifier = onPlaced { spot ->
    leaf.group?.takeIf { it.isAttached }?.let { leaf.spots[option] = it.localBoundingBoxOf(spot, clipBounds = false) }
}
