package com.toecly.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.toecly.core.progress.DailyGoal
import com.toecly.core.settings.LanguageChoice
import com.toecly.core.settings.MascotColor
import com.toecly.core.settings.Settings
import com.toecly.core.settings.TextSize
import com.toecly.core.settings.ThemeChoice
import com.toecly.ui.components.ButtonKind
import com.toecly.ui.components.LeafButton
import com.toecly.ui.components.LeafCard
import com.toecly.ui.components.LeafDialog
import com.toecly.ui.components.SettingSwitch
import com.toecly.ui.components.SettingValue
import com.toecly.ui.components.TabPage
import com.toecly.ui.components.bounceOn
import com.toecly.ui.components.pressable
import com.toecly.ui.components.skin
import com.toecly.ui.components.sprout
import com.toecly.ui.designsystem.Chameleon
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.leafShape
import com.toecly.ui.platform.LocalPlatform
import com.toecly.ui.platform.ReminderScheduler
import com.toecly.ui.strings.LocalStrings
import kotlinx.coroutines.launch

private enum class SettingsDialog { Theme, Language, TextSize, DailyTarget, ReminderTime, ReminderDenied, Reset }

@Composable
fun SettingsTab(
    settings: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    dailyTarget: Int,
    onDailyTarget: (Int) -> Unit,
    onReset: () -> Unit,
) {
    val strings = LocalStrings.current
    val platform = LocalPlatform.current
    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }
    val close = { dialog = null }

    TabPage(strings.settings) {
        MascotPicker(settings.mascot, Modifier.sprout(1)) { color -> onChange { it.copy(mascot = color) } }

        LeafCard(Modifier.sprout(2).fillMaxWidth(), padding = PaddingValues(vertical = 7.dp)) {
            SettingValue(strings.theme, strings.theme(settings.theme)) { dialog = SettingsDialog.Theme }
            SettingValue(strings.language, strings.language(settings.language)) { dialog = SettingsDialog.Language }
            SettingValue(strings.textSize, strings.textSize(settings.textSize)) { dialog = SettingsDialog.TextSize }
            SettingValue(strings.dailyTarget, strings.questions(dailyTarget)) { dialog = SettingsDialog.DailyTarget }
            if (!platform.hasKeyboard) {
                SettingSwitch(strings.vibrations, strings.vibrationsHint, settings.haptics) { on -> onChange { it.copy(haptics = on) } }
            }
            SettingSwitch(strings.sounds, strings.soundsHint, settings.sounds) { on ->
                onChange { it.copy(sounds = on) }
                if (on) platform.playAnswerSound(true)
            }
            if (platform.hasAnimations) {
                SettingSwitch(strings.animations, strings.animationsHint, settings.animations) { on -> onChange { it.copy(animations = on) } }
            }
        }

        platform.reminders?.let { scheduler ->
            ReminderCard(settings, scheduler, onChange, onDenied = { dialog = SettingsDialog.ReminderDenied }) { dialog = SettingsDialog.ReminderTime }
        }

        LeafCard(Modifier.sprout(4).fillMaxWidth()) {
            Text(strings.resetProgressHint, color = ToeclyTheme.colors.soft, style = ToeclyTheme.typography.caption)
            LeafButton(strings.resetProgress, { dialog = SettingsDialog.Reset }, Modifier.fillMaxWidth(), ButtonKind.Destructive)
        }
        Text(
            strings.version(platform.versionName),
            Modifier.align(Alignment.CenterHorizontally),
            ToeclyTheme.colors.soft,
            style = ToeclyTheme.typography.caption,
        )
    }

    when (dialog) {
        SettingsDialog.Theme -> ChoiceDialog(strings.theme, ThemeChoice.entries, settings.theme, strings::theme, close) { choice -> onChange { it.copy(theme = choice) } }
        SettingsDialog.Language -> ChoiceDialog(strings.language, LanguageChoice.entries, settings.language, strings::language, close) { choice -> onChange { it.copy(language = choice) } }
        SettingsDialog.TextSize -> ChoiceDialog(strings.textSize, TextSize.entries, settings.textSize, strings::textSize, close) { choice -> onChange { it.copy(textSize = choice) } }
        SettingsDialog.DailyTarget -> ChoiceDialog(strings.dailyTarget, DailyGoal.choices, dailyTarget, strings::questions, close, onDailyTarget)
        SettingsDialog.ReminderTime -> ReminderTimeDialog(settings.reminder.time, close) { time ->
            onChange { it.copy(reminder = it.reminder.copy(time = time)) }
            platform.reminders?.reschedule()
        }
        SettingsDialog.ReminderDenied -> LeafDialog(strings.reminder, close, strings.reminderDenied) {
            LeafButton(strings.close, close, Modifier.fillMaxWidth())
        }
        SettingsDialog.Reset -> LeafDialog(strings.resetTitle, close, strings.resetText) {
            LeafButton(strings.cancel, close, Modifier.fillMaxWidth())
            LeafButton(
                strings.reset,
                {
                    onReset()
                    close()
                },
                Modifier.fillMaxWidth(),
                ButtonKind.Destructive,
            )
        }
        null -> Unit
    }
}

@Composable
private fun MascotPicker(selected: MascotColor, modifier: Modifier, onSelect: (MascotColor) -> Unit) {
    val strings = LocalStrings.current
    val colors = ToeclyTheme.colors
    LeafCard(modifier.fillMaxWidth()) {
        Text(strings.yourChameleon, Modifier.semantics { heading() }, style = ToeclyTheme.typography.cardTitle)
        Chameleon(Modifier.align(Alignment.CenterHorizontally).padding(top = 2.dp, bottom = 12.dp).width(232.dp), selected.skin, isPettable = true)
        Row(Modifier.fillMaxWidth().selectableGroup(), Arrangement.SpaceBetween) {
            for (color in MascotColor.entries) {
                val isSelected = color == selected
                val ring = if (isSelected) Modifier.border(3.dp, colors.ink, leafShape(28.dp, 13.dp)) else Modifier
                Box(
                    Modifier.weight(1f, fill = false).bounceOn(isSelected, strength = 4f).sizeIn(maxWidth = 54.dp).aspectRatio(1f)
                        .pressable(leafShape(28.dp, 13.dp), { onSelect(color) }, role = Role.RadioButton, selected = isSelected).then(ring)
                        .padding(6.dp).background(color.skin.body, leafShape(22.dp, 7.dp))
                        .semantics { contentDescription = strings.mascot(color) },
                )
            }
        }
    }
}

@Composable
private fun ReminderCard(
    settings: Settings,
    scheduler: ReminderScheduler,
    onChange: ((Settings) -> Settings) -> Unit,
    onDenied: () -> Unit,
    onPickTime: () -> Unit,
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    LeafCard(Modifier.sprout(3).fillMaxWidth(), padding = PaddingValues(vertical = 7.dp)) {
        SettingSwitch(strings.reminder, strings.reminderHint, settings.reminder.enabled) { on ->
            scope.launch {
                if (on && !scheduler.requestPermission()) {
                    onDenied()
                } else {
                    onChange { it.copy(reminder = it.reminder.copy(enabled = on)) }
                    scheduler.reschedule()
                }
            }
        }
        if (settings.reminder.enabled) SettingValue(strings.reminderTime, "${settings.reminder.time}", onPickTime)
    }
}

@Composable
private fun <T> ChoiceDialog(title: String, options: List<T>, selected: T, label: (T) -> String, onDismiss: () -> Unit, onSelect: (T) -> Unit) {
    val colors = ToeclyTheme.colors
    LeafDialog(title, onDismiss) {
        Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
            for (option in options) {
                LeafOption(label(option), option == selected, if (option == selected) colors.select else colors.muted) {
                    onSelect(option)
                    onDismiss()
                }
            }
        }
    }
}
