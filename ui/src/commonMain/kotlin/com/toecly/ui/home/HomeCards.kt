package com.toecly.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.progress.Achievement
import com.toecly.core.progress.CategoryStats
import com.toecly.core.progress.DayScore
import com.toecly.core.progress.ProgressOverview
import com.toecly.ui.components.ChameleonTile
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.ProgressPill
import com.toecly.ui.components.pressable
import com.toecly.ui.components.skin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

/** The cards under the score. A phone stacks them, a wide window puts them in columns. */
internal class HomeCards(
    private val overview: ProgressOverview,
    private val wordCount: Int?,
    private val unlockedAchievements: Int,
    private val actions: HomeActions,
) {
    @Composable
    fun DailyGoal(modifier: Modifier) {
        val strings = LocalStrings.current
        val type = ToeclyTheme.typography
        val isReached = overview.answeredToday >= overview.dailyTarget
        LeafCard(modifier) {
            Row {
                CardTitle(strings.dailyGoal, Modifier.weight(1f))
                Text("${overview.answeredToday}/${overview.dailyTarget}", style = type.cardTitle)
            }
            ProgressPill(overview.answeredToday.toFloat() / overview.dailyTarget, Modifier.padding(vertical = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(ToeclyIcons.Flame, null, Modifier.size(20.dp), ToeclyTheme.colors.soft)
                val streak = strings.streak(overview.streak)
                Text(if (isReached) "$streak. ${strings.dailyGoalReached}" else streak, color = ToeclyTheme.colors.soft)
            }
        }
    }

    @Composable
    fun Parts(modifier: Modifier) = LeafCard(modifier, padding = PaddingValues(vertical = 9.dp)) {
        for (part in ToeicPart.entries) PartRow(part, overview.byCategory.filter { it.part == part })
    }

    /** Success rate of a part. Tapping it unfolds the rate of each kind of question. */
    @Composable
    private fun PartRow(part: ToeicPart, categories: List<CategoryStats>) {
        val strings = LocalStrings.current
        val colors = ToeclyTheme.colors
        val type = ToeclyTheme.typography
        val count = overview.byPart.getValue(part)
        var isOpen by rememberSaveable { mutableStateOf(false) }
        val row = if (categories.isEmpty()) Modifier else Modifier.pressable(LeafShapes.medium, { isOpen = !isOpen }, checked = isOpen, hoverColor = colors.muted)
        Row(
            Modifier.padding(horizontal = 8.dp).then(row).fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            Arrangement.spacedBy(14.dp),
            Alignment.CenterVertically,
        ) {
            ChameleonTile(part.skin)
            Column(Modifier.weight(1f)) {
                Text(strings.part(part), color = colors.soft, style = type.caption)
                Text(strings.partName(part), style = type.rowTitle)
            }
            if (count.answered > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.percent(count.rate), style = type.panelTitle.copy(fontSize = 27.sp), maxLines = 1)
                    val turn by animateFloatAsState(if (isOpen) 180f else 0f)
                    if (categories.isNotEmpty()) Icon(ToeclyIcons.Expand, null, Modifier.size(20.dp).rotate(turn), colors.soft)
                }
            }
        }
        AnimatedVisibility(isOpen) {
            Column(Modifier.padding(start = 88.dp, end = 20.dp, bottom = 8.dp), Arrangement.spacedBy(8.dp)) {
                for (stats in categories) {
                    Column {
                        Row {
                            Text(strings.category(stats.category), Modifier.weight(1f), style = type.caption)
                            Text(strings.percent(stats.count.rate), style = type.caption)
                        }
                        ProgressPill(stats.count.rate, Modifier.padding(top = 3.dp), part.skin.body, 8.dp)
                    }
                }
            }
        }
    }

    @Composable
    fun WeakSpots(modifier: Modifier) {
        if (overview.weakSpots.isEmpty()) return
        val strings = LocalStrings.current
        val colors = ToeclyTheme.colors
        LeafCard(modifier, padding = PaddingValues(top = 15.dp, bottom = 9.dp)) {
            CardTitle(strings.weakSpots, Modifier.padding(horizontal = 20.dp))
            Text(strings.weakSpotsHint, Modifier.padding(horizontal = 20.dp), colors.soft, style = ToeclyTheme.typography.caption)
            for (spot in overview.weakSpots) {
                Row(
                    Modifier.padding(horizontal = 8.dp).pressable(LeafShapes.small, { actions.onTrain(spot) }, hoverColor = colors.muted)
                        .fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.weakSpot(spot.part, spot.category), Modifier.weight(1f))
                    Text(strings.percent(spot.count.rate), style = ToeclyTheme.typography.cardTitle)
                }
            }
        }
    }

    @Composable
    fun Words(modifier: Modifier) = LinkCard(
        ToeclyIcons.Cards,
        LocalStrings.current.wordCards,
        wordCount?.let { LocalStrings.current.wordsKnown(overview.knownWordCount, it) },
        actions.onOpenWords,
        modifier,
        isTip = true,
    )

    @Composable
    fun Achievements(modifier: Modifier) = LinkCard(
        ToeclyIcons.Trophy,
        LocalStrings.current.achievements,
        LocalStrings.current.achievementCount(unlockedAchievements, Achievement.entries.size),
        actions.onOpenAchievements,
        modifier,
    )

    /** Estimated score of the last [maxDays] days of practice. One day alone shows no trend. */
    @Composable
    fun Trend(modifier: Modifier, maxDays: Int, isWide: Boolean = false) {
        if (overview.trend.size < 2) return
        val strings = LocalStrings.current
        val title: @Composable (Modifier) -> Unit = { titleModifier ->
            Column(titleModifier) {
                CardTitle(strings.progress)
                Text(strings.progressHint, color = ToeclyTheme.colors.soft, style = ToeclyTheme.typography.caption)
                Text(
                    strings.activity(overview.answeredCount, overview.sessionCount),
                    Modifier.padding(top = 4.dp),
                    ToeclyTheme.colors.soft,
                    style = ToeclyTheme.typography.caption,
                )
            }
        }
        val days = overview.trend.takeLast(maxDays)
        LeafCard(modifier) {
            if (isWide) {
                Row(verticalAlignment = Alignment.Bottom) {
                    title(Modifier.width(190.dp).align(Alignment.Top))
                    TrendBars(days, Modifier.weight(1f))
                }
            } else {
                title(Modifier)
                TrendBars(days, Modifier.fillMaxWidth().padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun CardTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.semantics { heading() }, style = ToeclyTheme.typography.cardTitle)

/** A card that opens another screen. */
@Composable
internal fun LinkCard(icon: ImageVector, title: String, text: String?, onClick: () -> Unit, modifier: Modifier = Modifier, isTip: Boolean = false) {
    val colors = ToeclyTheme.colors
    val content = if (isTip) colors.onTip else colors.ink
    LeafCard(modifier, onClick, if (isTip) colors.tip else colors.card, content) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(30.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = ToeclyTheme.typography.cardTitle)
                if (text != null) Text(text, color = if (isTip) content else colors.soft)
            }
            Icon(ToeclyIcons.Next, null, Modifier.size(26.dp))
        }
    }
}

private const val LOWEST_BAR = 19f
private const val HIGHEST_BAR = 71f
private const val MAX_DP_PER_POINT = 0.61f

/** Labelled bars whose heights show the differences between days, not the distance from zero. */
@Composable
private fun TrendBars(days: List<DayScore>, modifier: Modifier) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val lowest = days.minOf { it.score }
    val spread = (days.maxOf { it.score } - lowest).coerceAtLeast(1)
    val dpPerPoint = minOf(MAX_DP_PER_POINT, (HIGHEST_BAR - LOWEST_BAR) / spread)
    Row(modifier, Arrangement.spacedBy(8.dp), Alignment.Bottom) {
        days.forEachIndexed { index, day ->
            val previous = days.getOrNull(index - 1)
            // The month is only written when it changes.
            val label = if (previous?.day?.month == day.day.month) "${day.day.day}" else strings.dayAndMonth(day.day)
            TrendBar(day.score, label, (LOWEST_BAR + (day.score - lowest) * dpPerPoint).dp, if (index == days.lastIndex) colors.ink else colors.fill)
        }
    }
}

@Composable
private fun RowScope.TrendBar(score: Int, label: String, height: Dp, color: Color) =
    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$score", style = ToeclyTheme.typography.rowTitle.copy(fontSize = 15.sp), maxLines = 1, softWrap = false)
        Box(Modifier.padding(top = 2.dp).fillMaxWidth().height(height).background(color, RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp)))
        Text(label, Modifier.padding(top = 2.dp), ToeclyTheme.colors.soft, style = ToeclyTheme.typography.caption.copy(fontSize = 13.sp), maxLines = 1, softWrap = false, overflow = TextOverflow.Visible)
    }
