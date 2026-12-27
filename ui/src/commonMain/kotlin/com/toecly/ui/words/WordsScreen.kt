package com.toecly.ui.words

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.toecly.core.ToeclyCore
import com.toecly.core.settings.Settings
import com.toecly.core.word.WordCard
import com.toecly.core.word.WordDeck
import com.toecly.core.word.WordDirection
import com.toecly.ui.components.AnswerFeedback
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.ChoiceChips
import com.toecly.ui.components.EmptyState
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.pressable
import com.toecly.ui.components.skin
import com.toecly.ui.designsystem.Chameleon
import com.toecly.ui.designsystem.ChameleonDefaults
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.exercise.SessionTopBar
import com.toecly.ui.exercise.shortcuts
import com.toecly.ui.strings.LocalStrings
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Flash cards: tap to turn, swipe right when the word is known, left to see it again later. */
@Composable
fun WordsScreen(
    core: ToeclyCore,
    settings: Settings,
    feedback: AnswerFeedback,
    onLeave: () -> Unit,
    model: WordsViewModel = viewModel { WordsViewModel(core) },
) {
    val strings = LocalStrings.current
    val deck = model.deck
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        SessionTopBar(deck?.knownCount ?: 0, deck?.totalCount ?: 0, onLeave, settings.mascot.skin)
        when {
            deck == null -> Unit
            deck.totalCount == 0 -> EmptyState(strings.loadError, null, Modifier.weight(1f).fillMaxWidth(), strings.back, onLeave)
            deck.current == null -> EmptyState(
                strings.allWordsKnown,
                strings.allWordsKnownText,
                Modifier.weight(1f).fillMaxWidth(),
                strings.restart,
                model::restart,
                ChameleonSkin.Lime,
                ChameleonMood.Happy,
            )
            else -> Deck(deck, settings.wordDirection, model::face, Modifier.weight(1f)) { isKnown ->
                feedback.tick()
                model.next(isKnown)
            }
        }
    }
}

@Composable
private fun Deck(deck: WordDeck, direction: WordDirection, onDirection: (WordDirection) -> Unit, modifier: Modifier, onNext: (Boolean) -> Unit) {
    val strings = LocalStrings.current
    val card = deck.current ?: return
    var isTurned by remember(deck.step, deck.frenchFirst) { mutableStateOf(false) }
    Column(
        modifier.widthIn(max = 560.dp).fillMaxWidth().shortcuts { _, key ->
            when (key) {
                Key.Spacebar, Key.Enter -> isTurned = !isTurned
                Key.DirectionRight -> onNext(true)
                Key.DirectionLeft -> onNext(false)
                else -> return@shortcuts false
            }
            true
        },
    ) {
        ChoiceChips(WordDirection.entries, direction, onDirection, strings::wordDirection, Modifier.padding(horizontal = 16.dp, vertical = 8.dp), height = 48.dp)
        key(deck.step) {
            SwipeCard(Modifier.weight(1f).padding(horizontal = 16.dp), onSwiped = onNext) { swipe ->
                BoxWithConstraints {
                    // On a phone on its side the word needs all the room.
                    val hasMascot = maxHeight >= 380.dp
                    TurningCard(isTurned, { isTurned = !isTurned }, front = {
                        if (deck.frenchFirst) FrenchQuestion(card, hasMascot) else EnglishQuestion(card, hasMascot)
                    }, back = {
                        if (deck.frenchFirst) EnglishAnswer(card) else FrenchAnswer(card)
                    })
                }
                SwipeStamp(swipe)
            }
        }
        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp), Arrangement.spacedBy(10.dp)) {
            LeafButton(strings.againWord, { onNext(false) }, Modifier.weight(1f), ButtonKind.Secondary)
            LeafButton(strings.knownWord, { onNext(true) }, Modifier.weight(1f))
        }
    }
}

/** Share of the width to drag before the card leaves. */
private const val SWIPE_THRESHOLD = 0.28f

/** Lets its content be thrown to the right or to the left. [content] gets how far it is: -1 to 1 at the threshold. */
@Composable
private fun SwipeCard(modifier: Modifier, onSwiped: (toRight: Boolean) -> Unit, content: @Composable (swipe: () -> Float) -> Unit) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f, Float.VectorConverter) }
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth.toFloat()
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    translationX = offset.value
                    rotationZ = offset.value / width * 12f
                }
                .pointerInput(width) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (abs(offset.value) > width * SWIPE_THRESHOLD) {
                                    val toRight = offset.value > 0
                                    offset.animateTo(if (toRight) width * 1.3f else -width * 1.3f, ToeclyMotion.enter())
                                    onSwiped(toRight)
                                } else {
                                    offset.animateTo(0f, ToeclyMotion.enter())
                                }
                            }
                        },
                        onDragCancel = { scope.launch { offset.animateTo(0f, ToeclyMotion.enter()) } },
                    ) { change, amount ->
                        change.consume()
                        scope.launch { offset.snapTo(offset.value + amount) }
                    }
                },
        ) { content { (offset.value / (width * SWIPE_THRESHOLD)).coerceIn(-1f, 1f) } }
    }
}

/** Tells what letting go will do. */
@Composable
private fun SwipeStamp(swipe: () -> Float) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    Box(Modifier.fillMaxSize().padding(24.dp).clearAndSetSemantics {}) { // the buttons say the same
        for (isKnown in listOf(true, false)) {
            Box(
                Modifier.align(if (isKnown) Alignment.TopStart else Alignment.TopEnd).graphicsLayer {
                    alpha = (if (isKnown) swipe() else -swipe()).coerceAtLeast(0f)
                    rotationZ = if (isKnown) -8f else 8f
                },
            ) {
                LeafCard(color = if (isKnown) colors.ok else colors.bad, contentColor = if (isKnown) colors.onOk else colors.onBad, shape = LeafShapes.small) {
                    Text(if (isKnown) strings.knownWord else strings.againWord, style = ToeclyTheme.typography.panelTitle)
                }
            }
        }
    }
}

/** A card with two sides, turned by a tap. */
@Composable
private fun TurningCard(isTurned: Boolean, onTurn: () -> Unit, front: @Composable ColumnScope.() -> Unit, back: @Composable ColumnScope.() -> Unit) {
    val colors = ToeclyTheme.colors
    val angle by animateFloatAsState(if (isTurned) 180f else 0f, ToeclyMotion.enter())
    val showsBack = angle > 90f
    val color = if (showsBack) colors.card else colors.tip
    Box(
        Modifier.fillMaxSize().graphicsLayer {
            rotationY = angle
            cameraDistance = 16f * density
        }.pressable(LeafShapes.hero, onTurn, color = color),
    ) {
        LeafCard(
            Modifier.fillMaxSize().graphicsLayer { if (showsBack) rotationY = 180f },
            color = Color.Transparent,
            contentColor = if (showsBack) colors.ink else colors.onTip,
            shape = LeafShapes.hero,
            padding = PaddingValues(start = 28.dp, end = 28.dp, top = 34.dp, bottom = 26.dp),
        ) { if (showsBack) back() else front() }
    }
}

@Composable
private fun ColumnScope.EnglishQuestion(card: WordCard, hasMascot: Boolean) {
    CardText(card, card.word, Modifier.weight(1f)) { Example(card) }
    Hint(LocalStrings.current.flipHint, hasMascot)
}

@Composable
private fun ColumnScope.FrenchQuestion(card: WordCard, hasMascot: Boolean) {
    CardText(card, card.french.orEmpty(), Modifier.weight(1f)) {}
    Hint(LocalStrings.current.guessEnglishHint, hasMascot)
}

@Composable
private fun ColumnScope.FrenchAnswer(card: WordCard) = CardText(card, card.french ?: card.word, Modifier.weight(1f)) { Meaning(card) }

@Composable
private fun ColumnScope.EnglishAnswer(card: WordCard) = CardText(card, card.word, Modifier.weight(1f)) { Meaning(card) }

@Composable
private fun CardText(card: WordCard, title: String, modifier: Modifier, details: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
        Text(LocalStrings.current.partOfSpeech(card.partOfSpeech), style = ToeclyTheme.typography.body.copy(fontSize = 17.sp))
        val style = ToeclyTheme.typography.word.copy(color = LocalContentColor.current)
        // One word shrinks to stay whole; several words may wrap.
        if (' ' in title.trim()) {
            Text(title, Modifier.semantics { heading() }, style = style.copy(fontSize = 42.sp, lineHeight = 46.sp))
        } else {
            BasicText(title, Modifier.semantics { heading() }, style, maxLines = 1, autoSize = TextAutoSize.StepBased(24.sp, 58.sp, 2.sp))
        }
        details()
    }
}

@Composable
private fun Meaning(card: WordCard) {
    Text(card.definition, style = ToeclyTheme.typography.prompt.copy(fontSize = 21.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold))
    Example(card)
}

/** The example sentence, with the word in bold wherever it is used in this form. */
@Composable
private fun Example(card: WordCard) {
    val text = remember(card) {
        buildAnnotatedString {
            append(card.example)
            var start = card.example.indexOf(card.word, ignoreCase = true)
            while (start >= 0) {
                addStyle(SpanStyle(fontWeight = FontWeight.Black), start, start + card.word.length)
                start = card.example.indexOf(card.word, start + card.word.length, ignoreCase = true)
            }
        }
    }
    Text(text, style = ToeclyTheme.typography.body.copy(fontSize = 21.sp, lineHeight = 30.sp))
}

@Composable
private fun ColumnScope.Hint(hint: String, hasMascot: Boolean) {
    Text(hint, style = ToeclyTheme.typography.caption)
    if (hasMascot) Chameleon(Modifier.align(Alignment.End).widthIn(max = 220.dp).fillMaxWidth(), ChameleonSkin.Pink, gaze = ChameleonDefaults.GazeBack)
}
