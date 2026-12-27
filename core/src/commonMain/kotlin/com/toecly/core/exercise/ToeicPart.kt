package com.toecly.core.exercise

/** The Reading parts of the TOEIC. Listening (parts 1 to 4) is not covered. */
enum class ToeicPart(val number: Int) {
    Part5(5),
    Part6(6),
    Part7(7),
    ;

    /** Folder of the lots of this part, inside `assets/`. */
    val assetFolder: String get() = "questions/part$number"

    companion object {
        fun fromNumber(number: Int): ToeicPart? = entries.find { it.number == number }
    }
}
