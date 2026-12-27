package com.toecly.ui.exercise

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.toecly.core.exercise.Question
import com.toecly.ui.components.LeafBurst
import com.toecly.ui.components.bounceOn
import com.toecly.ui.components.edge
import com.toecly.ui.components.leafBurst
import com.toecly.ui.components.popUp
import com.toecly.ui.components.pressable
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape

private enum class AnswerState { Open, Picked, Right, Wrong, Other }

internal fun answerLetter(index: Int): Char = 'A' + index

/**
 * @param isCorrected shows the right answer and what was picked; the answers cannot be touched any more.
 * @param onPlaced gives the place of each answer on screen.
 */
@Composable
fun AnswerList(
    question: Question,
    picked: Int?,
    isCorrected: Boolean,
    onAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onPlaced: (Int, LayoutCoordinates) -> Unit = { _, _ -> },
) {
    Column(modifier.selectableGroup(), Arrangement.spacedBy(9.dp)) {
        question.choices.forEachIndexed { index, choice ->
            val state = when {
                !isCorrected -> if (index == picked) AnswerState.Picked else AnswerState.Open
                index == question.answerIndex -> AnswerState.Right
                index == picked -> AnswerState.Wrong
                else -> AnswerState.Other
            }
            Answer(
                answerLetter(index),
                choice,
                state,
                compact,
                // The leaves thrown by the right answer fly over the other ones.
                Modifier.zIndex(if (state == AnswerState.Right) 1f else 0f).onPlaced { onPlaced(index, it) }.sprout(index + 1, x = 44.dp, y = 0.dp),
                isCaught = state == AnswerState.Right && index == picked,
            ) { onAnswer(index) }
        }
    }
}

@Composable
private fun Answer(letter: Char, text: String, state: AnswerState, compact: Boolean, modifier: Modifier, isCaught: Boolean, onClick: () -> Unit) {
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
    val burst = remember { LeafBurst() }
    val wasOpen = remember { state == AnswerState.Open || state == AnswerState.Picked }
    val isLively = LocalIsLively.current
    LaunchedEffect(isCaught) { if (isCaught && wasOpen && isLively) burst.play() }
    // The other answers step back once the right one is known.
    val presence by animateFloatAsState(if (state == AnswerState.Other) 0.96f else 1f, ToeclyMotion.enter())
    val isOpen = state == AnswerState.Open || state == AnswerState.Picked
    val outline = if (state == AnswerState.Picked) Modifier.border(3.dp, colors.ink, LeafShapes.medium) else Modifier
    Row(
        modifier.leafBurst(burst, x = 0.12f).bounceOn(state == AnswerState.Right, strength = 1.4f)
            .graphicsLayer {
                scaleX = presence
                scaleY = presence
            }
            .fillMaxWidth()
            .pressable(
                LeafShapes.medium,
                onClick,
                enabled = isOpen,
                role = Role.RadioButton,
                selected = state == AnswerState.Picked || state == AnswerState.Wrong,
                color = background,
                hoverColor = if (state == AnswerState.Open) lerp(colors.card, colors.muted, 0.5f) else background,
                edge = if (state == AnswerState.Other) Color.Transparent else if (isOpen) colors.line else background.edge(),
            )
            .then(outline)
            .heightIn(min = if (compact) 50.dp else if (state == AnswerState.Other) 52.dp else 60.dp)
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
        Modifier.bounceOn(state, strength = 6f).size(if (compact) 40.dp else 44.dp).clip(leafShape(22.dp, 7.dp)).background(background),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            AnswerState.Right -> Icon(ToeclyIcons.Check, null, Modifier.popUp(80).size(26.dp), content)
            AnswerState.Wrong -> Icon(ToeclyIcons.Close, null, Modifier.popUp(80).size(26.dp), content)
            else -> Text(letter.toString(), color = content, style = ToeclyTheme.typography.cardTitle)
        }
    }
}
