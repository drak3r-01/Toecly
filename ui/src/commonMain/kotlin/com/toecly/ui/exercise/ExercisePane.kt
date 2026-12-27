package com.toecly.ui.exercise

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.toecly.core.exercise.Exercise
import com.toecly.core.exercise.PART5_BLANK
import com.toecly.core.exercise.Question
import com.toecly.core.exercise.ToeicPart
import com.toecly.ui.components.skin
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.CANVAS_HEIGHT
import com.toecly.ui.designsystem.CANVAS_WIDTH
import com.toecly.ui.designsystem.CanvasPlace
import com.toecly.ui.designsystem.Chameleon
import com.toecly.ui.designsystem.ChameleonDefaults
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonPose
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.MOUTH
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.platform.LocalPlatform
import com.toecly.ui.strings.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Skin of the chameleon during a session: the user's in Part 5, the part's otherwise. */
internal fun sessionSkin(part: ToeicPart, mascot: ChameleonSkin) = if (part == ToeicPart.Part5) mascot else part.skin

private val SPLIT_WIDTH = 960.dp

/**
 * One question of any part, laid out for the space available: a sentence alone (Part 5), or documents
 * with their question under them on a phone and beside them on a wide window.
 *
 * @param isRevealed whether the right answer of a question may be shown.
 * @param rightInARow how good the last answers were, for the chameleon to show it.
 * @param panel what comes under the answers: the correction, or the exam buttons. Its parameter tells
 * whether it is attached to the bottom of the screen.
 */
@Composable
internal fun ExercisePane(
    exercise: Exercise,
    questionIndex: Int,
    answers: Map<String, Int>,
    mascot: ChameleonSkin,
    isRevealed: (Question) -> Boolean,
    onAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier,
    rightInARow: Int = 0,
    panel: @Composable (isAttached: Boolean) -> Unit,
) {
    val question = exercise.questions[questionIndex]
    val places = remember(question.id) { arrayOfNulls<LayoutCoordinates>(question.choices.size) }
    val view = QuestionView(question, answers[question.id], isRevealed(question), sessionSkin(exercise.part, mascot), rightInARow, places, onAnswer)
    BoxWithConstraints(modifier.fillMaxSize()) {
        val isLowScreen = maxWidth >= 600.dp && maxHeight < 480.dp // a phone on its side
        val documents: @Composable (PaddingValues, Modifier) -> Unit = { padding, paneModifier ->
            DocumentsPane(exercise, questionIndex, answers, isRevealed, padding, paneModifier)
        }
        when {
            exercise.documents.isEmpty() -> SentenceLayout(view, isAttached = maxWidth < 720.dp, panel)
            maxWidth >= SPLIT_WIDTH || isLowScreen -> SplitLayout(view, documents, panel)
            else -> SheetLayout(view, maxHeight, documents, panel)
        }
    }
}

/** The current question and how to show it. */
private class QuestionView(
    val question: Question,
    val picked: Int?,
    val isCorrected: Boolean,
    val skin: ChameleonSkin,
    val rightInARow: Int,
    /** Where each answer is on screen, for the tongue to reach it. */
    val places: Array<LayoutCoordinates?>,
    val onAnswer: (Int) -> Unit,
) {
    val isRight = picked == question.answerIndex
}

// ---- Part 5 ----

@Composable
private fun SentenceLayout(view: QuestionView, isAttached: Boolean, panel: @Composable (Boolean) -> Unit) {
    val width = if (isAttached) Modifier.fillMaxWidth() else Modifier.widthIn(max = 640.dp).fillMaxWidth()
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.weight(1f).then(width)) {
            val height = maxHeight
            Column(Modifier.verticalScroll(rememberQuestionScroll(view)).heightIn(min = height)) {
                key(view.question.id) { Sentence(view, Modifier.sprout().padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 8.dp)) }
                ChameleonStage(view, Modifier.weight(1f).fillMaxWidth().offset(y = 6.dp).zIndex(1f), Alignment.BottomCenter)
                key(view.question.id) {
                    AnswerList(view.question, view.picked, view.isCorrected, view.onAnswer, Modifier.padding(horizontal = 16.dp), onPlaced = view.places::set)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        Box(width) { panel(isAttached) }
    }
}

@Composable
private fun Sentence(view: QuestionView, modifier: Modifier) {
    val colors = ToeclyTheme.colors
    TextWithBlanks(
        view.question.prompt,
        Regex(PART5_BLANK),
        ToeclyTheme.typography.sentence,
        blankHeight = 38.sp,
        minBlankWidth = 96,
        modifier.semantics { heading() },
    ) {
        if (view.isCorrected) Blank(view.question.answer, colors.ok, colors.onOk)
        else Blank(view.picked?.let(view.question.choices::get).orEmpty(), colors.action, colors.onAction)
    }
}

/** Each question starts at the top. */
@Composable
private fun rememberQuestionScroll(view: QuestionView) = remember(view.question.id) { ScrollState(0) }

/**
 * The chameleon walks in with the first question, and stays. It catches the right answer with its
 * tongue, before it turns lime. It leaves when there is no room, before any text is cut.
 */
@Composable
private fun ChameleonStage(view: QuestionView, modifier: Modifier, alignment: Alignment) {
    val isLively = LocalIsLively.current
    val pose = remember { ChameleonPose() }
    val place = remember { CanvasPlace(CANVAS_WIDTH) }
    val entrance = remember { Animatable(if (isLively) 0f else 1f) }
    // What the chameleon knows: it reacts once the tongue is back.
    var seesResult by remember { mutableStateOf(view.isCorrected) }
    val wasCorrected = remember { booleanArrayOf(view.isCorrected) }

    LaunchedEffect(Unit) {
        launch { pose.walk(3, ENTRANCE_MILLIS) }
        entrance.animateTo(1f, tween(ENTRANCE_MILLIS, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(view.question.id, view.isCorrected) {
        val isNews = view.isCorrected && !wasCorrected[0]
        val isNext = !view.isCorrected && wasCorrected[0]
        wasCorrected[0] = view.isCorrected
        if (!isLively || !(isNews || isNext)) {
            seesResult = view.isCorrected
            return@LaunchedEffect
        }
        when {
            isNext -> {
                seesResult = false
                pose.hop(height = 18f)
            }
            view.isRight -> {
                val answer = view.picked?.let(view.places::getOrNull)?.takeIf { it.isAttached }
                launch {
                    delay(CATCH_MILLIS)
                    seesResult = true
                }
                val target = answer?.let { place.toCanvas(it.positionInRoot() + Offset(it.size.width * 0.5f, it.size.height * 0.5f)) }
                // Straight at its height, but not further than the end of the row.
                pose.catch(target?.let { Offset(maxOf(it.x, MOUTH.x), it.y) } ?: ChameleonDefaults.TongueAhead)
                if (view.rightInARow >= STREAK_START) pose.dance()
            }
            else -> {
                seesResult = true
                pose.droop()
            }
        }
    }
    BoxWithConstraints(modifier, contentAlignment = alignment) {
        val height = min(maxHeight, 181.dp)
        if (height < 80.dp) return@BoxWithConstraints
        Chameleon(
            Modifier.onPlaced { place.coordinates = it }
                .graphicsLayer {
                    val left = 1f - entrance.value
                    translationX = -left * size.width * 0.8f
                    alpha = (entrance.value * 2f).coerceAtMost(1f)
                }
                .width(height * CANVAS_WIDTH / CANVAS_HEIGHT),
            skin = if (!seesResult) view.skin else if (view.isRight) ChameleonSkin.Lime else ChameleonSkin.Coral,
            mood = if (!seesResult) ChameleonMood.Calm else if (view.isRight) ChameleonMood.Happy else ChameleonMood.Sad,
            gaze = if (view.picked == null) ChameleonDefaults.GazeUp else ChameleonDefaults.GazeDown,
            pose = pose,
            canSleep = false, // the user may be thinking
            isPettable = true,
        )
    }
}

private const val ENTRANCE_MILLIS = 620

/** From the tap to the tongue being back in the mouth. */
private const val CATCH_MILLIS = 330L

// ---- Parts 6 and 7 ----

/** Room for the first answer to rise under the mouse without being cut. */
private val ANSWER_RISE = 2.dp

@Composable
private fun SplitLayout(
    view: QuestionView,
    documents: @Composable (PaddingValues, Modifier) -> Unit,
    panel: @Composable (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        documents(PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), Modifier.weight(1.1f).fillMaxHeight())
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
            val height = maxHeight
            Column(Modifier.verticalScroll(rememberQuestionScroll(view)).heightIn(min = height).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(ANSWER_RISE))
                key(view.question.id) {
                    Prompt(view.question, Modifier.sprout().padding(top = 8.dp, bottom = 16.dp), large = true)
                    AnswerList(view.question, view.picked, view.isCorrected, view.onAnswer, onPlaced = view.places::set)
                    Spacer(Modifier.height(16.dp))
                    panel(false)
                }
                if (LocalPlatform.current.hasKeyboard && !view.isCorrected) {
                    Text(
                        LocalStrings.current.answerKeys,
                        Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp),
                        ToeclyTheme.colors.soft,
                        style = ToeclyTheme.typography.caption,
                    )
                }
                ChameleonStage(view, Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp), Alignment.BottomEnd)
            }
        }
    }
}

/** Part of the height the question may take over the document. The handle changes it. */
private const val SHEET_START = 0.62f
private const val SHEET_CORRECTED = 0.78f

@Composable
private fun SheetLayout(
    view: QuestionView,
    height: Dp,
    documents: @Composable (PaddingValues, Modifier) -> Unit,
    panel: @Composable (Boolean) -> Unit,
) {
    val colors = ToeclyTheme.colors
    var limit by remember { mutableFloatStateOf(SHEET_START) }
    var available by remember { mutableIntStateOf(1) }
    var sheetHeight by remember { mutableIntStateOf(0) }
    LaunchedEffect(view.isCorrected) { limit = if (view.isCorrected) maxOf(limit, SHEET_CORRECTED) else SHEET_START }
    val drag = rememberDraggableState { delta -> limit = (limit - delta / available).coerceIn(0.18f, 0.9f) }

    Column(Modifier.fillMaxSize().onSizeChanged { available = it.height.coerceAtLeast(1) }) {
        documents(PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp), Modifier.weight(1f).fillMaxWidth())
        Column(
            Modifier.fillMaxWidth().heightIn(max = height * limit).onSizeChanged { sheetHeight = it.height }
                .clip(LeafShapes.sheet).background(colors.muted),
        ) {
            Handle(
                Modifier.draggable(
                    drag,
                    Orientation.Vertical,
                    // The sheet may be shorter than its limit: start from what is on screen.
                    onDragStarted = { limit = sheetHeight.toFloat() / available },
                ),
            )
            key(view.question.id) { SheetContent(view) }
            panel(true)
        }
    }
}

@Composable
private fun Handle(modifier: Modifier) {
    val description = LocalStrings.current.questionPanel
    Box(modifier.fillMaxWidth().height(28.dp).semantics { contentDescription = description }, Alignment.Center) {
        Box(Modifier.size(44.dp, 5.dp).background(ToeclyTheme.colors.soft.copy(alpha = 0.6f), CircleShape))
    }
}

@Composable
private fun ColumnScope.SheetContent(view: QuestionView) {
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(ANSWER_RISE))
        Prompt(view.question, Modifier.sprout().padding(start = 6.dp, end = 6.dp, bottom = 10.dp))
        AnswerList(view.question, view.picked, view.isCorrected, view.onAnswer, compact = true)
        Spacer(Modifier.height(12.dp))
    }
}

/** The question of Part 7. In Part 6 the prompt is the number of a blank, already shown in the text. */
@Composable
private fun Prompt(question: Question, modifier: Modifier, large: Boolean = false) {
    if (PART6_BLANK.matches(question.prompt)) return
    val style = ToeclyTheme.typography.prompt
    Text(
        question.prompt,
        modifier.semantics { heading() },
        ToeclyTheme.colors.ink,
        style = if (large) style.copy(fontSize = 24.sp, lineHeight = 31.sp) else style,
    )
}
