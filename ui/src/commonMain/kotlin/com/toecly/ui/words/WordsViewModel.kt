package com.toecly.ui.words

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toecly.core.ToeclyCore
import com.toecly.core.word.WordDeck
import com.toecly.core.word.WordDirection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** The word cards left to learn. A card known is out of the deck for good, until the deck is started over. */
class WordsViewModel(private val core: ToeclyCore) : ViewModel() {
    /** Null while the cards load. A deck without any card means they could not be read. */
    var deck: WordDeck? by mutableStateOf(null)
        private set

    private val direction get() = core.settings.settings.value.wordDirection

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val cards = try {
                core.wordCards()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
            deck = WordDeck.of(cards, core.progress.knownWordIds, direction)
        }
    }

    fun next(isKnown: Boolean) {
        val current = deck ?: return
        if (isKnown) current.current?.let { core.progress.markWordKnown(it.id) }
        deck = current.next(isKnown, direction)
    }

    fun face(newDirection: WordDirection) {
        core.settings.update { it.copy(wordDirection = newDirection) }
        deck = deck?.facing(newDirection)
    }

    fun restart() {
        core.progress.forgetKnownWords()
        load()
    }
}
