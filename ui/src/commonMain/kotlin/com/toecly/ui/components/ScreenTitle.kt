package com.toecly.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.toecly.ui.designsystem.ToeclyTheme

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 4.dp).semantics { heading() }, style = ToeclyTheme.typography.screenTitle)

/** A titled column of cards that scrolls, with [actions] kept at the bottom. */
@Composable
fun TabPage(title: String, actions: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        val width = Modifier.widthIn(max = 640.dp).fillMaxWidth()
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(width.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp), Arrangement.spacedBy(12.dp)) {
                ScreenTitle(title, Modifier.sprout(x = (-24).dp, y = 0.dp))
                content()
            }
        }
        if (actions != null) Column(width.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) { actions() }
    }
}
