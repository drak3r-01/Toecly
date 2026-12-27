package com.toecly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toecly.ui.designsystem.BranchColor
import com.toecly.ui.designsystem.Chameleon
import com.toecly.ui.designsystem.ChameleonMood
import com.toecly.ui.designsystem.ChameleonSkin
import com.toecly.ui.designsystem.ToeclyTheme

/** Nothing to do here: the chameleon sleeps, or is [mood], on its branch. */
@Composable
fun EmptyState(
    title: String,
    text: String?,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    skin: ChameleonSkin = ChameleonSkin.Blue,
    mood: ChameleonMood = ChameleonMood.Asleep,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        ChameleonOnBranch(skin, mood, 300.dp)
        Text(
            title,
            Modifier.sprout(1).padding(top = 26.dp),
            style = ToeclyTheme.typography.panelTitle.copy(fontSize = 28.sp, lineHeight = 34.sp),
            textAlign = TextAlign.Center,
        )
        if (text != null) {
            Text(text, Modifier.sprout(2).widthIn(max = 420.dp), ToeclyTheme.colors.soft, textAlign = TextAlign.Center, style = ToeclyTheme.typography.body.copy(fontSize = 17.sp))
        }
        if (action != null) LeafButton(action, onAction, Modifier.sprout(3).padding(top = 14.dp).widthIn(min = 180.dp))
    }
}

@Composable
fun ChameleonOnBranch(skin: ChameleonSkin, mood: ChameleonMood, size: Dp, modifier: Modifier = Modifier) {
    Column(modifier.widthIn(max = size * 1.1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Chameleon(Modifier.width(size), skin, mood, isPettable = true)
        Box(Modifier.offset(y = (-13).dp).fillMaxWidth().height(18.dp).background(BranchColor, RoundedCornerShape(12.dp)))
    }
}
