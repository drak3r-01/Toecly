package com.toecly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.platform.LocalPlatform
import com.toecly.ui.strings.LocalStrings

/** The side of a thick key whose top is of this color. */
internal fun Color.edge(): Color = lerp(this, Color(0xFF06251F), 0.24f)

enum class ButtonKind {
    /** The one main action of a screen. */
    Main,
    Secondary,

    /** Text only, for a choice that loses something. */
    Destructive,
}

/** @param enterKey shows, on a computer, that the Enter key does the same. */
@Composable
fun LeafButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Main,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    enterKey: Boolean = false,
    focusColor: Color = ToeclyTheme.colors.ink,
) {
    val colors = ToeclyTheme.colors
    val background = when {
        kind == ButtonKind.Destructive -> Color.Transparent
        !enabled || kind == ButtonKind.Secondary -> colors.muted
        else -> colors.action
    }
    val content = when {
        kind == ButtonKind.Destructive -> colors.badStrong
        !enabled -> colors.soft
        kind == ButtonKind.Secondary -> colors.ink
        else -> colors.onAction
    }
    Row(
        modifier
            .pressable(
                LeafShapes.medium,
                onClick,
                enabled,
                color = background,
                focusColor = focusColor,
                edge = if (kind == ButtonKind.Destructive || !enabled) Color.Transparent else background.edge(),
            )
            .heightIn(min = if (kind == ButtonKind.Destructive) 48.dp else 56.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(26.dp), content)
        // A long label shrinks rather than wraps.
        BasicText(
            text,
            Modifier.weight(1f, fill = false),
            style = ToeclyTheme.typography.button.copy(color = content, textAlign = TextAlign.Center),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = if (kind == ButtonKind.Destructive) 18.sp else 22.sp, stepSize = 1.sp),
        )
        if (enterKey && enabled && LocalPlatform.current.hasKeyboard) KeyHint(LocalStrings.current.enterKey, content)
    }
}

@Composable
private fun KeyHint(key: String, color: Color) = Text(
    key,
    Modifier.background(Color.Black.copy(alpha = 0.18f), RoundedCornerShape(topStart = 10.dp, topEnd = 4.dp, bottomEnd = 10.dp, bottomStart = 4.dp))
        .padding(horizontal = 9.dp, vertical = 2.dp),
    color = color,
    style = ToeclyTheme.typography.caption,
)

/** Icon alone, 48 dp wide to touch, with [label] read by screen readers. */
@Composable
fun IconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ToeclyTheme.colors.ink,
    background: Color = Color.Transparent,
    size: Int = 48,
    checked: Boolean? = null,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .pressable(
                if (size > 50) LeafShapes.medium else LeafShapes.small,
                onClick,
                enabled,
                checked = checked,
                color = background,
                hoverColor = if (background == Color.Transparent) color.copy(alpha = 0.12f) else background,
                focusColor = color,
                edge = if (size > 50 && background != Color.Transparent) background.edge() else Color.Transparent,
            )
            .size(size.dp, if (size > 50) (size - 4).dp else size.dp)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.bounceOn(icon).size(27.dp), if (enabled) color else color.copy(alpha = 0.35f))
    }
}
