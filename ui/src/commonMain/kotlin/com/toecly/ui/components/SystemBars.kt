package com.toecly.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.staticCompositionLocalOf

/** How many visible screens draw a dark header under the status bar. More than one during a transition. */
internal val LocalDarkHeaders = staticCompositionLocalOf<MutableIntState> { error("LocalDarkHeaders is missing") }

/** While shown, the status bar gets light icons whatever the theme. */
@Composable
internal fun DarkStatusBar() {
    val headers = LocalDarkHeaders.current
    DisposableEffect(headers) {
        headers.intValue++
        onDispose { headers.intValue-- }
    }
}
