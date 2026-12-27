package com.toecly.ui.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Colors of the chameleon. [chip] is the pale tile behind [ChameleonHead]. */
enum class ChameleonSkin(val body: Color, val shade: Color, val stripe: Color, val chip: Color) {
    Green(Color(0xFF1FC98B), Color(0xFF0B6B55), Color(0xFF12A974), Color(0xFFD2F7E5)),
    Lime(Color(0xFFC9F24B), Color(0xFF5B7F0A), Color(0xFFA5D32B), Color(0xFFF0FBD0)),
    Coral(Color(0xFFFF7A5C), Color(0xFF8E2A14), Color(0xFFE85B3B), Color(0xFFFFE0D8)),
    Violet(Color(0xFF9B7BFF), Color(0xFF43229E), Color(0xFF7F5AF0), Color(0xFFE8E0FF)),
    Pink(Color(0xFFFF6FA3), Color(0xFF96164C), Color(0xFFEE4584), Color(0xFFFFDCE8)),
    Blue(Color(0xFF4DB5FF), Color(0xFF0E4C86), Color(0xFF2797E8), Color(0xFFD9EFFF)),
    Sun(Color(0xFFFFCB3D), Color(0xFF8A5A00), Color(0xFFF2B00F), Color(0xFFFFF1CC)),
    Wine(Color(0xFFB83A63), Color(0xFF4E0D24), Color(0xFF99264D), Color(0xFFF5D9E2)),
    ;

    companion object {
        /** Skins offered in the settings. [Lime] and [Coral] are kept for right and wrong answers. */
        val selectable = listOf(Green, Sun, Pink, Wine, Violet, Blue)
    }
}

enum class ChameleonMood { Calm, Happy, Sad, Asleep }

/**
 * The full chameleon, on a 400 x 270 canvas. It follows the finger or the mouse with its eye, and
 * lives a little by itself: see [ChameleonLife]. Decorative: describe the state in text next to it.
 *
 * @param gaze pupil offset in canvas units when nothing else draws its attention, under 11 long.
 * @param tongue 0 = hidden, 1 = fully out. It may draw past the right edge: do not clip the parent.
 * @param pose its joints, to make it do something in particular.
 * @param canSleep whether it falls asleep when nobody touches the app.
 * @param isPettable reacts when it is touched.
 */
@Composable
fun Chameleon(
    modifier: Modifier = Modifier,
    skin: ChameleonSkin = ChameleonSkin.Green,
    mood: ChameleonMood = ChameleonMood.Calm,
    gaze: Offset = ChameleonDefaults.GazeAhead,
    tongue: Float = 0f,
    pose: ChameleonPose = remember { ChameleonPose() },
    isLively: Boolean = true,
    canSleep: Boolean = true,
    isPettable: Boolean = false,
) {
    val isAsleep = canSleep && mood == ChameleonMood.Calm && !LocalAttention.current.isAwake && LocalIsLively.current
    val reach by animateFloatAsState(if (isAsleep) 0f else tongue, ToeclyMotion.tongue())
    val wave = rememberSkinWave(skin)
    val tail = remember { ChameleonTail(tailPath) }
    val place = remember { CanvasPlace(CANVAS_WIDTH) }
    val scope = rememberCoroutineScope()
    var isPetted by remember { mutableStateOf(false) }
    val shownMood = if (isPetted) ChameleonMood.Happy else mood
    if (isLively && LocalIsLively.current) ChameleonLife(pose, mood, gaze, canSleep, canUseTongue = tongue == 0f, place)
    else LaunchedEffect(gaze) { pose.look.animateTo(gaze, ToeclyMotion.gaze()) }

    val pet = if (!isPettable) Modifier else Modifier.pointerInput(Unit) {
        detectTapGestures {
            scope.launch {
                isPetted = true
                try {
                    pose.enjoy(Random.Default)
                } finally {
                    isPetted = false
                }
            }
        }
    }
    Canvas(modifier.aspectRatio(CANVAS_WIDTH / CANVAS_HEIGHT).onPlaced { place.coordinates = it }.then(pet)) {
        scale(size.width / CANVAS_WIDTH, pivot = Offset.Zero) {
            wave.draw(this, 340f, CHEST) { chameleon(it, pose, tail, shownMood, reach) }
            dream(pose.dream.value, skin.body)
        }
    }
}

private fun DrawScope.chameleon(skin: ChameleonSkin, pose: ChameleonPose, tail: ChameleonTail, mood: ChameleonMood, reach: Float) {
    val steps = pose.stride.value
    // Legs go by pairs, like those of a real lizard.
    val leg = sin(steps * PI.toFloat() * 2f) * 15f
    val bounce = abs(sin(steps * PI.toFloat() * 2f)) * 4f
    withTransform({
        translate(top = -pose.lift.value - bounce)
        scale(1f - pose.stretch.value * 0.6f, 1f + pose.stretch.value, FEET)
    }) {
        line(tail.path(pose.unroll.value, pose.swing.value), skin.body, 18f)
        rotate(-leg, Offset(190f, 205f)) { line(farBackLeg, skin.shade, 20f) }
        rotate(leg, Offset(262f, 196f)) { line(farFrontLeg, skin.shade, 20f) }
        drawPath(bodyPath, skin.body)
        line(stripesPath, skin.stripe, 11f)
        rotate(leg, Offset(206f, 206f)) { line(nearBackLeg, skin.body, 22f) }
        rotate(-leg, Offset(244f, 204f)) { line(nearFrontLeg, skin.body, 22f) }
        rotate(pose.nod.value, NECK) {
            if (reach > 0.01f) tongue(reach, ChameleonDefaults.TongueAhead, false, skin.tongue)
            if (pose.tongue.value > 0.01f) tongue(pose.tongue.value, pose.tongueTarget, pose.hasCatch, skin.tongue)
            head(skin, mood, pose.look.value + pose.wander.value, pose.lid.value)
        }
    }
}

/** Close-up of the head, cropped like the app icon. Clip the parent with [LeafShapes.small]. */
@Composable
fun ChameleonHead(
    modifier: Modifier = Modifier,
    skin: ChameleonSkin = ChameleonSkin.Green,
    mood: ChameleonMood = ChameleonMood.Calm,
    pose: ChameleonPose = remember { ChameleonPose() },
) {
    val wave = rememberSkinWave(skin)
    val place = remember { CanvasPlace(HEAD_CROP, HEAD_LEFT) }
    if (LocalIsLively.current) HeadLife(pose, place)
    Canvas(modifier.aspectRatio(1f).onPlaced { place.coordinates = it }) {
        clipRect {
            scale(size.width / HEAD_CROP, pivot = Offset.Zero) {
                translate(left = -HEAD_LEFT) {
                    wave.draw(this, 260f, CHEST) { shown ->
                        translate(top = -pose.lift.value) {
                            drawPath(neckPath, shown.body)
                            rotate(pose.nod.value, NECK) { head(shown, mood, pose.look.value + pose.wander.value, pose.lid.value) }
                        }
                    }
                }
            }
        }
    }
}

/** A new skin spreads over the body like a wave, starting from the chest. */
private class SkinWave(first: ChameleonSkin) {
    var from by mutableStateOf(first)
    var to by mutableStateOf(first)
    val progress = Animatable(0f)
    private val circle = Path()

    fun draw(scope: DrawScope, radius: Float, center: Offset, content: DrawScope.(ChameleonSkin) -> Unit) = with(scope) {
        content(from)
        if (from != to) {
            circle.rewind()
            circle.addOval(Rect(center, radius * progress.value))
            clipPath(circle) { content(to) }
        }
    }
}

@Composable
private fun rememberSkinWave(skin: ChameleonSkin): SkinWave {
    val wave = remember { SkinWave(skin) }
    LaunchedEffect(skin) {
        if (skin == wave.to) return@LaunchedEffect
        wave.from = wave.to
        wave.progress.snapTo(0f)
        wave.to = skin
        wave.progress.animateTo(1f, ToeclyMotion.wave())
        wave.from = skin
    }
    return wave
}

/** Where a canvas of [width] units is on screen, its left edge being [left]. */
internal class CanvasPlace(private val width: Float, private val left: Float = 0f) {
    var coordinates: LayoutCoordinates? = null

    /** From a position in the window to one on the canvas. */
    fun toCanvas(position: Offset): Offset? {
        val coordinates = coordinates?.takeIf { it.isAttached } ?: return null
        return (position - coordinates.positionInRoot()) * (width / coordinates.size.width) + Offset(left, 0f)
    }
}

object ChameleonDefaults {
    val GazeAhead = Offset(8f, 2f)
    val GazeUp = Offset(0f, -9f)
    val GazeDown = Offset(-4f, 9f)
    val GazeBack = Offset(-9f, -3f)
    val TongueAhead = Offset(388f, 118f)
}

internal const val CANVAS_WIDTH = 400f
internal const val CANVAS_HEIGHT = 270f
private const val HEAD_LEFT = 231f
private const val HEAD_CROP = 172f

internal val CHAMELEON_EYE = Offset(286f, 104f)
internal val MOUTH = Offset(346f, 143f)
private val NECK = Offset(262f, 150f)
private val FEET = Offset(212f, 250f)
private val CHEST = Offset(230f, 150f)

/** The usual pink tongue disappears on warm skins. */
private val ChameleonSkin.tongue: Color
    get() = if (this == ChameleonSkin.Pink || this == ChameleonSkin.Coral) Color(0xFFC2185B) else Color(0xFFFF4F8B)

private fun DrawScope.line(path: Path, color: Color, width: Float) =
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.head(skin: ChameleonSkin, mood: ChameleonMood, gaze: Offset, lid: Float) {
    drawPath(headPath, skin.body)
    line(if (mood == ChameleonMood.Sad) frownPath else smilePath, skin.shade, 7f)
    drawCircle(skin.shade, 31f, CHAMELEON_EYE)
    when {
        mood == ChameleonMood.Happy -> line(happyEyePath, Color.White, 7f)
        mood == ChameleonMood.Asleep || lid > 0.9f -> line(asleepEyePath, Color.White, 7f)
        else -> scale(1f, 1f - lid, CHAMELEON_EYE) {
            // The white of the eye must stay around the pupil.
            val pupil = CHAMELEON_EYE + if (gaze.getDistance() > MAX_GAZE) gaze * (MAX_GAZE / gaze.getDistance()) else gaze
            drawCircle(Color.White, 23f, CHAMELEON_EYE)
            drawCircle(Color(0xFF0B2520), 12f, pupil)
            drawCircle(Color.White, 4f, pupil + Offset(4f, -5f))
        }
    }
}

internal const val MAX_GAZE = 11f

private fun DrawScope.tongue(reach: Float, target: Offset, hasCatch: Boolean, color: Color) {
    val way = (target - MOUTH) * reach
    val end = MOUTH + way
    val path = Path().apply {
        moveTo(MOUTH.x, MOUTH.y)
        if (target.y < MOUTH.y) cubicTo(MOUTH.x + way.x * 0.36f, end.y + 34f * reach, MOUTH.x + way.x * 0.69f, end.y + 12f * reach, end.x, end.y)
        // Downwards it leaves the mouth forwards, then falls.
        else cubicTo(MOUTH.x + 34f * reach, MOUTH.y - 4f, end.x + 26f * reach, end.y - way.y * 0.4f, end.x, end.y)
    }
    line(path, color, 11f)
    drawCircle(color, 13f * reach.coerceAtMost(1f), end)
    if (hasCatch) translate(end.x - 34f, end.y + 14f) { scale(1.8f, pivot = Offset.Zero) { drawPath(smallLeafPath, ChameleonSkin.Lime.body) } }
}

/** The "z" of a sleeping chameleon, going up from its head. */
private fun DrawScope.dream(progress: Float, color: Color) {
    if (progress == 0f) return
    for (index in 0..1) {
        val shown = (progress * 1.6f - index * 0.45f).coerceIn(0f, 1f)
        if (shown == 0f || shown == 1f) continue
        translate(312f + shown * 34f + index * 8f, 40f - shown * 62f) {
            scale(0.6f + shown * 0.7f, pivot = Offset.Zero) {
                line(dreamPath, color.copy(alpha = sin(shown * PI.toFloat())), 6f)
            }
        }
    }
}

/**
 * The tail as a chain of short segments, bent like the drawn path. Bending all of them a little less
 * unrolls the spiral without ever breaking it.
 */
private class ChameleonTail(private val rest: Path) {
    private val start: Offset
    private val step: Float
    private val firstAngle: Float
    private val bends = FloatArray(SEGMENTS)
    private val path = Path()

    init {
        val measure = PathMeasure().apply { setPath(rest, forceClosed = false) }
        step = measure.length / SEGMENTS
        start = measure.getPosition(0f)
        val angles = FloatArray(SEGMENTS) { index -> measure.getTangent((index + 0.5f) * step).let { atan2(it.y, it.x) } }
        firstAngle = angles[0]
        for (index in 1 until SEGMENTS) {
            val bend = angles[index] - angles[index - 1]
            bends[index] = if (bend > PI) bend - 2 * PI.toFloat() else if (bend < -PI) bend + 2 * PI.toFloat() else bend
        }
    }

    /** @param swing degrees, spread over the first third of the tail. */
    fun path(unroll: Float, swing: Float): Path {
        if (unroll == 0f && swing == 0f) return rest
        path.rewind()
        path.moveTo(start.x, start.y)
        val push = swing * PI.toFloat() / 180f / (SEGMENTS / 3)
        var x = start.x
        var y = start.y
        var angle = firstAngle
        for (index in 0 until SEGMENTS) {
            angle += bends[index] * (1f - unroll) + if (index < SEGMENTS / 3) push else 0f
            x += cos(angle) * step
            y += sin(angle) * step
            path.lineTo(x, y)
        }
        return path
    }

    private companion object {
        const val SEGMENTS = 90
    }
}

internal fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private val tailPath = path("M200 130C168 106 130 122 84 122A56 56 0 0 0 84 234A42.5 42.5 0 0 0 84 149A29 29 0 0 0 84 207A15.5 15.5 0 0 0 84 176")
private val farBackLeg = path("M190 205L176 240L192 246")
private val farFrontLeg = path("M262 196L276 236L292 240")
private val bodyPath = path("M140 176C140 122 178 84 226 84C250 84 268 92 280 104L300 170C288 206 252 224 212 224C168 224 140 208 140 176Z")
private val stripesPath = path("M170 126C160 150 160 168 170 188M197 110C187 136 187 156 197 178M223 108C215 130 215 150 223 170")
private val nearBackLeg = path("M206 206L204 248L222 250")
private val nearFrontLeg = path("M244 204L250 248L268 250")
private val headPath = path("M232 122C224 84 230 50 254 30C262 24 270 26 276 32C306 56 352 92 362 116C368 132 358 146 342 152C310 166 286 176 262 172C244 168 236 146 232 122Z")
private val neckPath = path("M100 84H262V330H100Z")
private val smilePath = path("M294 143C314 152 340 146 354 126")
private val frownPath = path("M296 149C314 139 332 137 350 143")
private val happyEyePath = path("M272 110C276 92 296 92 300 110")
private val asleepEyePath = path("M272 102C278 114 294 114 300 102")
private val dreamPath = path("M0 0H16L0 18H16")

/** A leaf with its stem at the origin, as the ones thrown to celebrate. */
internal val smallLeafPath = path("M0 0C6 -14 22 -18 38 -12C32 2 16 10 0 0Z")
