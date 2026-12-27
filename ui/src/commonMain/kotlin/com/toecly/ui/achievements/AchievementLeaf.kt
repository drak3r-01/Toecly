package com.toecly.ui.achievements

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.toecly.core.progress.Achievement
import com.toecly.ui.components.LeafBurst
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.components.leafBurst
import com.toecly.ui.components.popUp
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings
import kotlinx.coroutines.delay

private val Achievement.icon: ImageVector
    get() = when (this) {
        Achievement.Streak3 -> ToeclyIcons.Flame
        Achievement.Streak7 -> ToeclyIcons.Blaze
        Achievement.Streak30 -> ToeclyIcons.Rocket
        Achievement.Answered100 -> ToeclyIcons.Bolt
        Achievement.Answered500 -> ToeclyIcons.Medal
        Achievement.Answered1000 -> ToeclyIcons.Crown
        Achievement.FirstExam -> ToeclyIcons.School
        Achievement.Words25 -> ToeclyIcons.Words
    }

/** An achievement: lime with its icon once unlocked. */
@Composable
internal fun AchievementLeaf(achievement: Achievement, isUnlocked: Boolean, modifier: Modifier = Modifier, order: Int = 0) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    LeafCard(
        modifier.heightIn(min = 186.dp).semantics(mergeDescendants = true) { if (!isUnlocked) stateDescription = strings.locked },
        color = if (isUnlocked) colors.select else colors.muted,
        contentColor = if (isUnlocked) colors.onSelect else colors.soft,
        shape = LeafShapes.hero,
        padding = PaddingValues(start = 22.dp, end = 18.dp, top = 28.dp, bottom = 22.dp),
        gap = 4.dp,
    ) {
        Icon(if (isUnlocked) achievement.icon else ToeclyIcons.Lock, null, Modifier.popUp(200L + order * 60L).size(38.dp))
        Text(strings.achievementTitle(achievement), style = ToeclyTheme.typography.rowTitle)
        Text(strings.achievementText(achievement), style = ToeclyTheme.typography.caption)
    }
}

/** Celebrates achievements just unlocked. Each one is announced once. */
@Composable
fun NewAchievementsDialog(achievements: List<Achievement>, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val burst = remember { LeafBurst() }
    val isLively = LocalIsLively.current
    LaunchedEffect(Unit) {
        delay(350)
        if (isLively) burst.play(24)
    }
    LeafDialog(strings.newAchievement, onDismiss) {
        achievements.forEachIndexed { index, achievement ->
            AchievementLeaf(
                achievement,
                isUnlocked = true,
                // The leaves fly from the first icon, over the rest.
                Modifier.zIndex(if (index == 0) 1f else 0f).sprout(index * 2 + 2, scale = 0.7f).then(if (index == 0) Modifier.leafBurst(burst, 0.15f, 0.25f) else Modifier).fillMaxWidth(),
                order = index * 2,
            )
        }
        LeafButton(strings.wonderful, onDismiss, Modifier.fillMaxWidth())
    }
}
