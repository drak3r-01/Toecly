package com.toecly.core

import com.toecly.core.word.WordDeck
import com.toecly.core.word.WordDirection
import com.toecly.core.word.parseWordLot
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WordCardsTest {
    private fun card(id: String, french: Boolean = true) =
        """{"id":"$id","word":"$id","partOfSpeech":"verb","definition":"to give","example":"We give."${if (french) ""","fr":"donner"""" else ""}}"""

    private val cards = parseWordLot("[${card("w-001")}, ${card("w-002")}, ${card("w-003", french = false)}]").cards

    @Test
    fun `invalid cards are reported and the others kept`() {
        val lot = parseWordLot("""[${card("w-001")}, {"id":"bad","word":"x","partOfSpeech":"verbish","definition":"","example":"e","fr":""}, 3]""")
        assertEquals(1, lot.cards.size)
        assertEquals(2, lot.errors.size)
        for (word in listOf("bad", "partOfSpeech", "definition", "fr must")) assertContains(lot.errors[0], word)
        assertTrue(parseWordLot("{}").errors.isNotEmpty() && parseWordLot("nope").errors.isNotEmpty())
    }

    @Test
    fun `a known card leaves the deck, the others come back`() {
        var deck = WordDeck.of(cards, setOf("w-003"), WordDirection.EnglishFirst, Random(1))
        assertEquals(1 to 3, deck.knownCount to deck.totalCount)
        val first = deck.current
        deck = deck.next(knows = false, WordDirection.EnglishFirst)
        assertEquals(first, deck.queue.last())
        deck = deck.next(knows = true, WordDirection.EnglishFirst).next(knows = true, WordDirection.EnglishFirst)
        assertNull(deck.current)
        assertEquals(3, deck.knownCount)
        assertEquals(deck, deck.next(knows = true, WordDirection.EnglishFirst))
    }

    @Test
    fun `a card without a translation always shows its English side`() {
        val (translated, untranslated) = cards.partition { it.french != null }
        assertTrue(WordDeck.of(translated, emptySet(), WordDirection.FrenchFirst).frenchFirst)
        assertFalse(WordDeck.of(untranslated, emptySet(), WordDirection.FrenchFirst).frenchFirst)
        val mixed = List(30) { WordDeck.of(translated, emptySet(), WordDirection.Mixed, Random(it)).frenchFirst }
        assertEquals(setOf(true, false), mixed.toSet())
    }
}
