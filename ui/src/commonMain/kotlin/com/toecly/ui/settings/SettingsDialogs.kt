package com.toecly.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.components.pressable
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.strings.LocalStrings
import kotlinx.datetime.LocalTime

/** One option of a list in a dialog. */
@Composable
internal fun LeafOption(label: String, isSelected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.pressable(LeafShapes.medium, onClick, role = Role.RadioButton, selected = isSelected, color = color)
            .fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, color = if (isSelected) ToeclyTheme.colors.onSelect else ToeclyTheme.colors.ink, style = ToeclyTheme.typography.rowTitle)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReminderTimeDialog(time: LocalTime, onDismiss: () -> Unit, onSave: (LocalTime) -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    val state = rememberTimePickerState(time.hour, time.minute, is24Hour = true)
    LeafDialog(strings.reminderTime, onDismiss) {
        TimePicker(
            state,
            Modifier.align(Alignment.CenterHorizontally),
            TimePickerDefaults.colors(
                clockDialColor = colors.muted,
                selectorColor = colors.brandText,
                timeSelectorSelectedContainerColor = colors.select,
                timeSelectorSelectedContentColor = colors.onSelect,
                timeSelectorContainerColor = colors.muted,
            ),
        )
        LeafButton(
            strings.save,
            {
                onSave(LocalTime(state.hour, state.minute))
                onDismiss()
            },
            Modifier.fillMaxWidth(),
        )
        LeafButton(strings.cancel, onDismiss, Modifier.fillMaxWidth(), ButtonKind.Secondary)
    }
}
