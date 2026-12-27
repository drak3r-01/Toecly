package com.toecly.ui.review

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.toecly.core.session.SessionPlan
import com.toecly.ui.components.ChameleonOnBranch
import com.toecly.ui.components.EmptyState
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.ScreenTitle
import com.toecly.ui.components.TabPage
import com.toecly.ui.components.rememberGain
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.practice.QuestionCountPicker
import com.toecly.ui.strings.LocalStrings
import kotlin.math.roundToInt

/** The questions missed so far. [missedCount] is null while the questions load. */
@Composable
fun ReviewTab(missedCount: Int?, mascot: ChameleonSkin, onStart: (SessionPlan.Review) -> Unit, onPractice: () -> Unit) {
    val strings = LocalStrings.current
    var count by rememberSaveable { mutableIntStateOf(SessionPlan.DEFAULT_QUESTION_COUNT) }
    if (missedCount == null || missedCount == 0) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp, vertical = 6.dp)) {
            ScreenTitle(strings.review)
            if (missedCount == 0) {
                EmptyState(strings.nothingToReview, strings.nothingToReviewText, Modifier.weight(1f).fillMaxWidth(), strings.practice, onPractice)
            }
        }
        return
    }
    TabPage(strings.review, actions = { LeafButton(strings.start, { onStart(SessionPlan.Review(count)) }, Modifier.fillMaxWidth()) }) {
        LeafCard(Modifier.sprout(1).fillMaxWidth()) {
            val shown by rememberGain(missedCount.toFloat())
            Text("${shown.roundToInt()}", style = ToeclyTheme.typography.word)
            Text(strings.questionsToReview(missedCount), style = ToeclyTheme.typography.cardTitle)
            Text(strings.reviewHint, color = ToeclyTheme.colors.soft)
            ChameleonOnBranch(mascot, ChameleonMood.Calm, 190.dp, Modifier.align(Alignment.End).padding(top = 6.dp))
        }
        QuestionCountPicker(count, Modifier.sprout(2)) { count = it }
    }
}
