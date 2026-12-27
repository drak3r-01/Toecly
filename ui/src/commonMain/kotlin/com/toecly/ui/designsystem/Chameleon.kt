package com.toecly.ui.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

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
 * The full chameleon, on a 400 x 270 canvas. Decorative: describe the state in text next to it.
 *
 * @param gaze pupil offset in canvas units; keep its length under 11 so the pupil stays in the eye.
 * @param tongue 0 = hidden, 1 = fully out. It may draw past the right edge: do not clip the parent.
 */
@Composable
fun Chameleon(
    modifier: Modifier = Modifier,
    skin: ChameleonSkin = ChameleonSkin.Green,
    mood: ChameleonMood = ChameleonMood.Calm,
    gaze: Offset = ChameleonDefaults.GazeAhead,
    tongue: Float = 0f,
) {
    val colors = animatedColors(skin)
    val eye by animateOffsetAsState(gaze, ToeclyMotion.gaze())
    val reach by animateFloatAsState(tongue, ToeclyMotion.tongue())
    Canvas(modifier.aspectRatio(CANVAS_WIDTH / CANVAS_HEIGHT)) {
        scale(size.width / CANVAS_WIDTH, pivot = Offset.Zero) {
            line(tailPath, colors.body, 18f)
            line(farLegsPath, colors.shade, 20f)
            drawPath(bodyPath, colors.body)
            line(stripesPath, colors.stripe, 11f)
            line(nearLegsPath, colors.body, 22f)
            if (reach > 0.01f) tongue(reach, colors.tongue)
            head(colors, mood, eye)
        }
    }
}

/** Close-up of the head, cropped like the app icon. Clip the parent with [LeafShapes.small]. */
@Composable
fun ChameleonHead(
    modifier: Modifier = Modifier,
    skin: ChameleonSkin = ChameleonSkin.Green,
    mood: ChameleonMood = ChameleonMood.Calm,
) {
    val colors = animatedColors(skin)
    Canvas(modifier.aspectRatio(1f)) {
        clipRect {
            scale(size.width / HEAD_CROP, pivot = Offset.Zero) {
                translate(left = -HEAD_LEFT) {
                    drawPath(neckPath, colors.body)
                    head(colors, mood, ChameleonDefaults.GazeAhead)
                }
            }
        }
    }
}

object ChameleonDefaults {
    val GazeAhead = Offset(8f, 2f)
    val GazeUp = Offset(0f, -9f)
    val GazeDown = Offset(-4f, 9f)
    val GazeBack = Offset(-9f, -3f)
}

private const val CANVAS_WIDTH = 400f
private const val CANVAS_HEIGHT = 270f
private const val HEAD_LEFT = 231f
private const val HEAD_CROP = 172f

private class ChameleonColors(val body: Color, val shade: Color, val stripe: Color, val tongue: Color)

@Composable
private fun animatedColors(skin: ChameleonSkin): ChameleonColors {
    val body by animateColorAsState(skin.body, ToeclyMotion.skin())
    val shade by animateColorAsState(skin.shade, ToeclyMotion.skin())
    val stripe by animateColorAsState(skin.stripe, ToeclyMotion.skin())
    // The usual pink tongue disappears on warm skins.
    val warm = skin == ChameleonSkin.Pink || skin == ChameleonSkin.Coral
    return ChameleonColors(body, shade, stripe, if (warm) Color(0xFFC2185B) else Color(0xFFFF4F8B))
}

private fun DrawScope.line(path: Path, color: Color, width: Float) =
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.head(colors: ChameleonColors, mood: ChameleonMood, gaze: Offset) {
    val eye = Offset(286f, 104f)
    val pupil = Color(0xFF0B2520)
    drawPath(headPath, colors.body)
    line(if (mood == ChameleonMood.Sad) frownPath else smilePath, colors.shade, 7f)
    drawCircle(colors.shade, 31f, eye)
    when (mood) {
        ChameleonMood.Happy -> line(happyEyePath, Color.White, 7f)
        ChameleonMood.Asleep -> line(asleepEyePath, Color.White, 7f)
        ChameleonMood.Calm, ChameleonMood.Sad -> {
            drawCircle(Color.White, 23f, eye)
            drawCircle(pupil, 12f, eye + gaze)
            drawCircle(Color.White, 4f, eye + gaze + Offset(4f, -5f))
        }
    }
}

private fun DrawScope.tongue(reach: Float, color: Color) {
    val start = Offset(346f, 143f)
    val end = start + Offset(42f, -25f) * reach
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(start.x + 15f * reach, end.y + 34f * reach, start.x + 29f * reach, end.y + 12f * reach, end.x, end.y)
    }
    line(path, color, 11f)
    drawCircle(color, 13f * reach.coerceAtMost(1f), end)
}

internal fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private val tailPath = path("M200 130C168 106 130 122 84 122A56 56 0 0 0 84 234A42.5 42.5 0 0 0 84 149A29 29 0 0 0 84 207A15.5 15.5 0 0 0 84 176")
private val farLegsPath = path("M190 205L176 240L192 246M262 196L276 236L292 240")
private val bodyPath = path("M140 176C140 122 178 84 226 84C250 84 268 92 280 104L300 170C288 206 252 224 212 224C168 224 140 208 140 176Z")
private val stripesPath = path("M170 126C160 150 160 168 170 188M197 110C187 136 187 156 197 178M223 108C215 130 215 150 223 170")
private val nearLegsPath = path("M206 206L204 248L222 250M244 204L250 248L268 250")
private val headPath = path("M232 122C224 84 230 50 254 30C262 24 270 26 276 32C306 56 352 92 362 116C368 132 358 146 342 152C310 166 286 176 262 172C244 168 236 146 232 122Z")
private val neckPath = path("M100 84H262V330H100Z")
private val smilePath = path("M294 143C314 152 340 146 354 126")
private val frownPath = path("M296 149C314 139 332 137 350 143")
private val happyEyePath = path("M272 110C276 92 296 92 300 110")
private val asleepEyePath = path("M272 102C278 114 294 114 300 102")
