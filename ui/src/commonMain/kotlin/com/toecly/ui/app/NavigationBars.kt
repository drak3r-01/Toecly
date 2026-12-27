package com.toecly.ui.app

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.components.pressable
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.Wordmark
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.strings.LocalStrings

@Composable
internal fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    Row(Modifier.fillMaxWidth().background(colors.card).navigationBarsPadding().padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 8.dp).selectableGroup()) {
        for (tab in Tab.entries) {
            val isSelected = tab == selected
            Column(
                Modifier.weight(1f).pressable(LeafShapes.small, { onSelect(tab) }, role = Role.Tab, selected = isSelected).padding(vertical = 4.dp),
                Arrangement.spacedBy(3.dp),
                Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(58.dp, 34.dp).background(if (isSelected) colors.select else colors.card, leafShape(18.dp, 6.dp)),
                    contentAlignment = Alignment.Center,
                ) { Icon(tab.icon, null, Modifier.size(25.dp), if (isSelected) colors.onSelect else colors.soft) }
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
    Column(
        Modifier.width(228.dp).fillMaxHeight().background(colors.card).systemBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 26.dp).selectableGroup(),
        Arrangement.spacedBy(5.dp),
    ) {
        Wordmark(Modifier.padding(start = 12.dp, bottom = 20.dp).width(132.dp))
        for (tab in Tab.entries) {
            val isSelected = tab == selected
            Row(
                Modifier.fillMaxWidth().pressable(
                    leafShape(24.dp, 8.dp),
                    { onSelect(tab) },
                    role = Role.Tab,
                    selected = isSelected,
                    color = if (isSelected) colors.select else colors.card,
                    hoverColor = if (isSelected) colors.select else colors.muted,
                ).heightIn(min = 50.dp).padding(horizontal = 18.dp),
                Arrangement.spacedBy(12.dp),
                Alignment.CenterVertically,
            ) {
                val content = if (isSelected) colors.onSelect else colors.soft
                Icon(tab.icon, null, Modifier.size(23.dp), content)
                Text(
                    tab.label(strings),
                    color = content,
                    style = ToeclyTheme.typography.body.copy(fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold),
                )
            }
        }
    }
}
