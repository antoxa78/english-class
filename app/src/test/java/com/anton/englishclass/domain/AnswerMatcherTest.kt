package com.anton.englishclass.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerMatcherTest {
    private val exercise = Exercise(
        id = "x",
        lessonId = null,
        grammarTopicId = null,
        type = ExerciseType.TRANSLATE,
        prompt = "Переведите",
        options = emptyList(),
        correctAnswer = "I have been working here since 2021.",
        acceptableAnswers = listOf("I've been working here since 2021."),
        explanationRu = "",
        isReview = false,
        orderIndex = 0,
    )

    @Test
    fun ignoresCasePunctuationAndExtraSpaces() {
        assertTrue(AnswerMatcher.isCorrect("  i HAVE been working here since 2021 ", exercise))
    }

    @Test
    fun acceptsContractionVariant() {
        assertTrue(AnswerMatcher.isCorrect("I've been working here since 2021", exercise))
    }

    @Test
    fun rejectsDifferentAnswer() {
        assertFalse(AnswerMatcher.isCorrect("I am working here since 2021", exercise))
    }

    @Test
    fun normalisesCurlyApostrophe() {
        assertEquals("i've", AnswerMatcher.normalize("I’ve"))
    }

    @Test
    fun pronunciationSimilarityIsWordLevel() {
        val score = AnswerMatcher.wordSimilarity(
            "I think this machine is working",
            "I think this machine is working now",
        )
        assertEquals(1.0, score, 0.001)
    }
}
