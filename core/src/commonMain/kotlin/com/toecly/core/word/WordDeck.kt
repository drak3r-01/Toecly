package com.toecly.core.word

import kotlin.random.Random

/** Which side of a word card is shown first. */
enum class WordDirection(val storedName: String) {
    EnglishFirst("enToFr"),
    FrenchFirst("frToEn"),
    Mixed("random"),
}

/** The cards still to learn. Immutable: every step gives a new deck. */
data class WordDeck(
    /** Cards to learn, the current one first. */
    val queue: List<WordCard>,
    val knownCount: Int,
    val totalCount: Int,
    /** The current card shows its French side, and the English word is to be guessed. */
    val frenchFirst: Boolean,
    /** Grows with each card, so the screen can tell two showings of the same card apart. */
    val step: Int = 0,
) {
    val current: WordCard? get() = queue.firstOrNull()

    /** Takes the current card out of the deck ([knows]) or sends it to the back of the queue. */
    fun next(knows: Boolean, direction: WordDirection, random: Random = Random.Default): WordDeck {
        val card = current ?: return this
        val rest = queue.drop(1) + if (knows) emptyList() else listOf(card)
        return copy(queue = rest, knownCount = knownCount + if (knows) 1 else 0, step = step + 1).facing(direction, random)
    }

    /** Same card, shown on the side asked by [direction]. A card without a translation always shows its English side. */
    fun facing(direction: WordDirection, random: Random = Random.Default): WordDeck = copy(
        frenchFirst = current?.french != null && when (direction) {
            WordDirection.EnglishFirst -> false
            WordDirection.FrenchFirst -> true
            WordDirection.Mixed -> random.nextBoolean()
        },
    )

    companion object {
        fun of(cards: List<WordCard>, knownIds: Set<String>, direction: WordDirection, random: Random = Random.Default): WordDeck {
            val unknown = cards.filter { it.id !in knownIds }.shuffled(random)
            return WordDeck(unknown, cards.size - unknown.size, cards.size, frenchFirst = false).facing(direction, random)
        }
    }
}
