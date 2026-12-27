package com.toecly.ui.exam

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.MockExamFormat
import com.toecly.core.exercise.ToeicPart
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.ChameleonTile
import com.toecly.ui.components.JungleHeader
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.ResultBranch
import com.toecly.ui.components.skin
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

/** Entry of the mock exam: its format, or the exam in progress to resume. */
@Composable
fun ExamTab(
    hasSavedExam: Boolean,
    questionCounts: Map<ToeicPart, Int>?,
    mascot: ChameleonSkin,
    onStart: () -> Unit,
    onResume: () -> Unit,
    onDiscard: () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val type = ToeclyTheme.typography
    var askToDiscard by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
        JungleHeader {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp)) {
                Text(
                    if (hasSavedExam) strings.examInProgress else strings.examFormat(MockExamFormat.QUESTION_COUNT, MockExamFormat.duration.inWholeMinutes.toInt()),
                    Modifier.widthIn(max = 420.dp).semantics { heading() },
                    colors.onJungle,
                    style = type.screenTitle.copy(fontSize = 38.sp, lineHeight = 44.sp),
                )
                Text(
                    if (hasSavedExam) strings.examInProgressText else strings.examHint,
                    Modifier.padding(top = 6.dp).widthIn(max = 460.dp),
                    colors.onJungleSoft,
                    style = type.body,
                )
            }
            ResultBranch(isGood = false, mascot, Modifier.padding(bottom = 42.dp))
        }
        val content = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp)
        LeafCard(Modifier.sprout(2).then(content), gap = 12.dp) {
            for (part in ToeicPart.entries) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    ChameleonTile(part.skin)
                    Column {
                        Text(strings.part(part), color = colors.soft, style = type.caption)
                        Text(strings.partName(part), style = type.rowTitle)
                        questionCounts?.get(part)?.let { Text(strings.questionsAvailable(it), color = colors.soft, style = type.caption) }
                    }
                }
            }
        }
        Column(Modifier.sprout(4).then(content).padding(bottom = 16.dp), Arrangement.spacedBy(4.dp)) {
            LeafButton(if (hasSavedExam) strings.resumeExam else strings.startExam, if (hasSavedExam) onResume else onStart, Modifier.fillMaxWidth())
            if (hasSavedExam) LeafButton(strings.abandon, { askToDiscard = true }, Modifier.fillMaxWidth(), ButtonKind.Destructive)
        }
    }
    if (askToDiscard) {
        QuitExamDialog({ askToDiscard = false }) {
            askToDiscard = false
            onDiscard()
        }
    }
}
