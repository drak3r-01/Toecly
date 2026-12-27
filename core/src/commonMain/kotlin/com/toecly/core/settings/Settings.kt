package com.toecly.core.settings

import com.toecly.core.word.WordDirection
import kotlinx.datetime.LocalTime

enum class ThemeChoice(val storedName: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
}

enum class LanguageChoice(val storedName: String) {
    System("system"),
    English("en"),
    French("fr"),
}

/** Reading text size, on top of the system font size. */
enum class TextSize(val storedName: String, val factor: Float) {
    Small("small", 0.9f),
    Normal("normal", 1f),
    Large("large", 1.15f),
    Huge("huge", 1.3f),
}

/** Color of the mascot. [formerName] is the accent color of the Flutter app it replaces. */
enum class MascotColor(val storedName: String, val formerName: String) {
    Green("green", "green"),
    Sun("sun", "yellow"),
    Pink("pink", "pink"),
    Wine("wine", "bordeaux"),
    Violet("violet", "violet"),
    Blue("blue", "blue"),
}

/** Daily reminder to keep the streak alive. Only Android can show it. */
data class Reminder(val enabled: Boolean, val time: LocalTime)

data class Settings(
    val theme: ThemeChoice = ThemeChoice.System,
    val language: LanguageChoice = LanguageChoice.System,
    val textSize: TextSize = TextSize.Normal,
    val mascot: MascotColor = MascotColor.Green,
    val haptics: Boolean = true,
    val sounds: Boolean = false,
    /** Lets the chameleon and the screens move. The animations of the system, when turned off, win. */
    val animations: Boolean = true,
    /** Show the time spent during a practice session. */
    val practiceTimer: Boolean = true,
    val wordDirection: WordDirection = WordDirection.EnglishFirst,
    val reminder: Reminder = Reminder(enabled = false, time = LocalTime(19, 0)),
)
