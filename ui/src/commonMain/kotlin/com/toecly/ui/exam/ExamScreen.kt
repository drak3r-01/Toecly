package com.toecly.ui.exam

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.toecly.core.ToeclyCore
import com.toecly.core.session.ExamSession
import com.toecly.core.settings.Settings
import com.toecly.ui.components.AnswerFeedback
import com.toecly.ui.components.BackHandler
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.EmptyState
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.components.skin
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.exercise.ExercisePane
import com.toecly.ui.exercise.SessionTopBar
import com.toecly.ui.exercise.TimerLeaf
import com.toecly.ui.exercise.sessionShortcuts
import com.toecly.ui.exercise.sessionSkin
import com.toecly.ui.strings.LocalStrings
import kotlin.time.Duration.Companion.minutes

/** The mock exam: free navigation between the questions, then the result and the correction. */
@Composable
fun ExamScreen(
    core: ToeclyCore,
    settings: Settings,
    feedback: AnswerFeedback,
    resume: Boolean,
    onLeave: () -> Unit,
    model: ExamViewModel = viewModel { ExamViewModel(core, resume) },
) {
    val strings = LocalStrings.current
    when (val state = model.state) {
        ExamState.Loading -> Box(Modifier.fillMaxSize())
        ExamState.Unavailable -> EmptyState(strings.loadError, null, Modifier.fillMaxSize(), strings.back, onLeave)
        is ExamState.Running -> RunningExam(model, state.session, settings, feedback, onLeave)
        is ExamState.Submitted -> ExamResult(state, settings.mascot.skin, onLeave)
    }
}

private enum class ExamDialog { Submit, Quit }

@Composable
private fun RunningExam(model: ExamViewModel, session: ExamSession, settings: Settings, feedback: AnswerFeedback, onLeave: () -> Unit) {
    val strings = LocalStrings.current
    var dialog by remember { mutableStateOf<ExamDialog?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    if (showSheet) {
        BackHandler { showSheet = false }
        AnswerSheet(
            session,
            timer = { TimeLeft(model) },
            onOpen = { index ->
                model.goTo(index)
                showSheet = false
            },
            onResume = { showSheet = false },
            onSubmit = { dialog = ExamDialog.Submit },
        )
    } else {
        BackHandler { dialog = ExamDialog.Quit }
        ExamQuestion(model, session, settings, feedback, onClose = { dialog = ExamDialog.Quit }, onOpenSheet = { showSheet = true })
    }

    val hide = { dialog = null }
    when (dialog) {
        ExamDialog.Submit -> LeafDialog(strings.submitTitle, hide, strings.submitText(session.unansweredCount, session.flagged.size)) {
            LeafButton(strings.submit, model::submit, Modifier.fillMaxWidth())
            LeafButton(strings.keepGoing, hide, Modifier.fillMaxWidth(), ButtonKind.Secondary)
        }
        ExamDialog.Quit -> QuitExamDialog(hide) {
            model.abandon()
            onLeave()
        }
        null -> Unit
    }
}

@Composable
internal fun QuitExamDialog(onDismiss: () -> Unit, onQuit: () -> Unit) {
    val strings = LocalStrings.current
    LeafDialog(strings.quitExamTitle, onDismiss, strings.quitExamText) {
        LeafButton(strings.keepGoing, onDismiss, Modifier.fillMaxWidth())
        LeafButton(strings.quit, onQuit, Modifier.fillMaxWidth(), ButtonKind.Destructive)
    }
}

/** The only part of the screen drawn again every second. */
@Composable
private fun TimeLeft(model: ExamViewModel) =
    TimerLeaf(model.timeLeft, LocalStrings.current.timeLeft, urgent = model.timeLeft <= 5.minutes)

@Composable
private fun ExamQuestion(
    model: ExamViewModel,
    session: ExamSession,
    settings: Settings,
    feedback: AnswerFeedback,
    onClose: () -> Unit,
    onOpenSheet: () -> Unit,
) {
    val entry = session.current
    val answer = { choice: Int ->
        feedback.tick()
        model.answer(choice)
    }
    // After the last question comes the answer sheet, where the exam is submitted.
    val next = { if (session.currentIndex == session.entries.lastIndex) onOpenSheet() else model.goTo(session.currentIndex + 1) }
    Column(Modifier.fillMaxSize().sessionShortcuts(answer, next, model::toggleFlag).statusBarsPadding()) {
        SessionTopBar(session.currentIndex + 1, session.entries.size, onClose, sessionSkin(entry.exercise.part, settings.mascot.skin)) {
            TimeLeft(model)
        }
        ExercisePane(
            entry.exercise,
            entry.questionIndex,
            session.answers,
            settings.mascot.skin,
            isRevealed = { false },
            answer,
        ) { isAttached ->
            ExamActions(
                session,
                onPrevious = { model.goTo(session.currentIndex - 1) },
                onToggleFlag = model::toggleFlag,
                onOpenSheet,
                next,
                if (!isAttached && entry.exercise.documents.isNotEmpty()) Modifier
                else Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            )
        }
    }
}

@Composable
private fun ExamActions(
    session: ExamSession,
    onPrevious: () -> Unit,
    onToggleFlag: () -> Unit,
    onOpenSheet: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier,
) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val isFlagged = session.current.question.id in session.flagged
    // On a sheet or on the page, these buttons need a background that differs from both.
    val background = colors.card
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        IconAction(ToeclyIcons.Previous, strings.previous, onPrevious, background = background, size = 60, enabled = session.currentIndex > 0)
        IconAction(
            if (isFlagged) ToeclyIcons.FlagFilled else ToeclyIcons.Flag,
            if (isFlagged) strings.unflag else strings.flag,
            onToggleFlag,
            color = if (isFlagged) colors.action else colors.ink,
            background = background,
            size = 60,
            checked = isFlagged,
        )
        IconAction(ToeclyIcons.Grid, strings.yourAnswers, onOpenSheet, background = background, size = 60)
        val isLast = session.currentIndex == session.entries.lastIndex
        LeafButton(if (isLast) strings.finish else strings.next, onNext, Modifier.weight(1f), enterKey = true)
    }
}
