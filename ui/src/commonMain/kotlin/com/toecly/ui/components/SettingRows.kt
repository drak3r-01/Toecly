package com.toecly.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.toecly.ui.designsystem.LeafShapes
import com.toecly.ui.designsystem.ToeclyTheme

/** A setting switched on or off, inside a card without side padding. */
@Composable
fun SettingSwitch(title: String, hint: String?, isOn: Boolean, onChange: (Boolean) -> Unit) =
    SettingRow(title, hint, { onChange(!isOn) }, checked = isOn, role = Role.Switch) { SwitchMark(isOn) }

/** A setting whose current [value] is changed in a dialog. */
@Composable
fun SettingValue(title: String, value: String, onClick: () -> Unit) =
    SettingRow(title, null, onClick) { Text(value, color = ToeclyTheme.colors.soft) }

@Composable
private fun SettingRow(
    title: String,
    hint: String?,
    onClick: () -> Unit,
    checked: Boolean? = null,
    role: Role = Role.Button,
    mark: @Composable RowScope.() -> Unit,
) {
    val colors = ToeclyTheme.colors
    Row(
        Modifier.padding(horizontal = 8.dp).pressable(LeafShapes.small, onClick, role = role, checked = checked, hoverColor = colors.muted)
            .fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 4.dp),
        Arrangement.spacedBy(12.dp),
        Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = ToeclyTheme.typography.rowTitle)
            if (hint != null) Text(hint, color = colors.soft, style = ToeclyTheme.typography.caption)
        }
        mark()
    }
}
