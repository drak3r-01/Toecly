package com.toecly.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.core.progress.CategoryStats
import com.toecly.core.progress.ProgressOverview
import com.toecly.core.progress.ScoreRange
import com.toecly.ui.components.BigScore
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.JungleHeader
import com.toecly.ui.components.JunglePanel
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.components.ScoreBranch
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

/** What the home screen can lead to. */
class HomeActions(
    val onContinue: () -> Unit,
    val onTrain: (CategoryStats) -> Unit,
    val onOpenWords: () -> Unit,
    val onOpenAchievements: () -> Unit,
)

/**
 * The estimated score first, then the progress behind it.
 *
 * @param nextPlanCount questions of the last practice, offered again when no session is in progress.
 */
@Composable
fun HomeTab(
    overview: ProgressOverview,
    nextPlanCount: Int?,
    wordCount: Int?,
    unlockedAchievements: Int,
    mascot: ChameleonSkin,
    actions: HomeActions,
) {
    val strings = LocalStrings.current
    var explain by remember { mutableStateOf(false) }
    val continueLabel = overview.savedQuiz?.let { strings.resume(it.answeredCount, it.questionCount) }
        ?: nextPlanCount?.let(strings::morePractice)
        ?: strings.practice
    val cards = HomeCards(overview, wordCount, unlockedAchievements, actions)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (isWide) {
                WideHome(overview, continueLabel, mascot, cards, actions, onExplain = { explain = true })
            } else {
                PhoneHome(overview, continueLabel, mascot, cards, actions, onExplain = { explain = true })
            }
        }
    }
    overview.score?.takeIf { explain }?.let { ScoreDialog(it) { explain = false } }
}

@Composable
private fun PhoneHome(
    overview: ProgressOverview,
    continueLabel: String,
    mascot: ChameleonSkin,
    cards: HomeCards,
    actions: HomeActions,
    onExplain: () -> Unit,
) {
    val strings = LocalStrings.current
    JungleHeader {
        ScoreText(overview.score, onExplain, Modifier.padding(start = 24.dp, end = 12.dp, top = 12.dp))
        // The head of the chameleon comes up beside the last line of text.
        ScoreBranch(overview.score?.middle, mascot, Modifier.overlapAbove(if (overview.score == null) 0.dp else 8.dp).fillMaxWidth().height(191.dp))
        overview.score?.let {
            Text(
                strings.estimatedTotal(it.doubled.min, it.doubled.max),
                Modifier.align(Alignment.CenterHorizontally).padding(start = 24.dp, end = 24.dp, top = 14.dp),
                ToeclyTheme.colors.onJungleSoft,
                textAlign = TextAlign.Center,
            )
        }
        LeafButton(
            continueLabel,
            actions.onContinue,
            Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 26.dp).fillMaxWidth(),
            icon = ToeclyIcons.Play,
            focusColor = ToeclyTheme.colors.onJungle,
        )
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
        Arrangement.spacedBy(12.dp),
        Alignment.CenterHorizontally,
    ) {
        val width = Modifier.widthIn(max = 640.dp).fillMaxWidth()
        cards.DailyGoal(Modifier.sprout(1).then(width))
        cards.Parts(Modifier.sprout(2).then(width))
        cards.WeakSpots(Modifier.sprout(3).then(width))
        cards.Trend(Modifier.sprout(4).then(width), maxDays = 6)
        cards.Words(Modifier.sprout(5).then(width))
        cards.Achievements(Modifier.sprout(6).then(width))
    }
}

@Composable
private fun WideHome(
    overview: ProgressOverview,
    continueLabel: String,
    mascot: ChameleonSkin,
    cards: HomeCards,
    actions: HomeActions,
    onExplain: () -> Unit,
) {
    val strings = LocalStrings.current
    Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp, bottom = 28.dp), Arrangement.spacedBy(16.dp)) {
        JunglePanel(Modifier.height(314.dp)) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.widthIn(max = 400.dp).padding(start = 34.dp, top = 30.dp)) {
                    ScoreText(overview.score, onExplain)
                    overview.score?.let { Text(strings.estimatedTotal(it.doubled.min, it.doubled.max), color = ToeclyTheme.colors.onJungleSoft) }
                    LeafButton(
                        continueLabel,
                        actions.onContinue,
                        Modifier.padding(top = 18.dp),
                        icon = ToeclyIcons.Play,
                        focusColor = ToeclyTheme.colors.onJungle,
                    )
                }
                ScoreBranch(
                    overview.score?.middle,
                    mascot,
                    Modifier.weight(1f).fillMaxWidth().height(300.dp),
                    chameleonWidth = 320.dp,
                    branchFromStart = false,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            cards.Parts(Modifier.weight(1.3f).sprout(1))
            Column(Modifier.weight(1.04f), Arrangement.spacedBy(14.dp)) {
                cards.DailyGoal(Modifier.sprout(2).fillMaxWidth())
                cards.Words(Modifier.sprout(4).fillMaxWidth())
            }
            Column(Modifier.weight(1f), Arrangement.spacedBy(14.dp)) {
                cards.WeakSpots(Modifier.sprout(3).fillMaxWidth())
                cards.Achievements(Modifier.sprout(5).fillMaxWidth())
            }
        }
        cards.Trend(Modifier.sprout(6).fillMaxWidth(), maxDays = 10, isWide = true)
    }
}

@Composable
private fun ScoreText(score: ScoreRange?, onExplain: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val body = ToeclyTheme.typography.body
    Column(modifier) {
        if (score == null) {
            Text(
                strings.noScoreTitle,
                Modifier.padding(top = 18.dp).semantics { heading() },
                colors.onJungle,
                style = ToeclyTheme.typography.screenTitle.copy(fontSize = 38.sp, lineHeight = 44.sp),
            )
            Text(strings.noScoreText, Modifier.padding(top = 6.dp, bottom = 24.dp), colors.onJungleSoft, style = body)
            return@Column
        }
        Row(Modifier.height(32.dp).wrapContentHeight(unbounded = true), verticalAlignment = Alignment.CenterVertically) {
            Text(strings.estimatedScore, color = colors.onJungleSoft, style = body)
            IconAction(ToeclyIcons.Info, strings.aboutScore, onExplain, color = colors.onJungleSoft)
        }
        BigScore(score.middle, strings.outOf495)
    }
}

/** Draws the content [height] higher, over what comes before it. */
private fun Modifier.overlapAbove(height: Dp): Modifier = layout { measurable, constraints ->
    val content = measurable.measure(constraints)
    layout(content.width, content.height - height.roundToPx()) { content.place(0, -height.roundToPx()) }
}

@Composable
private fun ScoreDialog(score: ScoreRange, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    LeafDialog(strings.estimatedRange(score.min, score.max), onDismiss, strings.scoreExplained) {
        LeafButton(strings.close, onDismiss, Modifier.fillMaxWidth())
    }
}
