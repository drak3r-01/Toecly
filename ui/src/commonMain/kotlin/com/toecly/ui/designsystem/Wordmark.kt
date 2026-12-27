package com.toecly.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** The logo without the chameleon; its "o" is the chameleon's eye. [eyeOpen] goes down to 0 for a blink. */
@Composable
fun Wordmark(modifier: Modifier = Modifier, color: Color = ToeclyTheme.colors.ink, eyeOpen: () -> Float = { 1f }) {
    Canvas(modifier.aspectRatio(WIDTH / HEIGHT).semantics { contentDescription = "Toecly" }) {
        scale(size.width / WIDTH, pivot = Offset.Zero) {
            translate(-LEFT, -TOP) {
                letters.forEach { drawPath(it, color) }
                drawPath(eyelid, ChameleonSkin.Green.body)
                scale(1f, eyeOpen(), pivot = EYE) {
                    drawCircle(Color.White, 31f, EYE)
                    drawCircle(Color(0xFF0B2520), 16f, Offset(184.9f, 129.5f))
                    drawCircle(Color.White, 5f, Offset(189.9f, 122.5f))
                }
            }
        }
    }
}

private const val LEFT = 2f
private const val TOP = 26f
private const val WIDTH = 587f
private const val HEIGHT = 195f
private val EYE = Offset(176.9f, 127.5f)

private val letters = listOf(
    "M24.4 78.8Q14.4 78.8 8.1 73Q1.8 67.2 1.8 57Q1.8 47 7.5 40.9Q13.2 34.8 24.4 34.8H110.6Q121.8 34.8 127.5 40.9Q133.2 47 133.2 57Q133.2 67.2 126.9 73Q120.6 78.8 110.6 78.8Q103.8 78.8 99.7 77.3Q95.6 75.8 93 73.7Q90.4 71.6 88 70.1Q85.6 68.6 82 68.6L80.2 72.2Q81 74 83 77.3Q85 80.6 86.8 86.7Q88.6 92.8 88.6 103.2V161Q88.6 169.2 82.5 174.6Q76.4 180 67.6 180Q58.6 180 52.5 174.6Q46.4 169.2 46.4 161V103.2Q46.4 92.8 48.2 86.7Q50 80.6 52.1 77.3Q54.2 74 55 72.2L53 68.6Q49.4 68.6 47 70.1Q44.6 71.6 42 73.7Q39.4 75.8 35.4 77.3Q31.4 78.8 24.4 78.8Z",
    "M234.4 128Q234.4 112.2 240.7 100.2Q247 88.2 258.7 81.4Q270.4 74.6 286.6 74.6Q299.2 74.6 309.3 79.2Q319.4 83.8 325.2 91.5Q331 99.2 331 108.4Q331 118 325.4 122Q319.8 126 308.8 126H266.8Q266.8 131.2 270.9 134.6Q275 138 284.8 138Q289.8 138 294.1 137Q298.4 136 302.9 135.1Q307.4 134.2 313 134.2Q321 134.2 326.2 139.9Q331.4 145.6 331.4 155.6Q331.4 167.4 319.3 174Q307.2 180.6 287.6 180.6Q273.8 180.6 261.7 175.2Q249.6 169.8 242 158.1Q234.4 146.4 234.4 128ZM299.2 119.4Q302.2 119.4 301.2 116.6Q300.4 113.8 296.4 110.8Q292.4 107.8 284.8 107.8Q276 107.8 271.7 111.6Q267.4 115.4 267.4 119.4Z",
    "M389.4 180.6Q373.8 180.6 361.8 174.1Q349.8 167.6 343 155.6Q336.2 143.6 336.2 127.4Q336.2 111.2 343 99.2Q349.8 87.2 361.9 80.6Q374 74 389.8 74Q402.2 74 411.7 76.6Q421.2 79.2 426.7 84.4Q432.2 89.6 432.2 97.4Q432.2 106.8 427.4 112.1Q422.6 117.4 413.6 117.4Q407.6 117.4 401.7 115.6Q395.8 113.8 386.6 113.8Q379 113.8 373.8 116.2Q368.6 118.6 368.6 125Q368.6 131.6 373.8 134.5Q379 137.4 386.6 137.4Q392.8 137.4 397 136.2Q401.2 135 405 133.8Q408.8 132.6 413.6 132.6Q423.8 132.6 428.7 138.5Q433.6 144.4 433.6 153.6Q433.6 161.4 427.8 167.5Q422 173.6 412 177.1Q402 180.6 389.4 180.6Z",
    "M459.6 180Q449.8 180 444.9 174.8Q440 169.6 440 161.8V45.8Q440 37.2 444.9 31.5Q449.8 25.8 459.6 25.8Q468.4 25.8 473.2 31.5Q478 37.2 478 45.4V161.8Q478 169.6 473.2 174.8Q468.4 180 459.6 180Z",
    "M525.6 221.2Q512.2 221.2 503.7 216.8Q495.2 212.4 490.4 205.2Q486.4 199 485.9 192.2Q485.4 185.4 488.4 179.5Q491.4 173.6 497.4 170.4Q503.6 167 509.8 167.7Q516 168.4 521.2 172.3Q526.4 176.2 529.2 182.4Q532.2 189 535.3 192.1Q538.4 195.2 543.4 193.4Q548.2 191.8 546.9 184.6Q545.6 177.4 541.6 167.6H534.2Q525.6 167.6 517 161.4Q508.4 155.2 502.6 141.8L486.2 103.8Q482.4 94.8 485.5 87.2Q488.6 79.6 496.8 76.2Q504.4 72.8 511.8 75.8Q519.2 78.8 523.4 88.6L538.6 124Q542.4 132.6 546.9 136.4Q551.4 140.2 556.4 137.6Q560.8 135.2 561.2 130.9Q561.6 126.6 557 120.4Q555 117.6 552.3 114.2Q549.6 110.8 547.5 106.3Q545.4 101.8 545.4 96.2Q545.4 86.8 551.8 80.7Q558.2 74.6 568.6 74.6Q578 74.6 583.7 80.6Q589.4 86.6 589.4 96.2Q589.4 103 587.8 111.2Q586.2 119.4 584.2 126.4L569.8 179Q566.6 190.8 561.4 200.4Q556.2 210 547.6 215.6Q539 221.2 525.6 221.2Z",
).map(::path)
private val eyelid = path("M176.8 180.4Q153.4 180.4 139.5 166.5Q125.6 152.6 125.6 127.2Q125.6 111.6 132 99.8Q138.4 88 149.9 81.3Q161.4 74.6 176.8 74.6Q194 74.6 205.4 81.3Q216.8 88 222.5 99.8Q228.2 111.6 228.2 127.2Q228.2 152.6 215.5 166.5Q202.8 180.4 176.8 180.4Z")
