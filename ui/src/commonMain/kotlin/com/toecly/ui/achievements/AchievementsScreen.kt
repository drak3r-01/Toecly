package com.toecly.ui.achievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.toecly.core.progress.Achievement
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.ScreenTitle
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

@Composable
fun AchievementsScreen(unlocked: Set<Achievement>, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(Modifier.fillMaxSize().statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        IconAction(ToeclyIcons.Back, strings.back, onBack, Modifier.align(Alignment.Start).padding(start = 10.dp, top = 8.dp))
        LazyVerticalGrid(
            GridCells.Adaptive(150.dp),
            Modifier.widthIn(max = 780.dp).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp + bottom),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    ScreenTitle(strings.achievements)
                    Text(
                        strings.achievementCount(unlocked.size, Achievement.entries.size),
                        Modifier.padding(start = 6.dp, bottom = 4.dp),
                        ToeclyTheme.colors.soft,
                        style = ToeclyTheme.typography.body,
                    )
                }
            }
            itemsIndexed(Achievement.entries.sortedBy { it !in unlocked }) { index, it -> AchievementLeaf(it, it in unlocked, Modifier.sprout(index, scale = 0.8f), index) }
        }
    }
}
