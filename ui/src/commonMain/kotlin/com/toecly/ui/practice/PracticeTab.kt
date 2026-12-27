package com.toecly.ui.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.SessionPlan
import com.toecly.ui.components.ChameleonTile
import com.toecly.ui.components.CheckMark
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.SettingSwitch
import com.toecly.ui.components.TabPage
import com.toecly.ui.components.pressable
import com.toecly.ui.components.skin
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.home.LinkCard
import com.toecly.ui.strings.LocalStrings

private val partsSaver = listSaver<Set<ToeicPart>, Int>({ parts -> parts.map { it.number } }, { numbers -> numbers.mapNotNull(ToeicPart::fromNumber).toSet() })

/** Choice of the parts and of the number of questions, starting from the last practice. */
@Composable
fun PracticeTab(
    lastPlan: SessionPlan.Practice?,
    questionCounts: Map<ToeicPart, Int>?,
    hasTimer: Boolean,
    onTimerChange: (Boolean) -> Unit,
    knownWords: Int,
    wordCount: Int?,
    onOpenWords: () -> Unit,
    onStart: (SessionPlan.Practice) -> Unit,
) {
    val strings = LocalStrings.current
    var parts by rememberSaveable(stateSaver = partsSaver) { mutableStateOf(lastPlan?.parts ?: ToeicPart.entries.toSet()) }
    var count by rememberSaveable { mutableIntStateOf(lastPlan?.questionCount ?: SessionPlan.DEFAULT_QUESTION_COUNT) }
    TabPage(
        strings.practice,
        actions = { LeafButton(strings.start, { onStart(SessionPlan.Practice(parts, count)) }, Modifier.fillMaxWidth(), enabled = parts.isNotEmpty()) },
    ) {
        LeafCard(Modifier.sprout(1).fillMaxWidth(), padding = PaddingValues(vertical = 9.dp)) {
            for (part in ToeicPart.entries) {
                PartOption(part, questionCounts?.get(part), part in parts) { parts = if (part in parts) parts - part else parts + part }
            }
        }
        QuestionCountPicker(count, Modifier.sprout(2)) { count = it }
        LeafCard(Modifier.sprout(3).fillMaxWidth(), padding = PaddingValues(vertical = 7.dp)) {
            SettingSwitch(strings.stopwatch, strings.stopwatchHint, hasTimer, onTimerChange)
        }
        LinkCard(ToeclyIcons.Cards, strings.wordCards, wordCount?.let { strings.wordsKnown(knownWords, it) }, onOpenWords, Modifier.sprout(4).fillMaxWidth(), isTip = true)
    }
}

@Composable
private fun PartOption(part: ToeicPart, questionCount: Int?, isSelected: Boolean, onToggle: () -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    Row(
        Modifier.padding(horizontal = 8.dp).pressable(LeafShapes.medium, onToggle, role = Role.Checkbox, checked = isSelected, hoverColor = colors.muted)
            .fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically,
    ) {
        ChameleonTile(part.skin)
        Column(Modifier.weight(1f)) {
            Text(strings.part(part), style = ToeclyTheme.typography.rowTitle)
            Text(strings.partName(part), color = colors.soft, style = ToeclyTheme.typography.caption)
            if (questionCount != null) Text(strings.questionsAvailable(questionCount), color = colors.soft, style = ToeclyTheme.typography.caption)
        }
        CheckMark(isSelected)
    }
}
