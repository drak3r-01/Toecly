package com.toecly.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme

/**
 * The touch behavior of every control: shrinks a little when pressed (no ripple), gets [hoverColor]
 * under a mouse and an outline when reached with the keyboard.
 *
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
): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, ToeclyMotion.press())
    val showFocus = focused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val action = when {
        checked != null -> Modifier.toggleable(checked, interactions, null, enabled, role) { onClick() }
        selected != null -> Modifier.selectable(selected, interactions, null, enabled, role, onClick)
        else -> Modifier.clickable(interactions, null, enabled, role = role, onClick = onClick)
    }
    return graphicsLayer { scaleX = scale; scaleY = scale }
        .drawWithContent {
            drawContent()
            if (showFocus) {
                // 3 dp thick, 3 dp away from the control.
                val gap = 4.5.dp.toPx()
                val outline = shape.createOutline(Size(size.width + 2 * gap, size.height + 2 * gap), layoutDirection, this)
                translate(-gap, -gap) { drawOutline(outline, focusColor, style = Stroke(3.dp.toPx())) }
            }
        }
        .clip(shape)
        .background(if (hovered && enabled) hoverColor else color)
        .then(action)
}
