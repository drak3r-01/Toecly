package com.toecly.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.ChoiceChips
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

private val PRESETS = listOf(5, 10, 20, 30)
private const val MAX_COUNT = 200

/** Usual numbers of questions, and a last chip to type another one. */
@Composable
fun QuestionCountPicker(count: Int, modifier: Modifier = Modifier, onChange: (Int) -> Unit) {
    val strings = LocalStrings.current
    var isTyping by remember { mutableStateOf(false) }
    val custom = count.takeIf { it !in PRESETS }
    Column(modifier, Arrangement.spacedBy(12.dp)) {
        Text(strings.questionCount, Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp).semantics { heading() }, style = ToeclyTheme.typography.cardTitle)
        // The last option stands for "another number": null, or the number typed.
        ChoiceChips(
            PRESETS + custom,
            count,
            { if (it != null && it in PRESETS) onChange(it) else isTyping = true },
            { it?.toString() ?: "…" },
            description = { if (it == null) strings.otherCount else strings.questions(it) },
        )
    }
    if (isTyping) {
        CountDialog(count, { isTyping = false }) {
            onChange(it)
            isTyping = false
        }
    }
}

@Composable
private fun CountDialog(count: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val focus = remember { FocusRequester() }
    val field = rememberTextFieldState("$count", TextRange(0, "$count".length))
    val typed = field.text.toString().toIntOrNull()?.takeIf { it in 1..MAX_COUNT }
    LaunchedEffect(Unit) { focus.requestFocus() }
    LeafDialog(strings.questionCount, onDismiss, strings.customCount(MAX_COUNT)) {
        BasicTextField(
            field,
            Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = strings.questionCount },
            inputTransformation = { if (length > 3 || !asCharSequence().all(Char::isDigit)) revertAllChanges() },
            textStyle = ToeclyTheme.typography.panelTitle.copy(color = colors.ink, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            onKeyboardAction = { typed?.let(onConfirm) },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(colors.ink),
            decorator = { input ->
                Box(Modifier.background(colors.muted, LeafShapes.medium).heightIn(min = 60.dp).padding(horizontal = 18.dp), Alignment.Center) { input() }
            },
        )
        LeafButton(strings.save, { typed?.let(onConfirm) }, Modifier.fillMaxWidth(), enabled = typed != null)
        LeafButton(strings.cancel, onDismiss, Modifier.fillMaxWidth(), ButtonKind.Secondary)
    }
}
