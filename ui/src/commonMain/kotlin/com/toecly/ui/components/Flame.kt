package com.toecly.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyIcons
import com.toecly.ui.designsystem.ToeclyTheme
import kotlin.math.PI
import kotlin.math.sin

/** The flame of the streak: grey until today's goal is reached, then it catches fire and flickers for a while. */
@Composable
fun Flame(isLit: Boolean, modifier: Modifier = Modifier) {
    val color by animateColorAsState(if (isLit) Color(0xFFFF7A2F) else ToeclyTheme.colors.soft, tween(400))
    val fire = remember { Animatable(0f) }
    val isLively = LocalIsLively.current
    LaunchedEffect(isLit) { if (isLit && isLively) fire.animateTo(1f, tween(2_600, easing = LinearEasing)) }
    Icon(
        ToeclyIcons.Flame,
        null,
        modifier.bounceOn(isLit, strength = 12f).graphicsLayer {
            val heat = sin(fire.value * PI.toFloat())
            transformOrigin = TransformOrigin(0.5f, 1f)
            scaleY = 1f + sin(fire.value * 47f) * 0.13f * heat
            scaleX = 1f - sin(fire.value * 47f) * 0.06f * heat
            rotationZ = sin(fire.value * 29f) * 5f * heat
        },
        color,
    )
}
