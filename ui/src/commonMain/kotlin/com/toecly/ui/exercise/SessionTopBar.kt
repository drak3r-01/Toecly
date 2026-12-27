package com.toecly.ui.exercise

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.components.IconAction
import com.toecly.ui.components.LeafBurst
import com.toecly.ui.components.bounceOn
import com.toecly.ui.components.leafBurst
import com.toecly.ui.designsystem.BranchColor
import com.toecly.ui.designsystem.ChameleonHead
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonPose
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlinx.coroutines.launch

/** Top of a session: close button, chameleon walking along its branch, position, and an optional [timer]. */
@Composable
fun SessionTopBar(
    position: Int,
    total: Int,
    onClose: () -> Unit,
    skin: ChameleonSkin,
    modifier: Modifier = Modifier,
    mood: ChameleonMood = ChameleonMood.Calm,
    timer: @Composable () -> Unit = {},
) {
    val strings = LocalStrings.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 10.dp, end = 20.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically,
    ) {
        IconAction(ToeclyIcons.Close, strings.close, onClose)
        Branch(if (total == 0) 0f else position.toFloat() / total, skin, mood, Modifier.weight(1f))
        timer()
        val description = strings.questionPosition(position, total)
        Text(
            "$position/$total",
            Modifier.bounceOn(position, strength = 4f).clearAndSetSemantics { contentDescription = description },
            style = ToeclyTheme.typography.cardTitle.copy(fontSize = 20.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun Branch(fraction: Float, skin: ChameleonSkin, mood: ChameleonMood, modifier: Modifier) {
    val walked by animateFloatAsState(fraction.coerceIn(0f, 1f), ToeclyMotion.walk())
    val track = ToeclyTheme.colors.muted
    val pose = remember { ChameleonPose() }
    val burst = remember { LeafBurst() }
    val isLively = LocalIsLively.current
    val hasStarted = remember { booleanArrayOf(false) }
    LaunchedEffect(fraction, mood) {
        // Nothing to celebrate when the session opens.
        val isMove = hasStarted[0]
        hasStarted[0] = true
        if (!isMove || !isLively) return@LaunchedEffect
        if (mood == ChameleonMood.Happy) launch { burst.play(8) }
        if (mood == ChameleonMood.Sad) pose.droop() else pose.hop(height = 14f)
    }
    Box(
        modifier.height(HEAD_SIZE).offset(y = (-5).dp).drawBehind {
            val top = 24.dp.toPx()
            val thickness = 14.dp.toPx()
            val radius = CornerRadius(thickness / 2)
            drawRoundRect(track, Offset(0f, top), Size(size.width, thickness), radius)
            val tip = maxOf(size.width * walked, thickness)
            drawRoundRect(BranchColor, Offset(0f, top), Size(tip, thickness), radius)
            val shine = 3.dp.toPx()
            if (tip > thickness * 2) drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(thickness / 2, top + shine), Size(tip - thickness, shine), CornerRadius(shine / 2))
        },
    ) {
        // The head sits on the tip of the brown part.
        Box(Modifier.fillMaxWidth().layout { measurable, constraints ->
            val head = measurable.measure(constraints.copy(minWidth = 0))
            layout(constraints.maxWidth, head.height) {
                head.place((constraints.maxWidth * walked).roundToInt() - head.width / 2, 0)
            }
        }) { ChameleonHead(Modifier.leafBurst(burst).size(HEAD_SIZE), skin, mood, pose) }
    }
}

private val HEAD_SIZE = 44.dp

/** Time spent or left, in its pink leaf. Turns coral when the time is [urgent]. */
@Composable
fun TimerLeaf(time: Duration, description: String, modifier: Modifier = Modifier, urgent: Boolean = false) {
    val colors = ToeclyTheme.colors
    val content by animateColorAsState(if (urgent) colors.onBad else colors.onTip)
    val background by animateColorAsState(if (urgent) colors.bad else colors.tip)
    Row(
        modifier.bounceOn(urgent, strength = 9f).clip(LeafShapes.small).background(background).padding(horizontal = 12.dp, vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = "$description ${formatClock(time)}" },
        Arrangement.spacedBy(5.dp),
        Alignment.CenterVertically,
    ) {
        Icon(ToeclyIcons.Timer, null, Modifier.size(20.dp), content)
        Text(formatClock(time), color = content, style = ToeclyTheme.typography.cardTitle.copy(fontSize = 20.sp), maxLines = 1)
    }
}

/** "mm:ss", or "h:mm:ss" from one hour. A negative duration shows as zero. */
internal fun formatClock(duration: Duration): String = duration.coerceAtLeast(Duration.ZERO).toComponents { hours, minutes, seconds, _ ->
    val minutesAndSeconds = "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    if (hours > 0) "$hours:$minutesAndSeconds" else minutesAndSeconds
}
