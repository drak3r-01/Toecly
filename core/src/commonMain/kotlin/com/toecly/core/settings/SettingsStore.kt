package com.toecly.core.settings

import com.toecly.core.content.asBoolean
import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import com.toecly.core.word.WordDirection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** The user's settings, saved under the same keys as the former Flutter app. */
class SettingsStore(private val store: LocalStore) {
    private val state = MutableStateFlow(load())
    val settings: StateFlow<Settings> = state.asStateFlow()

    fun update(change: (Settings) -> Settings) {
        val new = change(state.value)
        state.value = new
        store.write("theme_mode", new.theme.storedName)
        store.write("language", new.language.storedName)
        store.write("text_size", new.textSize.storedName)
        store.write("mascot_color", new.mascot.storedName)
        store.write("haptics", onOff(new.haptics))
        store.write("sounds", onOff(new.sounds))
        store.write("animations", onOff(new.animations))
        store.write("practice_timer", onOff(new.practiceTimer))
        store.write("word_direction", new.wordDirection.storedName)
        store.writeJson(
            "reminder",
            buildJsonObject {
                put("enabled", new.reminder.enabled)
                put("minutes", new.reminder.time.toSecondOfDay() / 60)
            },
        )
    }

    private fun load(): Settings {
        val default = Settings()
        return Settings(
            theme = ThemeChoice.entries.find { it.storedName == store.read("theme_mode") } ?: default.theme,
            language = LanguageChoice.entries.find { it.storedName == store.read("language") } ?: default.language,
            textSize = TextSize.entries.find { it.storedName == store.read("text_size") } ?: default.textSize,
            mascot = MascotColor.entries.find { it.storedName == store.read("mascot_color") }
                ?: MascotColor.entries.find { it.formerName == store.read("accent") }
                ?: default.mascot,
            haptics = store.read("haptics") != "off",
            sounds = store.read("sounds") == "on",
            animations = store.read("animations") != "off",
            practiceTimer = store.read("practice_timer") != "off",
            wordDirection = WordDirection.entries.find { it.storedName == store.read("word_direction") } ?: default.wordDirection,
            reminder = loadReminder(default.reminder),
        )
    }

    private fun loadReminder(default: Reminder): Reminder {
        val json = store.readJson("reminder").asObject ?: return default
        val minutes = json["minutes"].asInt?.takeIf { it in 0 until 24 * 60 }
        return Reminder(
            enabled = json["enabled"].asBoolean == true,
            time = minutes?.let { LocalTime(it / 60, it % 60) } ?: default.time,
        )
    }

    private fun onOff(value: Boolean) = if (value) "on" else "off"
}
