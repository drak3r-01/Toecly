package com.toecly.ui.exercise

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint

/**
 * Keyboard shortcuts of a screen, given by [onKey] which tells whether it used the key. They apply
 * after the focused control had its turn, so Enter on a focused button presses that button.
 * Escape is not here: the system turns it into a "back".
 */
@Composable
internal fun Modifier.shortcuts(onKey: (Char?, Key) -> Boolean): Modifier {
    val requester = remember { FocusRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    // Keys only reach what holds the focus: take it back whenever a click elsewhere drops it.
    LaunchedEffect(hasFocus) { if (!hasFocus) requester.requestFocus() }
    return onFocusChanged { hasFocus = it.hasFocus }
        .onKeyEvent { event ->
            event.type == KeyEventType.KeyDown && onKey(event.utf16CodePoint.takeIf { it in 33..126 }?.toChar()?.lowercaseChar(), event.key)
        }
        .focusRequester(requester)
        .focusable()
}

/** A to D or 1 to 4 to answer, Enter to go on, F to flag. */
@Composable
internal fun Modifier.sessionShortcuts(onAnswer: (Int) -> Unit, onEnter: () -> Unit, onFlag: () -> Unit): Modifier =
    shortcuts { char, key ->
        when {
            char != null && char in 'a'..'d' -> onAnswer(char - 'a')
            char != null && char in '1'..'4' -> onAnswer(char - '1')
            char == 'f' -> onFlag()
            key == Key.Enter || key == Key.NumPadEnter -> onEnter()
            else -> return@shortcuts false
        }
        true
    }
