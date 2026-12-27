package com.toecly.ui.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.components.leafSpot
import com.toecly.ui.components.pressable
import com.toecly.ui.components.rememberSlidingLeaf
import com.toecly.ui.components.slidingLeaf
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.Wordmark
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.strings.LocalStrings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
internal fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val leaf = rememberSlidingLeaf(selected)
    Row(Modifier.fillMaxWidth().background(colors.card).slidingLeaf(leaf, colors.select, leafShape(18.dp, 6.dp)).navigationBarsPadding().padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 8.dp).selectableGroup()) {
        for (tab in Tab.entries) {
            val isSelected = tab == selected
            Column(
                Modifier.weight(1f).pressable(LeafShapes.small, { onSelect(tab) }, role = Role.Tab, selected = isSelected).padding(vertical = 4.dp),
                Arrangement.spacedBy(3.dp),
                Alignment.CenterHorizontally,
            ) {
                Box(Modifier.leafSpot(leaf, tab).size(58.dp, 34.dp), contentAlignment = Alignment.Center) { TabIcon(tab, isSelected, 25.dp) }
                BasicText(
                    tab.label(strings),
                    style = ToeclyTheme.typography.tab.copy(
                        color = if (isSelected) colors.ink else colors.soft,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                    ),
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(9.sp, 13.sp, 0.5.sp),
                )
            }
        }
    }
}

@Composable
internal fun SideBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val leaf = rememberSlidingLeaf(selected)
    Column(
        Modifier.width(228.dp).fillMaxHeight().background(colors.card).systemBarsPadding().verticalScroll(rememberScrollState())
            .slidingLeaf(leaf, colors.select, leafShape(24.dp, 8.dp)).padding(horizontal = 14.dp, vertical = 26.dp).selectableGroup(),
        Arrangement.spacedBy(5.dp),
    ) {
        Wordmark(Modifier.padding(start = 12.dp, bottom = 20.dp).width(132.dp))
        for (tab in Tab.entries) {
            val isSelected = tab == selected
            Row(
                Modifier.leafSpot(leaf, tab).fillMaxWidth().pressable(
                    leafShape(24.dp, 8.dp),
                    { onSelect(tab) },
                    role = Role.Tab,
                    selected = isSelected,
                    hoverColor = if (isSelected) Color.Transparent else colors.muted,
                ).heightIn(min = 50.dp).padding(horizontal = 18.dp),
                Arrangement.spacedBy(12.dp),
                Alignment.CenterVertically,
            ) {
                TabIcon(tab, isSelected, 23.dp)
                Text(
                    tab.label(strings),
                    color = if (isSelected) colors.onSelect else colors.soft,
                    style = ToeclyTheme.typography.body.copy(fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold),
                )
            }
        }
    }
}

/** Each icon has its own move when its tab is opened: the house jumps, the timer rings, the arrow turns. */
@Composable
private fun TabIcon(tab: Tab, isSelected: Boolean, size: Dp) {
    val colors = ToeclyTheme.colors
    val tint by animateColorAsState(if (isSelected) colors.onSelect else colors.soft)
    val move = remember { Animatable(1f) }
    val wasSelected = remember { booleanArrayOf(isSelected) }
    val isLively = LocalIsLively.current
    LaunchedEffect(isSelected) {
        val isOpened = isSelected && !wasSelected[0]
        wasSelected[0] = isSelected
        if (isOpened && isLively) {
            move.snapTo(0f)
            move.animateTo(1f, tween(620, easing = LinearOutSlowInEasing))
        }
    }
    Icon(
        tab.icon,
        null,
        Modifier.size(size).graphicsLayer {
            val time = move.value
            val swing = sin(time * PI.toFloat() * 5f) * (1f - time)
            when (tab) {
                Tab.Home -> translationY = -abs(swing) * 11.dp.toPx()
                Tab.Practice -> rotationZ = swing * 34f
                Tab.Exam -> rotationZ = sin(time * PI.toFloat() * 9f) * (1f - time) * 24f
                Tab.Review -> rotationZ = -360f * time
                Tab.Settings -> rotationZ = 180f * time
            }
            scaleX = 1f + sin(time * PI.toFloat()) * 0.2f
            scaleY = scaleX
        },
        tint,
    )
}
