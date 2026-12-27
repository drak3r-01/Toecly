package com.toecly.ui.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.progress.ProgressOverview
import com.toecly.core.session.QuizSession
import com.toecly.ui.components.BigScore
import com.toecly.ui.components.JungleHeader
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.LeafRain
import com.toecly.ui.components.PartResult
import com.toecly.ui.components.ResultBranch
import com.toecly.ui.components.TodayCard
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.exercise.shortcuts
import com.toecly.ui.strings.LocalStrings

/** From this success rate a result is good, and the chameleon happy. */
internal const val GOOD_RATE = 0.7

@Composable
internal fun QuizSummary(session: QuizSession, overview: ProgressOverview, onLeave: () -> Unit) {
    val strings = LocalStrings.current
    val rate = session.correctCount.toDouble() / session.questionCount
    val isGood = rate >= GOOD_RATE
    Column(
        Modifier.fillMaxSize().shortcuts { _, key -> (key == Key.Enter).also { if (it) onLeave() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            JungleHeader {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp)) {
                    Text(strings.sessionDone, color = ToeclyTheme.colors.onJungleSoft, style = ToeclyTheme.typography.body)
                    BigScore(session.correctCount, strings.outOf(session.questionCount), size = 124)
                    Text(strings.resultMessage(rate), color = ToeclyTheme.colors.onJungleSoft, style = ToeclyTheme.typography.body.copy(fontSize = 18.sp))
                }
                ResultBranch(isGood, ChameleonSkin.Green, Modifier.padding(bottom = 42.dp))
            }
            val width = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp)
            TodayCard(overview, Modifier.sprout(RESULT_ORDER).then(width).padding(top = 16.dp), before = (overview.answeredToday - session.questionCount).coerceAtLeast(0))
            LeafCard(Modifier.sprout(RESULT_ORDER + 3).then(width).padding(vertical = 12.dp), gap = 12.dp) {
                for (part in ToeicPart.entries) {
                    val questions = session.exercises.filter { it.part == part }.flatMap { it.questions }
                    if (questions.isNotEmpty()) PartResult(part, questions.count { session.answers[it.id] == it.answerIndex }, questions.size)
                }
            }
        }
        LeafButton(
            strings.finish,
            onLeave,
            Modifier.sprout(RESULT_ORDER + 6).widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 26.dp).navigationBarsPadding(),
            enterKey = true,
        )
    }
    if (isGood) LeafRain(Modifier.fillMaxSize())
}

/** The cards of a result come after the score has been read, one after the other. */
internal const val RESULT_ORDER = 10
