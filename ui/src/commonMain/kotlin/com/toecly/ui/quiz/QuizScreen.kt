package com.toecly.ui.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.toecly.core.ToeclyCore
import com.toecly.core.session.QuizSession
import com.toecly.core.session.SessionPlan
import com.toecly.core.settings.Settings
import com.toecly.ui.components.AnswerFeedback
import com.toecly.ui.components.BackHandler
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.EmptyState
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.components.skin
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.exercise.ExercisePane
import com.toecly.ui.exercise.FeedbackPanel
import com.toecly.ui.exercise.SessionTopBar
import com.toecly.ui.exercise.TimerLeaf
import com.toecly.ui.exercise.sessionShortcuts
import com.toecly.ui.exercise.sessionSkin
import com.toecly.ui.strings.LocalStrings
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark

/** Practice or review: each question is corrected as soon as it is answered. */
@Composable
fun QuizScreen(
    core: ToeclyCore,
    settings: Settings,
    feedback: AnswerFeedback,
    plan: SessionPlan,
    resume: Boolean,
    onLeave: () -> Unit,
    model: QuizViewModel = viewModel { QuizViewModel(core, plan, resume) },
) {
    val strings = LocalStrings.current
    when (val state = model.state) {
        QuizState.Loading -> Box(Modifier.fillMaxSize())
        is QuizState.Empty -> EmptyState(
            if (state.isError) strings.loadError else strings.noQuestion,
            text = null,
            Modifier.fillMaxSize(),
            strings.back,
            onLeave,
        )
        is QuizState.Running ->
            if (state.session.isFinished) QuizSummary(state.session, remember { core.progress.overview() }, onLeave)
            else RunningQuiz(model, state.session, settings, feedback, onLeave)
    }
}

@Composable
private fun RunningQuiz(model: QuizViewModel, session: QuizSession, settings: Settings, feedback: AnswerFeedback, onLeave: () -> Unit) {
    val strings = LocalStrings.current
    val question = session.question
    var askToLeave by remember { mutableStateOf(false) }
    val close = { if (session.answers.isEmpty()) onLeave() else askToLeave = true }
    val answer = { choice: Int -> model.answer(choice)?.let(feedback::play) ?: Unit }
    BackHandler(onBack = close)

    Column(Modifier.fillMaxSize().sessionShortcuts(answer, model::advance, model::toggleFlag).statusBarsPadding()) {
        val isRight = session.answers[question.id] == question.answerIndex
        SessionTopBar(
            session.position + 1,
            session.questionCount,
            close,
            sessionSkin(session.exercise.part, settings.mascot.skin),
            mood = if (!session.isAnswered) ChameleonMood.Calm else if (isRight) ChameleonMood.Happy else ChameleonMood.Sad,
        ) { if (settings.practiceTimer) ElapsedTime(model.start) }

        ExercisePane(
            session.exercise,
            session.questionIndex,
            session.answers,
            settings.mascot.skin,
            isRevealed = { it.id in session.answers },
            answer,
            rightInARow = session.rightInARow,
        ) { isAttached ->
            AnimatedVisibility(session.isAnswered, enter = expandVertically(ToeclyMotion.enter()), exit = ExitTransition.None) {
                FeedbackPanel(
                    question,
                    session.answers[question.id],
                    isAttached,
                    // As a card it stands off the edges, except beside a document where the column has its own margins.
                    if (isAttached || session.exercise.documents.isNotEmpty()) Modifier
                    else Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    session.rightInARow,
                    model.isFlagged,
                    model::toggleFlag,
                ) {
                    LeafButton(
                        if (session.isLastQuestion) strings.finish else strings.next,
                        model::advance,
                        Modifier.fillMaxWidth(),
                        enterKey = true,
                    )
                }
            }
        }
    }

    if (askToLeave) {
        LeafDialog(strings.leaveSessionTitle, { askToLeave = false }, strings.leaveSessionText) {
            LeafButton(strings.keepGoing, { askToLeave = false }, Modifier.fillMaxWidth())
            LeafButton(strings.leaveAndResumeLater, { model.leave(); onLeave() }, Modifier.fillMaxWidth(), ButtonKind.Secondary)
            LeafButton(strings.abandon, { model.abandon(); onLeave() }, Modifier.fillMaxWidth(), ButtonKind.Destructive)
        }
    }
}

@Composable
private fun ElapsedTime(start: TimeMark) {
    var elapsed by remember { mutableStateOf(Duration.ZERO) }
    LaunchedEffect(start) {
        while (true) {
            elapsed = start.elapsedNow()
            delay(1.seconds)
        }
    }
    TimerLeaf(elapsed, LocalStrings.current.stopwatch)
}
