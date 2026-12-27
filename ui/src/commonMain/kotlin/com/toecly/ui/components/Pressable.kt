package com.toecly.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme

/**
 * The touch behavior of every control: sinks when pressed (no ripple), gets [hoverColor] under a
 * mouse and an outline when reached with the keyboard.
 *
 * @param edge makes it a thick key standing on this darker color, which it is pushed into. Otherwise
 * it shrinks a little and its leaf bends.
 * @param selected makes it one option among others (tab, chip, answer).
 * @param checked makes it an on/off control.
 */
@Composable
fun Modifier.pressable(
    shape: Shape,
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role = Role.Button,
    selected: Boolean? = null,
    checked: Boolean? = null,
    color: Color = Color.Transparent,
    hoverColor: Color = color,
    focusColor: Color = ToeclyTheme.colors.ink,
    edge: Color = Color.Transparent,
): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    val push by animateFloatAsState(if (pressed) 1f else 0f, ToeclyMotion.press())
    val lift by animateFloatAsState(if (hovered && enabled && !pressed) 1f else 0f, ToeclyMotion.press())
    val isKey = edge != Color.Transparent
    val showFocus = focused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val action = when {
        checked != null -> Modifier.toggleable(checked, interactions, null, enabled, role) { onClick() }
        selected != null -> Modifier.selectable(selected, interactions, null, enabled, role, onClick)
        else -> Modifier.clickable(interactions, null, enabled, role = role, onClick = onClick)
    }
    val key = if (isKey) {
        Modifier.padding(bottom = EDGE).drawBehind {
            translate(top = EDGE.toPx()) { drawOutline(shape.createOutline(size, layoutDirection, this), edge) }
        }
    } else {
        Modifier
    }
    return then(key)
        .graphicsLayer {
            if (isKey) {
                // Hovered, it comes up a little; pressed, it meets its edge.
                translationY = push * EDGE.toPx() * 0.85f - lift * 1.5f.dp.toPx()
            } else {
                scaleX = 1f - push * 0.045f + lift * 0.01f
                scaleY = scaleX
            }
        }
        .drawWithContent {
            drawContent()
            if (showFocus) {
                // 3 dp thick, 3 dp away from the control.
                val gap = 4.5.dp.toPx()
                val outline = shape.createOutline(Size(size.width + 2 * gap, size.height + 2 * gap), layoutDirection, this)
                translate(-gap, -gap) { drawOutline(outline, focusColor, style = Stroke(3.dp.toPx())) }
            }
        }
        .graphicsLayer {
            clip = true
            this.shape = if (isKey || push == 0f || shape !is CornerBasedShape) shape else BentLeaf(shape, push * 0.7f)
        }
        .background(if (hovered && enabled) hoverColor else color)
        .then(action)
}

/** Thickness of a key. It is part of the height of the control. */
private val EDGE = 5.dp

/** [leaf] on its way to its mirror image: the wide corners get tighter and the tight ones wider. */
private class BentLeaf(private val leaf: CornerBasedShape, private val bend: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        fun corner(own: CornerSize, other: CornerSize) = CornerSize(lerp(own.toPx(size, density), other.toPx(size, density), bend))
        return leaf.copy(
            topStart = corner(leaf.topStart, leaf.topEnd),
            topEnd = corner(leaf.topEnd, leaf.topStart),
            bottomEnd = corner(leaf.bottomEnd, leaf.bottomStart),
            bottomStart = corner(leaf.bottomStart, leaf.bottomEnd),
        ).createOutline(size, layoutDirection, density)
    }
}
