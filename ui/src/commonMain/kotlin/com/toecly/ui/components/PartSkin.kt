package com.toecly.ui.components

import com.toecly.core.exercise.ToeicPart
import com.toecly.core.settings.MascotColor
import com.toecly.ui.designsystem.ChameleonSkin

/** Color of the chameleon standing for a part, whatever the user's choice. */
val ToeicPart.skin: ChameleonSkin
    get() = when (this) {
        ToeicPart.Part5 -> ChameleonSkin.Green
        ToeicPart.Part6 -> ChameleonSkin.Violet
        ToeicPart.Part7 -> ChameleonSkin.Pink
    }

val MascotColor.skin: ChameleonSkin
    get() = when (this) {
        MascotColor.Green -> ChameleonSkin.Green
        MascotColor.Sun -> ChameleonSkin.Sun
        MascotColor.Pink -> ChameleonSkin.Pink
        MascotColor.Wine -> ChameleonSkin.Wine
        MascotColor.Violet -> ChameleonSkin.Violet
        MascotColor.Blue -> ChameleonSkin.Blue
    }
