package com.toecly.ui.exam

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.ExamEntry
import com.toecly.core.session.ExamSession
import com.toecly.ui.components.BackHandler
import com.toecly.ui.components.BigScore
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.ChoiceChips
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.JungleHeader
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.LeafRain
import com.toecly.ui.components.PartResult
import com.toecly.ui.components.ResultBranch
import com.toecly.ui.components.pressable
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.exercise.ExercisePane
import com.toecly.ui.exercise.FeedbackPanel
import com.toecly.ui.exercise.SessionTopBar
import com.toecly.ui.exercise.shortcuts
import com.toecly.ui.quiz.GOOD_RATE
import com.toecly.ui.quiz.RESULT_ORDER
import com.toecly.ui.strings.LocalStrings

/** Questions stepped through in the correction, and the one shown. */
private data class OpenCorrection(val entries: List<ExamEntry>, val index: Int)

@Composable
internal fun ExamResult(result: ExamState.Submitted, mascot: ChameleonSkin, onLeave: () -> Unit) {
    var correction by remember { mutableStateOf<OpenCorrection?>(null) }
    when (val open = correction) {
        null -> Result(result, mascot, onLeave) { entries, index -> correction = OpenCorrection(entries, index) }
        else -> Correction(result.session, open.entries, open.index, mascot) { correction = null }
    }
}

@Composable
private fun Result(result: ExamState.Submitted, mascot: ChameleonSkin, onLeave: () -> Unit, onOpen: (List<ExamEntry>, Int) -> Unit) {
    val strings = LocalStrings.current
    val session = result.session
    val mistakes = remember(session) { session.mistakes }
    var onlyMistakes by rememberSaveable { mutableStateOf(mistakes.isNotEmpty()) }
    val shown = if (onlyMistakes) mistakes else session.entries
    val content = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp)

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ResultHeader(result, mascot) }
            item {
                LeafCard(Modifier.sprout(RESULT_ORDER).then(content), gap = 12.dp) {
                    for (part in ToeicPart.entries) {
                        val entries = session.entriesOf(part)
                        if (entries.isNotEmpty()) PartResult(part, entries.count(session::isCorrect), entries.size)
                    }
                }
            }
            item {
                LeafCard(Modifier.sprout(RESULT_ORDER + 3).then(content)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Figure(strings.timeUsed, strings.minutes(result.timeUsed.inWholeMinutes))
                        result.previousScore?.let { Figure(strings.lastExam, strings.points(result.score - it), Alignment.End) }
                    }
                }
            }
            item {
                Column(content.padding(top = 6.dp), Arrangement.spacedBy(10.dp)) {
                    Text(strings.correction, Modifier.padding(horizontal = 6.dp).semantics { heading() }, style = ToeclyTheme.typography.cardTitle)
                    if (mistakes.isNotEmpty()) {
                        ChoiceChips(listOf(true, false), onlyMistakes, { onlyMistakes = it }, { if (it) strings.mistakes else strings.allQuestions }, height = 48.dp)
                    }
                }
            }
            items(shown, key = { it.question.id }) { entry ->
                CorrectionRow(session, entry, session.entries.indexOf(entry) + 1, content) { onOpen(shown, shown.indexOf(entry)) }
            }
            item { Box(Modifier.size(1.dp)) }
        }
        Row(content.padding(top = 12.dp, bottom = 26.dp).navigationBarsPadding(), Arrangement.spacedBy(10.dp)) {
            LeafButton(strings.finish, onLeave, Modifier.weight(1f), if (mistakes.isEmpty()) ButtonKind.Main else ButtonKind.Secondary)
            if (mistakes.isNotEmpty()) LeafButton(strings.reviewMistakes(mistakes.size), { onOpen(mistakes, 0) }, Modifier.weight(1f))
        }
    }
    if (session.successRate >= GOOD_RATE) LeafRain(Modifier.fillMaxSize())
}

@Composable
private fun ResultHeader(result: ExamState.Submitted, mascot: ChameleonSkin) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val body = ToeclyTheme.typography.body
    JungleHeader {
        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp)) {
            Text(if (result.isTimeUp) strings.timeUp else strings.examDone, color = colors.onJungleSoft, style = body)
            BigScore(result.score, strings.outOf495, size = 124)
            Text(strings.resultMessage(result.session.successRate), color = colors.onJungleSoft, style = body.copy(fontSize = 18.sp))
        }
        ResultBranch(result.session.successRate >= GOOD_RATE, mascot, Modifier.padding(bottom = 42.dp))
    }
}

@Composable
private fun Figure(label: String, value: String, alignment: Alignment.Horizontal = Alignment.Start) = Column(horizontalAlignment = alignment) {
    Text(label, color = ToeclyTheme.colors.soft, style = ToeclyTheme.typography.caption)
    Text(value, style = ToeclyTheme.typography.cardTitle)
}

@Composable
private fun CorrectionRow(session: ExamSession, entry: ExamEntry, number: Int, modifier: Modifier, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val isRight = session.isCorrect(entry)
    val question = entry.question
    Row(
        modifier.pressable(LeafShapes.medium, onClick, color = colors.card, hoverColor = colors.muted).heightIn(min = 62.dp)
            .padding(start = 9.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        Arrangement.spacedBy(12.dp),
        Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).background(if (isRight) colors.ok else colors.badStrong, leafShape(22.dp, 7.dp))
                .semantics { contentDescription = if (isRight) strings.right else strings.mistakes },
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (isRight) ToeclyIcons.Check else ToeclyIcons.Close, null, Modifier.size(24.dp), if (isRight) colors.onOk else colors.card)
        }
        Column(Modifier.weight(1f)) {
            Text("$number · ${strings.part(entry.exercise.part)}", color = colors.soft, style = ToeclyTheme.typography.caption)
            Text(
                // The prompt of Part 6 is only the number of a blank: the answer says more.
                if (entry.exercise.part == ToeicPart.Part6) question.answer else question.prompt,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = ToeclyTheme.typography.body,
            )
        }
        Icon(ToeclyIcons.Next, null, Modifier.size(24.dp), colors.soft)
    }
}

/** Goes through [entries] with their right answers and explanations. */
@Composable
private fun Correction(session: ExamSession, entries: List<ExamEntry>, startIndex: Int, mascot: ChameleonSkin, onClose: () -> Unit) {
    val strings = LocalStrings.current
    var index by rememberSaveable { mutableIntStateOf(startIndex) }
    val entry = entries[index]
    val next: () -> Unit = { if (index == entries.lastIndex) onClose() else index += 1 }
    BackHandler(onBack = onClose)
    Column(Modifier.fillMaxSize().shortcuts { _, key -> (key == Key.Enter).also { if (it) next() } }.statusBarsPadding()) {
        val isRight = session.isCorrect(entry)
        SessionTopBar(
            index + 1,
            entries.size,
            onClose,
            if (isRight) ChameleonSkin.Lime else ChameleonSkin.Coral,
            mood = if (isRight) ChameleonMood.Happy else ChameleonMood.Sad,
        )
        ExercisePane(entry.exercise, entry.questionIndex, session.answers, mascot, isRevealed = { true }, onAnswer = {}) { isAttached ->
            FeedbackPanel(
                entry.question,
                session.answers[entry.question.id],
                isAttached,
                if (isAttached || entry.exercise.documents.isNotEmpty()) Modifier
                else Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (index > 0) {
                        IconAction(ToeclyIcons.Previous, strings.previous, { index -= 1 }, background = ToeclyTheme.colors.card, size = 60)
                    }
                    LeafButton(if (index == entries.lastIndex) strings.finish else strings.next, next, Modifier.weight(1f), enterKey = true)
                }
            }
        }
    }
}
