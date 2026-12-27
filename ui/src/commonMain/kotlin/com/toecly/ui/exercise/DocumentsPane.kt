package com.toecly.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.Exercise
import com.toecly.core.exercise.ExerciseDocument
import com.toecly.core.exercise.Question
import com.toecly.core.exercise.ToeicPart
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.pressable
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.strings.LocalStrings

/** Blanks of Part 6, from `[1]` to `[4]`. */
internal val PART6_BLANK = Regex("""\[([1-4])]""")

/** The one to three documents of an exercise. Several documents get one tab each. */
@Composable
internal fun DocumentsPane(
    exercise: Exercise,
    questionIndex: Int,
    answers: Map<String, Int>,
    isRevealed: (Question) -> Boolean,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable(exercise.id) { mutableIntStateOf(0) }
    val strings = LocalStrings.current
    Column(modifier) {
        if (exercise.documents.size > 1) {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(start = 14.dp, end = 14.dp, bottom = 10.dp), Arrangement.spacedBy(8.dp)) {
                exercise.documents.forEachIndexed { index, document ->
                    DocumentTab("${index + 1}. ${strings.document(document.type)}", index == tab) { tab = index }
                }
            }
        }
        key(exercise.id, tab) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(padding)) {
                DocumentCard(exercise.documents[tab]) { match ->
                    if (exercise.part == ToeicPart.Part6) part6Blank(exercise, match.groupValues[1].toInt() - 1, questionIndex, answers, isRevealed) else null
                }
            }
        }
    }
}

@Composable
private fun DocumentTab(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = ToeclyTheme.colors
    Box(
        Modifier.pressable(
            LeafShapes.small,
            onClick,
            role = Role.Tab,
            selected = isSelected,
            color = if (isSelected) colors.select else colors.card,
            hoverColor = if (isSelected) colors.select else colors.muted,
        ).heightIn(min = 48.dp).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (isSelected) colors.onSelect else colors.ink, style = ToeclyTheme.typography.rowTitle)
    }
}

/** What a blank of Part 6 shows. The right word only appears once [isRevealed]. */
@Composable
private fun part6Blank(exercise: Exercise, index: Int, currentIndex: Int, answers: Map<String, Int>, isRevealed: (Question) -> Boolean): Blank {
    val colors = ToeclyTheme.colors
    val question = exercise.questions.getOrNull(index) ?: return Blank("${index + 1}", colors.muted, colors.ink)
    val picked = answers[question.id]?.let(question.choices::get)
    return when {
        isRevealed(question) -> Blank(question.answer, colors.ok, colors.onOk, isCurrent = index == currentIndex)
        index == currentIndex -> Blank(picked ?: "${index + 1}", colors.action, colors.onAction, isCurrent = true)
        picked != null -> Blank(picked, colors.muted, colors.ink)
        else -> Blank("${index + 1}", colors.card, colors.ink, isOutlined = true)
    }
}

/** A document as printed on the test paper. [blank] gives the content of a blank, or null to leave the text as is. */
@Composable
private fun DocumentCard(document: ExerciseDocument, blank: @Composable (MatchResult) -> Blank?) {
    val colors = ToeclyTheme.colors
    val type = ToeclyTheme.typography
    val text = remember(document) { parseDocumentText(document) }
    LeafCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 22.dp, vertical = 18.dp)) {
        SelectionContainer {
            Column {
                Text(LocalStrings.current.document(document.type), color = colors.soft, style = type.caption)
                document.title?.let {
                    Text(it, Modifier.semantics { heading() }, style = type.panelTitle.copy(fontSize = 23.sp, lineHeight = 29.sp))
                }
                if (text.header.isNotEmpty()) DocumentHeader(text.header)
                Box(Modifier.padding(top = 10.dp, bottom = 12.dp).fillMaxWidth().height(3.dp).background(colors.muted))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (paragraph in text.paragraphs) DocumentParagraph(paragraph, blank)
                    ChatMessages(text.messages)
                }
            }
        }
    }
}

@Composable
private fun DocumentHeader(lines: List<Pair<String, String>>) {
    val colors = ToeclyTheme.colors
    val style = ToeclyTheme.typography.body.copy(fontSize = 15.sp, lineHeight = 21.sp)
    Column(Modifier.padding(top = 6.dp)) {
        for ((name, value) in lines) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(name, Modifier.widthIn(min = 54.dp), colors.soft, style = style)
                Text(value, Modifier.weight(1f), colors.ink, style = style)
            }
        }
    }
}

@Composable
private fun DocumentParagraph(text: String, blank: @Composable (MatchResult) -> Blank?) {
    val style = ToeclyTheme.typography.document
    val blanks = PART6_BLANK.findAll(text).toList().associate { it.value to blank(it) }
    if (blanks.values.all { it == null }) {
        Text(text, color = ToeclyTheme.colors.ink, style = style)
    } else {
        TextWithBlanks(text, PART6_BLANK, style, blankHeight = 24.sp, minBlankWidth = 44) { blanks.getValue(it.value)!! }
    }
}

/** Bubbles of a chat: the first person on the left, the others on the right. */
@Composable
private fun ChatMessages(messages: List<ChatMessage>) {
    val colors = ToeclyTheme.colors
    val type = ToeclyTheme.typography
    val first = messages.firstOrNull()?.speaker
    for (message in messages) {
        val isFirst = message.speaker == first
        Box(Modifier.fillMaxWidth(), contentAlignment = if (isFirst) Alignment.CenterStart else Alignment.CenterEnd) {
            Column(
                Modifier.padding(start = if (isFirst) 0.dp else 28.dp, end = if (isFirst) 28.dp else 0.dp).widthIn(max = 460.dp)
                    .background(if (isFirst) colors.muted else colors.tip, leafShape(22.dp, 7.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                val content = if (isFirst) colors.ink else colors.onTip
                Text(listOfNotNull(message.speaker, message.time).joinToString("  "), color = content, style = type.tab)
                Text(message.text, color = content, style = type.document)
            }
        }
    }
}
