package com.toecly.ui.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.toecly.ui.resources.Res
import com.toecly.ui.resources.bagel_fat_one
import com.toecly.ui.resources.literata
import com.toecly.ui.resources.nunito
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

/** The fonts bundled with the app. Nunito and Literata are variable: one file gives every weight. */
@Composable
fun rememberToeclyFonts(): ToeclyFonts {
    val display = Font(Res.font.bagel_fat_one)
    val text = listOf(FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold, FontWeight.Black).map { variable(Res.font.nunito, it) }
    val reading = listOf(FontWeight.Normal, FontWeight.Bold).map { variable(Res.font.literata, it) }
    return remember { ToeclyFonts(FontFamily(display), FontFamily(text), FontFamily(reading)) }
}

@Composable
private fun variable(file: FontResource, weight: FontWeight): Font =
    Font(file, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
