package com.toecly.core

import com.toecly.core.content.ContentSource
import com.toecly.core.exercise.ExerciseBank
import com.toecly.core.progress.ProgressTracker
import com.toecly.core.settings.SettingsStore
import com.toecly.core.storage.LocalStore
import com.toecly.core.word.WordCard
import com.toecly.core.word.loadWordCards
import kotlin.time.Clock

/** The business side of the app, built once at startup from what the platform provides. */
class ToeclyCore(private val content: ContentSource, store: LocalStore, val clock: Clock = Clock.System) {
    val bank = ExerciseBank(content)
    val progress = ProgressTracker(store, clock)
    val settings = SettingsStore(store)

    suspend fun wordCards(): List<WordCard> = loadWordCards(content)
}
