package com.toecly.ui.achievements

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.toecly.core.progress.Achievement
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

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
internal fun AchievementLeaf(achievement: Achievement, isUnlocked: Boolean, modifier: Modifier = Modifier) {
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
        Icon(if (isUnlocked) achievement.icon else ToeclyIcons.Lock, null, Modifier.size(38.dp))
        Text(strings.achievementTitle(achievement), style = ToeclyTheme.typography.rowTitle)
        Text(strings.achievementText(achievement), style = ToeclyTheme.typography.caption)
    }
}

/** Celebrates achievements just unlocked. Each one is announced once. */
@Composable
fun NewAchievementsDialog(achievements: List<Achievement>, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    LeafDialog(strings.newAchievement, onDismiss) {
        for (achievement in achievements) AchievementLeaf(achievement, isUnlocked = true, Modifier.fillMaxWidth())
        LeafButton(strings.wonderful, onDismiss, Modifier.fillMaxWidth())
    }
}
