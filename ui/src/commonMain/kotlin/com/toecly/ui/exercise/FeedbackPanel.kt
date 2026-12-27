package com.toecly.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.Question
import com.toecly.ui.components.Flame
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.popUp
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.strings.LocalStrings
import com.toecly.ui.strings.Strings

/** A longer answer does not fit the title: its letter is given instead. */
private const val MAX_ANSWER_IN_TITLE = 16

private fun Strings.feedbackTitle(question: Question, picked: Int?): String {
    val letter = answerLetter(question.answerIndex)
    val isShort = question.answer.length <= MAX_ANSWER_IN_TITLE
    return when (picked) {
        question.answerIndex -> right
        null -> if (isShort) unanswered(question.answer) else unansweredLetter(letter)
        else -> if (isShort) wrong(question.answer) else wrongLetter(letter)
    }
}

/**
 * Correction of the current question, with the way to go on in [actions].
 *
 * @param isAttached fills the bottom of the screen; otherwise it is a card.
 * @param rightInARow shown from [STREAK_START], as an encouragement.
 * @param flagged null when the question cannot be flagged.
 */
@Composable
internal fun FeedbackPanel(
    question: Question,
    picked: Int?,
    isAttached: Boolean,
    modifier: Modifier = Modifier,
    rightInARow: Int = 0,
    flagged: Boolean? = null,
    onToggleFlag: () -> Unit = {},
    actions: @Composable () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val type = ToeclyTheme.typography
    val isRight = picked == question.answerIndex
    val content = if (isRight) colors.onOk else colors.onBad
    Column(
        modifier.fillMaxWidth().clip(if (isAttached) LeafShapes.sheet else LeafShapes.large)
            .background(if (isRight) colors.ok else colors.bad)
            .then(if (isAttached) Modifier.navigationBarsPadding() else Modifier)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 20.dp),
    ) {
        if (rightInARow >= STREAK_START) StreakBadge(rightInARow)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                strings.feedbackTitle(question, picked),
                Modifier.weight(1f).sprout(1, x = (-20).dp, y = 0.dp).semantics { liveRegion = LiveRegionMode.Polite },
                content,
                style = type.panelTitle,
            )
            if (flagged != null) {
                IconAction(
                    if (flagged) ToeclyIcons.FlagFilled else ToeclyIcons.Flag,
                    if (flagged) strings.unflag else strings.flag,
                    onToggleFlag,
                    color = content,
                    checked = flagged,
                )
            }
        }
        Text(
            question.explanation,
            Modifier.sprout(2).heightIn(max = 170.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp),
            content,
            style = type.body.copy(fontSize = 17.sp),
        )
        Column(Modifier.sprout(3).padding(top = 14.dp)) { actions() }
    }
}

/** Right answers in a row from which they are counted out loud. */
internal const val STREAK_START = 3

/** "5 in a row", its flame growing with the count. */
@Composable
private fun StreakBadge(count: Int) {
    val colors = ToeclyTheme.colors
    Row(
        Modifier.popUp(260).padding(bottom = 6.dp).background(Color.White, leafShape(18.dp, 6.dp)).padding(start = 8.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
        Arrangement.spacedBy(6.dp),
        Alignment.CenterVertically,
    ) {
        Flame(isLit = true, Modifier.size((20 + count.coerceAtMost(10)).dp))
        Text(LocalStrings.current.rightInARow(count), color = colors.onOk, style = ToeclyTheme.typography.cardTitle)
    }
}
