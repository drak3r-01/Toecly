package com.toecly.ui.exercise

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.Question
import com.toecly.ui.components.pressable
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape

private enum class AnswerState { Open, Picked, Right, Wrong, Other }

internal fun answerLetter(index: Int): Char = 'A' + index

/** @param isCorrected shows the right answer and what was picked; the answers cannot be touched any more. */
@Composable
fun AnswerList(
    question: Question,
    picked: Int?,
    isCorrected: Boolean,
    onAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(modifier.selectableGroup(), Arrangement.spacedBy(9.dp)) {
        question.choices.forEachIndexed { index, choice ->
            val state = when {
                !isCorrected -> if (index == picked) AnswerState.Picked else AnswerState.Open
                index == question.answerIndex -> AnswerState.Right
                index == picked -> AnswerState.Wrong
                else -> AnswerState.Other
            }
            Answer(answerLetter(index), choice, state, compact) { onAnswer(index) }
        }
    }
}

@Composable
private fun Answer(letter: Char, text: String, state: AnswerState, compact: Boolean, onClick: () -> Unit) {
    val colors = ToeclyTheme.colors
    val type = ToeclyTheme.typography
    val background by animateColorAsState(
        when (state) {
            AnswerState.Open, AnswerState.Picked -> colors.card
            AnswerState.Right -> colors.ok
            AnswerState.Wrong -> colors.bad
            AnswerState.Other -> colors.card.copy(alpha = 0f)
        },
        ToeclyMotion.skin(),
    )
    val content = when (state) {
        AnswerState.Open, AnswerState.Picked -> colors.ink
        AnswerState.Right -> colors.onOk
        AnswerState.Wrong -> colors.onBad
        AnswerState.Other -> colors.soft
    }
    val isOpen = state == AnswerState.Open || state == AnswerState.Picked
    val outline = if (state == AnswerState.Picked) Modifier.border(3.dp, colors.ink, LeafShapes.medium) else Modifier
    Row(
        Modifier.fillMaxWidth()
            .pressable(
                LeafShapes.medium,
                onClick,
                enabled = isOpen,
                role = Role.RadioButton,
                selected = state == AnswerState.Picked || state == AnswerState.Wrong,
                color = background,
                hoverColor = if (state == AnswerState.Open) colors.muted else background,
            )
            .then(outline)
            .heightIn(min = if (compact) 53.dp else if (state == AnswerState.Other) 52.dp else 62.dp)
            .padding(start = if (compact) 6.dp else 9.dp, end = 16.dp, top = 5.dp, bottom = 5.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically,
    ) {
        LetterTile(letter, state, compact)
        Text(
            text,
            Modifier.weight(1f),
            color = content,
            style = if (compact) type.answer.copy(fontSize = 16.sp, lineHeight = 20.sp) else type.answer,
        )
    }
}

@Composable
private fun LetterTile(letter: Char, state: AnswerState, compact: Boolean) {
    val colors = ToeclyTheme.colors
    val (background, content) = when (state) {
        AnswerState.Open -> colors.muted to colors.ink
        AnswerState.Other -> colors.muted to colors.soft
        AnswerState.Picked -> colors.ink to colors.card
        AnswerState.Right -> Color.White to colors.onOk
        AnswerState.Wrong -> colors.badStrong to colors.card
    }
    Box(
        Modifier.size(if (compact) 42.dp else 44.dp).clip(leafShape(22.dp, 7.dp)).background(background),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            AnswerState.Right -> Icon(ToeclyIcons.Check, null, Modifier.size(26.dp), content)
            AnswerState.Wrong -> Icon(ToeclyIcons.Close, null, Modifier.size(26.dp), content)
            else -> Text(letter.toString(), color = content, style = ToeclyTheme.typography.cardTitle)
        }
    }
}
