package com.anton.englishclass.audio

import com.anton.englishclass.domain.AnswerMatcher

data class PronunciationScore(
    val target: String,
    val recognized: String,
    val percent: Int,
) {
    val messageKey: String
        get() = when {
            percent >= 90 -> "excellent"
            percent >= 75 -> "good"
            percent >= 50 -> "almost"
            else -> "try_again"
        }
}

object PronunciationScorer {
    fun score(target: String, recognized: String): PronunciationScore {
        val similarity = AnswerMatcher.wordSimilarity(target, recognized)
        return PronunciationScore(
            target = target,
            recognized = recognized,
            percent = (similarity * 100).toInt().coerceIn(0, 100),
        )
    }
}
