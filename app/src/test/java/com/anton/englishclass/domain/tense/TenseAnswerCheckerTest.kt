package com.anton.englishclass.domain.tense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TenseAnswerCheckerTest {
    private fun exercise(
        type: TenseExerciseType,
        correct: String,
        options: List<String> = emptyList(),
        acceptable: List<String> = emptyList(),
        open: Boolean = false,
    ) = TenseExercise(
        id = "x",
        moduleId = "m",
        type = type,
        prompt = "p",
        options = options,
        correctAnswer = correct,
        acceptableAnswers = acceptable,
        explanationRu = "why",
        mistakeType = TenseMistakeType.WRONG_TENSE,
        optionFeedback = mapOf("wrong" to "Use the correct tense"),
        extraExampleEn = null,
        extraExampleRu = null,
        similarExerciseId = null,
        isOpenEnded = open,
        orderIndex = 0,
    )

    @Test
    fun acceptsExactAndAlternativeTranslations() {
        val ex = exercise(
            TenseExerciseType.TRANSLATE,
            "She doesn't work at weekends.",
            acceptable = listOf("She does not work at weekends."),
        )
        assertTrue(TenseAnswerChecker.evaluate(ex, "she does not work at weekends").isCorrect == true)
        assertFalse(TenseAnswerChecker.evaluate(ex, "She work at weekends").isCorrect == true)
    }

    @Test
    fun checksWordOrderAfterPunctuationNormalisation() {
        val ex = exercise(
            TenseExerciseType.WORD_ORDER,
            "I check the sensor every morning.",
            options = listOf("every", "I", "morning", "check", "the", "sensor"),
        )
        assertTrue(
            TenseAnswerChecker.evaluate(ex, "I check the sensor every morning").isCorrect == true,
        )
    }

    @Test
    fun openEndedTaskIsSavedWithoutBeingGraded() {
        val ex = exercise(
            TenseExerciseType.WRITE_ORIGINAL,
            correct = "",
            open = true,
        )
        val result = TenseAnswerChecker.evaluate(ex, "I work every day.")
        assertNull(result.isCorrect)
        assertEquals("I work every day.", result.userAnswer)
    }

    @Test
    fun optionFeedbackIsAttachedToWrongChoice() {
        val ex = exercise(
            TenseExerciseType.MULTIPLE_CHOICE,
            "writes",
            options = listOf("write", "writes"),
        ).copy(optionFeedback = mapOf("write" to "Use the correct tense"))
        val result = TenseAnswerChecker.evaluate(ex, "", selectedOption = "write")
        assertFalse(result.isCorrect == true)
        assertEquals("Use the correct tense", result.optionFeedback)
    }
}
