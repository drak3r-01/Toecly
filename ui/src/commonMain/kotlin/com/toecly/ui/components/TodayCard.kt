package com.toecly.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.toecly.core.progress.ProgressOverview
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings
import kotlin.math.roundToInt

/**
 * Today's goal and the streak, on the home screen and at the end of a session.
 *
 * @param before answers of the day before the session, from which the bar starts.
 */
@Composable
fun TodayCard(overview: ProgressOverview, modifier: Modifier = Modifier, before: Int = 0) {
    val strings = LocalStrings.current
    val type = ToeclyTheme.typography
    val isReached = overview.answeredToday >= overview.dailyTarget
    LeafCard(modifier) {
        val shown by rememberGain(overview.answeredToday.toFloat(), before.toFloat())
        Row {
            Text(strings.dailyGoal, Modifier.weight(1f).semantics { heading() }, style = type.cardTitle)
            Text("${shown.roundToInt()}/${overview.dailyTarget}", style = type.cardTitle)
        }
        ProgressPill(overview.answeredToday.toFloat() / overview.dailyTarget, Modifier.padding(vertical = 8.dp), first = (before.toFloat() / overview.dailyTarget).coerceAtMost(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            // It only lights up once the bar is full.
            Flame(isLit = isReached && shown.roundToInt() >= overview.dailyTarget, Modifier.size(22.dp))
            val streak = strings.streak(overview.streak)
            Text(if (isReached) "$streak. ${strings.dailyGoalReached}" else streak, color = ToeclyTheme.colors.soft)
        }
    }
}
