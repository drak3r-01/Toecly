package com.toecly.core.word

import com.toecly.core.content.ContentSource
import com.toecly.core.content.asObject
import com.toecly.core.content.asString
import com.toecly.core.content.lotPaths
import com.toecly.core.content.parseJsonOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray

enum class PartOfSpeech(val jsonName: String) {
    Noun("noun"),
    Verb("verb"),
    Adjective("adjective"),
    Adverb("adverb"),
    Preposition("preposition"),
    Conjunction("conjunction"),
    Phrase("phrase"),
}

/** One flashcard: a word, its meaning and an example sentence. */
data class WordCard(
    val id: String,
    val word: String,
    val partOfSpeech: PartOfSpeech,
    val definition: String,
    val example: String,
    val french: String?,
)

data class ParsedWordLot(val cards: List<WordCard>, val errors: List<String>)

private val WORD_ID = Regex("""w-\d{3,}""")

/** Parses one lot, a JSON list of cards. Invalid cards are skipped and reported in `errors`. */
fun parseWordLot(json: String): ParsedWordLot {
    val root = parseJsonOrNull(json) as? JsonArray
        ?: return ParsedWordLot(emptyList(), listOf("a lot must be a JSON list"))
    val cards = mutableListOf<WordCard>()
    val errors = mutableListOf<String>()
    root.forEachIndexed { index, item ->
        fun text(key: String) = item.asObject?.get(key).asString?.trim()?.takeIf(String::isNotEmpty)
        val id = text("id")
        val word = text("word")
        val partOfSpeech = PartOfSpeech.entries.find { it.jsonName == text("partOfSpeech") }
        val definition = text("definition")
        val example = text("example")
        val problems = buildList {
            if (id == null || !WORD_ID.matches(id)) add("id must look like w-001")
            if (word == null) add("word is required")
            if (partOfSpeech == null) add("partOfSpeech must be one of ${PartOfSpeech.entries.joinToString { it.jsonName }}")
            if (definition == null) add("definition is required")
            if (example == null) add("example is required")
            if (item.asObject?.containsKey("fr") == true && text("fr") == null) add("fr must be a non-empty string")
        }
        if (problems.isEmpty()) {
            cards += WordCard(id!!, word!!, partOfSpeech!!, definition!!, example!!, text("fr"))
        } else {
            errors += "${id ?: "#$index"}: ${problems.joinToString("; ")}"
        }
    }
    return ParsedWordLot(cards, errors)
}

/** Reads every bundled word card. Invalid cards and repeated ids are dropped. */
suspend fun loadWordCards(content: ContentSource): List<WordCard> = withContext(Dispatchers.Default) {
    content.lotPaths("words").flatMap { parseWordLot(content.readText(it)).cards }.distinctBy { it.id }
}
