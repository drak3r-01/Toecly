package com.toecly.ui.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * [display] is Bagel Fat One (one weight, 18 sp minimum), [text] is Nunito, [reading] is Literata.
 * The app loads the files from its own resources and passes them in.
 */
@Immutable
data class ToeclyFonts(val display: FontFamily, val text: FontFamily, val reading: FontFamily)

@Immutable
class ToeclyTypography(fonts: ToeclyFonts) {
    /** Score on the home and result screens. */
    val score = TextStyle(fontFamily = fonts.display, fontSize = 104.sp, lineHeight = 98.sp)
    val word = TextStyle(fontFamily = fonts.display, fontSize = 58.sp, lineHeight = 62.sp)
    val screenTitle = TextStyle(fontFamily = fonts.display, fontSize = 34.sp, lineHeight = 40.sp)
    val panelTitle = TextStyle(fontFamily = fonts.display, fontSize = 25.sp, lineHeight = 31.sp)
    val cardTitle = TextStyle(fontFamily = fonts.display, fontSize = 21.sp, lineHeight = 27.sp)
    val rowTitle = TextStyle(fontFamily = fonts.display, fontSize = 18.sp, lineHeight = 23.sp)
    val button = TextStyle(fontFamily = fonts.display, fontSize = 22.sp, lineHeight = 26.sp)

    /** Part 5 sentence. */
    val sentence = TextStyle(fontFamily = fonts.text, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 43.sp)
    val prompt = TextStyle(fontFamily = fonts.text, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, lineHeight = 25.sp)
    val answer = TextStyle(fontFamily = fonts.text, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 23.sp)
    val body = TextStyle(fontFamily = fonts.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 23.sp)
    val caption = TextStyle(fontFamily = fonts.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp)
    val tab = TextStyle(fontFamily = fonts.text, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp)

    /** Part 6 and 7 documents: the test paper, as opposed to the app around it. */
    val document = TextStyle(fontFamily = fonts.reading, fontSize = 17.sp, lineHeight = 27.sp)
}
