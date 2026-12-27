package com.toecly.core.progress

/** Estimated range of the TOEIC Reading score, from 5 to 495. */
data class ScoreRange(val min: Int, val max: Int) {
    /** The single number shown in large: the middle, rounded to 5 points like real scores. */
    val middle: Int get() = (min + max) / 2 / 5 * 5

    /** Equivalent on 990 (Reading x 2), assuming the same level in Listening. */
    val doubled: ScoreRange get() = ScoreRange(min * 2, max * 2)
}

object ReadingScore {
    const val MAX = 495

    /** Highest success rate of each tier, with its score range. */
    private val tiers = listOf(
        0.10 to ScoreRange(5, 60),
        0.20 to ScoreRange(65, 120),
        0.30 to ScoreRange(125, 185),
        0.40 to ScoreRange(190, 240),
        0.50 to ScoreRange(245, 290),
        0.60 to ScoreRange(295, 345),
        0.70 to ScoreRange(350, 395),
        0.80 to ScoreRange(400, 440),
        0.90 to ScoreRange(445, 475),
        1.00 to ScoreRange(480, 495),
    )

    /**
     * Approximates the score from the success rate. The official conversion table is secret, hence
     * a range by tiers. Listening is not estimated.
     */
    fun estimate(correct: Int, total: Int): ScoreRange {
        val rate = if (total == 0) 0.0 else (correct.toDouble() / total).coerceIn(0.0, 1.0)
        return tiers.first { (limit, _) -> rate <= limit }.second
    }
}
