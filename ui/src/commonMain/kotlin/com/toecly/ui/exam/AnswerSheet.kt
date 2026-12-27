package com.toecly.ui.exam

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.ExamSession
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.pressable
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.strings.LocalStrings

/** Every question of the exam as a leaf: answered, to do, current, flagged. */
@Composable
internal fun AnswerSheet(
    session: ExamSession,
    timer: @Composable () -> Unit,
    onOpen: (index: Int) -> Unit,
    onResume: () -> Unit,
    onSubmit: () -> Unit,
) {
    val strings = LocalStrings.current
    val type = ToeclyTheme.typography
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 10.dp, end = 16.dp),
            Arrangement.spacedBy(14.dp),
            Alignment.CenterVertically,
        ) {
            IconAction(ToeclyIcons.Close, strings.close, onResume)
            Text(
                strings.yourAnswers,
                Modifier.weight(1f).semantics { heading() },
                style = type.panelTitle.copy(fontSize = 28.sp, lineHeight = 34.sp),
            )
            timer()
        }
        Column(Modifier.weight(1f).widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
            Legend()
            for (part in ToeicPart.entries) {
                val entries = session.entries.withIndex().filter { it.value.exercise.part == part }
                if (entries.isEmpty()) continue
                Text(strings.part(part), Modifier.padding(top = 4.dp).semantics { heading() }, style = type.cardTitle)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for ((index, entry) in entries) {
                        val id = entry.question.id
                        QuestionLeaf(index + 1, id in session.answers, index == session.currentIndex, id in session.flagged) { onOpen(index) }
                    }
                }
            }
        }
        Row(Modifier.widthIn(max = 640.dp).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp), Arrangement.spacedBy(10.dp)) {
            LeafButton(strings.resumeExam, onResume, Modifier.weight(1f), ButtonKind.Secondary)
            LeafButton(strings.submit, onSubmit, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Legend() {
    val strings = LocalStrings.current
    Row(Modifier.padding(horizontal = 4.dp), Arrangement.spacedBy(18.dp)) {
        LegendItem(strings.answered, isAnswered = true, isFlagged = false)
        LegendItem(strings.toDo, isAnswered = false, isFlagged = false)
        LegendItem(strings.flagged, isAnswered = true, isFlagged = true)
    }
}

@Composable
private fun LegendItem(label: String, isAnswered: Boolean, isFlagged: Boolean) =
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(20.dp).then(leafSurface(isAnswered, isCurrent = false, 20.dp))) { if (isFlagged) FlagDot() }
        Text(label, color = ToeclyTheme.colors.soft, style = ToeclyTheme.typography.caption)
    }

@Composable
private fun QuestionLeaf(number: Int, isAnswered: Boolean, isCurrent: Boolean, isFlagged: Boolean, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val description = listOfNotNull(number.toString(), if (isAnswered) strings.answered else strings.toDo, strings.flagged.takeIf { isFlagged }).joinToString()
    // 34 dp to look at, 36 x 39 dp to touch with the gaps: ten in a row, as on the paper answer sheet.
    Box(Modifier.size(34.dp)) {
        Box(
            Modifier.fillMaxSize().pressable(leafShape(17.dp, 6.dp), onClick).then(leafSurface(isAnswered, isCurrent, 34.dp))
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "$number",
                color = if (isCurrent) colors.page else if (isAnswered) ANSWERED_TEXT else colors.soft,
                style = ToeclyTheme.typography.tab.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                softWrap = false,
            )
        }
        if (isFlagged) FlagDot()
    }
}

/** Dark text on the green fill, which is the same in both themes. */
private val ANSWERED_TEXT = Color(0xFF06251F)

@Composable
private fun leafSurface(isAnswered: Boolean, isCurrent: Boolean, size: Dp): Modifier {
    val colors = ToeclyTheme.colors
    val shape = if (size > 20.dp) leafShape(17.dp, 6.dp) else leafShape(10.dp, 4.dp)
    return when {
        isCurrent -> Modifier.background(colors.ink, shape)
        isAnswered -> Modifier.background(colors.fill, shape)
        else -> Modifier.border(2.dp, colors.line, shape)
    }
}

@Composable
private fun BoxScope.FlagDot() {
    val colors = ToeclyTheme.colors
    Box(
        Modifier.align(Alignment.TopEnd).offset(5.dp, (-5).dp).size(18.dp).background(colors.page, CircleShape).padding(2.dp)
            .background(colors.action, CircleShape),
    )
}
