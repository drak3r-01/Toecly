package com.toecly.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.toecly.core.progress.ReadingScore
import com.toecly.ui.designsystem.BranchColor
import com.toecly.ui.designsystem.Chameleon
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape

private val headerLeaves = listOf(
    JungleLeaf(-40f, 110f, -20f, 1.6f),
    JungleLeaf(-33f, 40f, 150f, 1.5f, fromEnd = true),
    JungleLeaf(162f, 430f, -30f, 1.3f, fromEnd = true),
)

private val panelLeaves = listOf(
    JungleLeaf(-40f, 150f, -20f, 1.8f),
    JungleLeaf(620f, 60f, 150f, 1.7f),
    JungleLeaf(500f, 360f, 200f, 1.6f, isFront = true),
)

/** Dark header attached to the top of a phone screen, under the status bar. */
@Composable
fun JungleHeader(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    DarkStatusBar()
    Column(modifier.fillMaxWidth().jungle(headerLeaves, LeafShapes.header).statusBarsPadding(), content = content)
}

/** The same as a panel, for a wide window. */
@Composable
fun JunglePanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth().jungle(panelLeaves, LeafShapes.hero)) { content() }
}

/** A number shown as large as the design allows, such as "365 out of 495". */
@Composable
fun BigScore(number: String, outOf: String, modifier: Modifier = Modifier, size: Int = 104) {
    // Already huge: it does not grow with the text size, or it would not fit.
    val density = LocalDensity.current
    val style = with(density) { ToeclyTheme.typography.score.copy(fontSize = size.dp.toSp(), lineHeight = (size * 0.94f).dp.toSp(), letterSpacing = (-1).sp) }
    val small = with(density) { ToeclyTheme.typography.panelTitle.copy(fontSize = 28.dp.toSp()) }
    // The font keeps a lot of space above and below its digits: let it spill out.
    Row(modifier.padding(bottom = 6.dp).height((size * 0.94f).dp).wrapContentHeight(unbounded = true).clearAndSetSemantics { contentDescription = "$number $outOf" }) {
        Text(number, Modifier.alignByBaseline(), ToeclyTheme.colors.onJungle, style = style, maxLines = 1)
        BasicText(
            outOf,
            Modifier.alignByBaseline().padding(start = 12.dp),
            small.copy(color = ToeclyTheme.colors.fill),
            maxLines = 1,
            autoSize = with(density) { TextAutoSize.StepBased(16.dp.toSp(), small.fontSize, 1.dp.toSp()) },
        )
    }
}

private const val STEP = 50

/**
 * The chameleon on its branch: the higher the [score], the further it stands. Its tongue reaches for
 * the next step of 50 points. Without a score it waits at the start.
 */
@Composable
fun ScoreBranch(score: Int?, skin: ChameleonSkin, modifier: Modifier = Modifier, chameleonWidth: Dp = 262.dp, branchFromStart: Boolean = true) {
    val colors = ToeclyTheme.colors
    // It walks in the first time only, not each time the tab is opened again.
    var hasWalked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasWalked = true }
    val share by animateFloatAsState(if (hasWalked) (score ?: 0).toFloat() / ReadingScore.MAX else 0f, ToeclyMotion.walk())
    BoxWithConstraints(modifier) {
        val width = min(chameleonWidth, maxWidth - LEAF - MARGIN)
        val travel = maxWidth - LEAF - MARGIN - width
        val x = travel * share
        val feet = 14.dp
        val branch = Modifier.align(Alignment.BottomStart).height(18.dp)
        if (branchFromStart) {
            Box(branch.width(maxWidth - 34.dp).background(BranchColor, RoundedCornerShape(topEnd = 12.dp, bottomEnd = 4.dp)))
        } else {
            Box(branch.padding(start = 20.dp).fillMaxWidth().background(BranchColor, RoundedCornerShape(topStart = 4.dp, bottomStart = 12.dp)))
        }
        val hasNextStep = score != null && score < ReadingScore.MAX
        Chameleon(Modifier.align(Alignment.BottomStart).offset(x, -feet).width(width), skin, tongue = if (hasNextStep && hasWalked) 1f else 0f)
        if (hasNextStep) {
            // At the tip of the tongue, which is drawn 118 units down the 400 x 270 canvas.
            val tip = width * (270 - 118) / 400f
            Box(
                Modifier.align(Alignment.BottomStart).offset(x + width - 2.dp, -(feet + tip - 40.dp)).size(LEAF)
                    .background(colors.select, leafShape(32.dp, 10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                val next = ((score / STEP + 1) * STEP).coerceAtMost(ReadingScore.MAX)
                val style = with(LocalDensity.current) { ToeclyTheme.typography.button.copy(fontSize = 22.dp.toSp()) }
                Text("$next", color = colors.onSelect, style = style)
            }
        }
    }
}

private val LEAF = 62.dp
private val MARGIN = 26.dp

/** The chameleon happy or calm at the end of a branch, under a result. */
@Composable
fun ResultBranch(isGood: Boolean, skin: ChameleonSkin, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().height(176.dp)) {
        Box(Modifier.align(Alignment.BottomStart).width(maxWidth - 34.dp).height(18.dp).background(BranchColor, RoundedCornerShape(topEnd = 12.dp, bottomEnd = 4.dp)))
        Chameleon(
            Modifier.align(Alignment.BottomEnd).offset(x = (-20).dp, y = (-14).dp).width(232.dp),
            if (isGood) ChameleonSkin.Lime else skin,
            if (isGood) ChameleonMood.Happy else ChameleonMood.Calm,
        )
    }
}
