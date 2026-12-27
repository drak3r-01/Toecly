package com.toecly.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.toecly.ui.components.DarkStatusBar
import com.toecly.ui.components.JungleLeaf
import com.toecly.ui.components.jungle
import com.toecly.ui.designsystem.Chameleon
import com.toecly.ui.designsystem.ChameleonPose
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.Wordmark
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val leaves = listOf(
    JungleLeaf(-40f, 120f, -20f, 1.6f),
    JungleLeaf(-28f, 60f, 150f, 1.5f, fromEnd = true),
    JungleLeaf(-50f, 900f, -50f, 2f),
    JungleLeaf(-48f, 880f, 215f, 1.7f, isFront = true, fromEnd = true),
    JungleLeaf(-60f, 790f, -15f, 1.1f, isFront = true),
)

/** A little more than one second: the chameleon walks in, its tongue shoots out, the name lands and its "o" blinks. */
@Composable
fun OpeningAnimation(skin: ChameleonSkin, onReveal: () -> Unit, onEnd: () -> Unit) {
    val walk = remember { Animatable(0f) }
    val name = remember { Animatable(0f) }
    val eye = remember { Animatable(1f) }
    val exit = remember { Animatable(0f) }
    val pose = remember { ChameleonPose() }
    var tongue by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        coroutineScope {
            launch { pose.walk(4, 480) }
            launch { walk.animateTo(1f, tween(480, easing = FastOutSlowInEasing)) }
            launch { name.animateTo(1f, tween(260, delayMillis = 360, easing = FastOutSlowInEasing)) }
            delay(480)
            tongue = 1f
            launch { pose.hop() }
            delay(260)
        }
        launch { pose.blink() }
        eye.animateTo(0f, tween(80))
        eye.animateTo(1f, tween(110))
        onReveal()
        exit.animateTo(1f, tween(180))
        onEnd()
    }
    DarkStatusBar()
    Column(
        Modifier.fillMaxSize().graphicsLayer { alpha = 1f - exit.value }
            .jungle(leaves, RectangleShape)
            .pointerInput(Unit) {}, // nothing behind can be touched yet
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Chameleon(
            Modifier.padding(horizontal = 20.dp).widthIn(max = 372.dp).fillMaxWidth().graphicsLayer { translationX = (walk.value - 1f) * size.width * 1.3f },
            skin,
            tongue = tongue,
            pose = pose,
            isLively = false,
        )
        Wordmark(
            Modifier.padding(horizontal = 50.dp).padding(top = 26.dp).widthIn(max = 313.dp).fillMaxWidth().graphicsLayer {
                alpha = name.value
                translationY = (1f - name.value) * 40.dp.toPx()
            },
            ToeclyTheme.colors.onJungle,
        ) { eye.value }
    }
}
