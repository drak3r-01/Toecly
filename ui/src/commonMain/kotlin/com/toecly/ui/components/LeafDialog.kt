package com.toecly.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.toecly.ui.designsystem.ToeclyTheme

/** A title, what is at stake in [text], then [content]: usually two buttons, one under the other. */
@Composable
fun LeafDialog(title: String, onDismiss: () -> Unit, text: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismiss, DialogProperties()) {
        LeafCard(Modifier.sprout(y = 60.dp, scale = 0.8f).widthIn(max = 380.dp).fillMaxWidth(), padding = PaddingValues(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 18.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(title, Modifier.semantics { heading() }, style = ToeclyTheme.typography.panelTitle)
                if (text != null) Text(text, Modifier.padding(top = 6.dp), ToeclyTheme.colors.soft)
                Column(Modifier.padding(top = 18.dp), Arrangement.spacedBy(8.dp), content = content)
            }
        }
    }
}
