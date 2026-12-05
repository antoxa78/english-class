package com.anton.englishclass.domain

import kotlin.math.abs

/**
 * Compares typed answers without punishing case, punctuation or extra spaces.
 * Curly apostrophes are normalised because Android keyboards often produce them.
 */
object AnswerMatcher {
    fun normalize(value: String): String = value
        .lowercase()
        .replace('’', '\'')
        .replace('‘', '\'')
        .replace(Regex("[^\\p{L}\\p{N}'\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    fun isCorrect(userAnswer: String, exercise: Exercise): Boolean {
        val normalized = normalize(userAnswer)
        if (normalized.isBlank()) return false
        if (exercise.type == ExerciseType.TRANSLATE_TO_RU) {
            return isRussianTranslationAccepted(normalized, exercise)
        }
        return exercise.allAcceptedAnswers.any { normalize(it) == normalized }
    }

    /**
     * Russian translations are open-ended. Exact matching is tried first, then
     * a conservative content-word overlap check so a reasonable paraphrase is
     * not punished. The model translation is always shown in the answer key.
     */
    fun isRussianTranslationAccepted(
        normalizedUserAnswer: String,
        exercise: Exercise,
    ): Boolean {
        if (exercise.allAcceptedAnswers.any { normalize(it) == normalizedUserAnswer }) {
            return true
        }
        val userTokens = normalizedUserAnswer.split(' ').filter { it.isNotBlank() }.toSet()
        return exercise.allAcceptedAnswers.any { reference ->
            val referenceTokens = normalize(reference)
                .split(' ')
                .filter { it.length >= 3 && it !in RUSSIAN_STOP_WORDS }
            if (referenceTokens.isEmpty()) return@any false
            val matches = referenceTokens.count { ref ->
                userTokens.any { token ->
                    token == ref || (abs(token.length - ref.length) <= 2 && levenshtein(token, ref) <= 1)
                }
            }
            matches.toDouble() / referenceTokens.size >= 0.6
        }
    }

    private val RUSSIAN_STOP_WORDS = setOf(
        "это", "что", "как", "для", "или", "если", "при", "над", "под", "без",
        "был", "была", "были", "быть", "есть", "его", "её", "их", "мне", "меня",
        "нас", "вас", "они", "она", "оно", "мы", "вы", "ты", "он", "я",
        "the", "and", "with",
    )

    /** Word-level similarity used for pronunciation feedback. */
    fun wordSimilarity(target: String, recognized: String): Double {
        val targetWords = normalize(target).split(' ').filter { it.isNotBlank() }
        val recognizedWords = normalize(recognized).split(' ').filter { it.isNotBlank() }
        if (targetWords.isEmpty()) return 0.0
        if (recognizedWords.isEmpty()) return 0.0
        var matches = 0
        val used = BooleanArray(recognizedWords.size)
        for (word in targetWords) {
            val index = recognizedWords.indices.firstOrNull { i ->
                !used[i] && (recognizedWords[i] == word || levenshtein(recognizedWords[i], word) <= 1)
            }
            if (index != null) {
                used[index] = true
                matches++
            }
        }
        return matches.toDouble() / targetWords.size
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var previous = IntArray(b.length + 1) { it }
        for (i in a.indices) {
            val current = IntArray(b.length + 1)
            current[0] = i + 1
            for (j in b.indices) {
                val cost = if (a[i] == b[j]) 0 else 1
                current[j + 1] = minOf(
                    current[j] + 1,
                    previous[j + 1] + 1,
                    previous[j] + cost,
                )
            }
            previous = current
        }
        return previous[b.length]
    }
}
