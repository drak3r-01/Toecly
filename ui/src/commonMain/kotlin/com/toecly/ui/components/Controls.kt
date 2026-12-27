package com.toecly.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.designsystem.ChameleonHead
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape

/** Look of a switch. The row that holds it takes the taps. */
@Composable
fun SwitchMark(on: Boolean, modifier: Modifier = Modifier) {
    val colors = ToeclyTheme.colors
    val track by animateColorAsState(if (on) colors.fill else colors.muted)
    // Its two edges do not leave together: the knob stretches on its way.
    val left by animateDpAsState(if (on) 24.dp else 0.dp, if (on) ToeclyMotion.trailingEdge() else ToeclyMotion.leadingEdge())
    val right by animateDpAsState(if (on) 48.dp else 24.dp, if (on) ToeclyMotion.leadingEdge() else ToeclyMotion.trailingEdge())
    val knob by animateColorAsState(if (on) Color.White else colors.soft)
    Box(modifier.size(58.dp, 34.dp).clip(CircleShape).background(track).padding(5.dp)) {
        Canvas(Modifier.size(48.dp, 24.dp)) {
            drawRoundRect(knob, Offset(left.toPx(), 0f), Size((right - left).toPx(), size.height), CornerRadius(size.height / 2))
        }
    }
}

/** Look of a checkbox. The row that holds it takes the taps. */
@Composable
fun CheckMark(on: Boolean, modifier: Modifier = Modifier) {
    val colors = ToeclyTheme.colors
    val shape = leafShape(18.dp, 6.dp)
    Box(
        modifier.bounceOn(on).size(36.dp).clip(shape)
            .then(if (on) Modifier.background(colors.select) else Modifier.border(2.5.dp, colors.soft, shape)),
        contentAlignment = Alignment.Center,
    ) {
        if (on) Icon(ToeclyIcons.Check, null, Modifier.popUp().size(22.dp), colors.onSelect)
    }
}

/** A row of options, one of them selected. */
@Composable
fun <T> ChoiceChips(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    description: (T) -> String = label,
) {
    val colors = ToeclyTheme.colors
    val shape = leafShape(height / 2, 8.dp)
    val leaf = rememberSlidingLeaf(selected)
    Row(modifier.fillMaxWidth().slidingLeaf(leaf, colors.select, shape, restColor = colors.card), Arrangement.spacedBy(8.dp)) {
        for (option in options) {
            val isSelected = option == selected
            Box(
                Modifier.weight(1f).leafSpot(leaf, option)
                    .pressable(
                        shape,
                        { onSelect(option) },
                        role = Role.RadioButton,
                        selected = isSelected,
                        hoverColor = if (isSelected) Color.Transparent else colors.muted,
                    )
                    .heightIn(min = height)
                    .padding(horizontal = 8.dp)
                    .semantics { contentDescription = description(option) },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    label(option),
                    style = ToeclyTheme.typography.cardTitle.copy(
                        color = if (isSelected) colors.onSelect else colors.ink,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = if (height < 50.dp) 18.sp else 20.sp, stepSize = 1.sp),
                )
            }
        }
    }
}

/** Progress pill, from 0 to 1. It fills from what it showed last time. Give the value as text next to it. */
@Composable
fun ProgressPill(value: Float, modifier: Modifier = Modifier, color: Color = ToeclyTheme.colors.fill, height: Dp = 16.dp, first: Float = 0f) {
    val filled by rememberGain(value.coerceIn(0f, 1f), first)
    val track = ToeclyTheme.colors.muted
    Canvas(modifier.fillMaxWidth().height(height)) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = radius)
        if (filled <= 0.005f) return@Canvas
        val width = maxOf(size.width * filled.coerceAtMost(1f), size.height)
        drawRoundRect(color, size = Size(width, size.height), cornerRadius = radius)
        // A lighter line on top makes it look round.
        val shine = size.height * 0.22f
        val inset = size.height * 0.5f
        if (width > inset * 2.5f) drawRoundRect(Color.White.copy(alpha = 0.35f), Offset(inset, shine), Size(width - inset * 2, shine), CornerRadius(shine / 2))
    }
}

/** Head of the chameleon on its pale tile: stands for a part of the test. */
@Composable
fun ChameleonTile(skin: ChameleonSkin, size: Dp = 54.dp) =
    ChameleonHead(Modifier.size(size).clip(LeafShapes.small).background(skin.chip), skin)
