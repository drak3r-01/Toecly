package com.toecly.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.toecly.core.exercise.ToeicPart
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings

/** "Part 5: 26 of 30" and its bar, in the color of the part. */
@Composable
fun PartResult(part: ToeicPart, correct: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        ChameleonTile(part.skin, 50.dp)
        Column(Modifier.weight(1f)) {
            Text(LocalStrings.current.partResult(part, correct, total), style = ToeclyTheme.typography.rowTitle)
            ProgressPill(correct.toFloat() / total, Modifier.padding(top = 6.dp), part.skin.body, 12.dp, startEmpty = true)
        }
    }
}
