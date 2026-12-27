package com.toecly.ui.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A leaf: two wide corners (top start, bottom end) and two tight ones. The only shape of the app. */
fun leafShape(wide: Dp, tight: Dp) =
    RoundedCornerShape(topStart = wide, topEnd = tight, bottomEnd = wide, bottomStart = tight)

object LeafShapes {
    /** Letter tiles, part chips, checkboxes, selected tab. */
    val small = leafShape(20.dp, 6.dp)

    /** Buttons and answer rows. */
    val medium = leafShape(30.dp, 10.dp)

    /** Cards. */
    val large = leafShape(36.dp, 10.dp)

    /** Word card, Windows score panel. */
    val hero = leafShape(64.dp, 14.dp)

    /** Bottom panels: correction, question under a document. */
    val sheet = RoundedCornerShape(topStart = 40.dp, topEnd = 12.dp)

    /** Phone header holding the score, attached to the top edge. */
    val header = RoundedCornerShape(bottomEnd = 72.dp, bottomStart = 14.dp)
}
