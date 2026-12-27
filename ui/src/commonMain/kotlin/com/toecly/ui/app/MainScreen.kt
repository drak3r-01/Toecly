package com.toecly.ui.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.toecly.core.ToeclyCore
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.SessionPlan
import com.toecly.core.settings.Settings
import com.toecly.ui.achievements.NewAchievementsDialog
import com.toecly.ui.components.BackHandler
import com.toecly.ui.components.skin
import com.toecly.ui.designsystem.LocalAttention
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.exam.ExamTab
import com.toecly.ui.home.HomeActions
import com.toecly.ui.home.HomeTab
import com.toecly.ui.practice.PracticeTab
import com.toecly.ui.quiz.reviewableQuestionIds
import com.toecly.ui.review.ReviewTab
import com.toecly.ui.settings.SettingsTab

/** The five tabs, with their bar at the bottom of a phone or on the side of a wide window. */
@Composable
fun MainScreen(core: ToeclyCore, settings: Settings, navigator: Navigator) {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    val tabStates = rememberSaveableStateHolder()
    BackHandler(enabled = tab != Tab.Home) { tab = Tab.Home }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val content: @Composable (Modifier) -> Unit = { modifier ->
            AnimatedContent(
                tab,
                modifier,
                // The new tab comes from the side where it is in the bar.
                transitionSpec = {
                    val side = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(ToeclyMotion.enter()) { side * it / 5 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(ToeclyMotion.enter()) { -side * it / 5 } + fadeOut(tween(120)))
                },
            ) { shown -> tabStates.SaveableStateProvider(shown) { TabContent(shown, core, settings, navigator) { tab = it } } }
        }
        if (maxWidth >= 720.dp) {
            Row(Modifier.fillMaxSize()) {
                SideBar(tab) { tab = it }
                content(Modifier.weight(1f))
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                content(Modifier.weight(1f))
                BottomBar(tab) { tab = it }
            }
        }
    }
    NewAchievements(core)
}

/** Looks for new achievements each time the tabs come back on screen, so after each session. */
@Composable
private fun NewAchievements(core: ToeclyCore) {
    var fresh by remember { mutableStateOf(core.progress.takeNewAchievements()) }
    if (fresh.isNotEmpty() && LocalAttention.current.isCurtainUp) NewAchievementsDialog(fresh) { fresh = emptyList() }
}

@Composable
private fun TabContent(tab: Tab, core: ToeclyCore, settings: Settings, navigator: Navigator, onTab: (Tab) -> Unit) {
    val progress = core.progress
    val revision by progress.revision.collectAsState()
    val mascot = settings.mascot.skin
    val startPractice = { plan: SessionPlan.Practice ->
        progress.rememberPractice(plan)
        navigator.open(Route.Quiz(plan))
    }
    val questionCounts by produceState<Map<ToeicPart, Int>?>(null) { value = runCatching { core.bank.countQuestions() }.getOrNull() }
    val wordCount by produceState<Int?>(null) { value = runCatching { core.wordCards().size }.getOrNull() }
    when (tab) {
        Tab.Home -> {
            val overview = remember(revision) { progress.overview() }
            val lastPlan = remember(revision) { progress.lastPracticePlan }
            HomeTab(
                overview,
                lastPlan?.questionCount,
                wordCount,
                remember(revision) { progress.achievements().size },
                mascot,
                HomeActions(
                    onContinue = {
                        val saved = overview.savedQuiz
                        when {
                            saved != null -> navigator.open(Route.Quiz(saved.plan, resume = true))
                            lastPlan != null -> startPractice(lastPlan)
                            else -> onTab(Tab.Practice)
                        }
                    },
                    onTrain = { spot -> startPractice(SessionPlan.Practice(setOf(spot.part), SessionPlan.DEFAULT_QUESTION_COUNT, spot.category)) },
                    onOpenWords = { navigator.open(Route.Words) },
                    onOpenAchievements = { navigator.open(Route.Achievements) },
                ),
            )
        }
        Tab.Practice -> PracticeTab(
            remember { progress.lastPracticePlan },
            questionCounts,
            settings.practiceTimer,
            { on -> core.settings.update { it.copy(practiceTimer = on) } },
            remember(revision) { progress.knownWordIds.size },
            wordCount,
            { navigator.open(Route.Words) },
            startPractice,
        )
        Tab.Exam -> ExamTab(
            remember(revision) { progress.savedExam != null },
            questionCounts,
            mascot,
            onStart = { navigator.open(Route.Exam(resume = false)) },
            onResume = { navigator.open(Route.Exam(resume = true)) },
            onDiscard = progress::discardExam,
        )
        Tab.Review -> {
            val missed by produceState<Int?>(null, revision) { value = runCatching { core.reviewableQuestionIds().size }.getOrDefault(0) }
            ReviewTab(missed, mascot, { navigator.open(Route.Quiz(it)) }, { onTab(Tab.Practice) })
        }
        Tab.Settings -> SettingsTab(
            settings,
            core.settings::update,
            remember(revision) { progress.dailyTarget },
            progress::setDailyTarget,
            progress::reset,
        )
    }
}
