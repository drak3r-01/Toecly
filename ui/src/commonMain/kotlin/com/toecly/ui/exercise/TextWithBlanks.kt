package com.toecly.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.components.bounceOn
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape

/** What fills a blank of the text: a word, a number or nothing. The text scrolls to the current blank. */
internal data class Blank(
    val label: String,
    val color: Color,
    val contentColor: Color,
    val isOutlined: Boolean = false,
    val isCurrent: Boolean = false,
)

/** Beyond this, a blank holds a whole sentence: it is highlighted in the text, since a leaf cannot wrap. */
private const val MAX_LEAF_LENGTH = 26

/**
 * Text whose blanks, found with [pattern], are leaves in the line.
 *
 * @param blank what to show for a match of [pattern].
 */
@Composable
internal fun TextWithBlanks(
    text: String,
    pattern: Regex,
    style: TextStyle,
    blankHeight: TextUnit,
    minBlankWidth: Int,
    modifier: Modifier = Modifier,
    blank: (MatchResult) -> Blank,
) {
    val matches = remember(text, pattern) { pattern.findAll(text).toList() }
    if (matches.isEmpty()) return Text(text, modifier, ToeclyTheme.colors.ink, style = style)

    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val leaves = mutableMapOf<String, InlineTextContent>()
    val annotated = buildAnnotatedString {
        var end = 0
        matches.forEachIndexed { index, match ->
            append(text.substring(end, match.range.first))
            end = match.range.last + 1
            val content = blank(match)
            if (content.label.length > MAX_LEAF_LENGTH) {
                withStyle(SpanStyle(content.contentColor, background = content.color)) { append(content.label) }
            } else {
                val id = "blank$index"
                val width = with(density) { measurer.measure(content.label, style, maxLines = 1).size.width.toDp() + 24.dp }
                appendInlineContent(id, content.label.ifEmpty { "____" })
                leaves[id] = InlineTextContent(
                    with(density) { Placeholder(maxOf(width, minBlankWidth.dp).toSp(), blankHeight, PlaceholderVerticalAlign.TextCenter) },
                ) { BlankLeaf(content, style) }
            }
        }
        append(text.substring(end))
    }
    Text(annotated, modifier, ToeclyTheme.colors.ink, inlineContent = leaves, style = style)
}

@Composable
private fun BlankLeaf(blank: Blank, style: TextStyle) {
    val shape = leafShape(19.dp, 6.dp)
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(blank.isCurrent) { if (blank.isCurrent) requester.bringIntoView() }
    Box(
        Modifier.fillMaxSize().bringIntoViewRequester(requester).bounceOn(blank.label, strength = 4f).clip(shape).then(
            if (blank.isOutlined) Modifier.border(2.dp, blank.contentColor, shape) else Modifier.background(blank.color),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(blank.label, color = blank.contentColor, style = style.copy(lineHeight = 1.sp * style.fontSize.value * 1.2f), maxLines = 1, softWrap = false)
    }
}
