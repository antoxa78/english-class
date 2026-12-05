package com.anton.englishclass.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalFeedbackEngineTest {
    @Test
    fun catchesSinceWithPresentContinuous() {
        val feedback = LocalFeedbackEngine.reviewWriting("I am working here since 2021.")
        assertTrue(feedback.corrected.contains("I have been working here since"))
        assertTrue(feedback.explanationRu.contains("Present Perfect Continuous"))
    }

    @Test
    fun catchesDoublePastAfterDidnt() {
        val feedback = LocalFeedbackEngine.reviewWriting("I didn't went to the workshop.")
        assertTrue(feedback.corrected.contains("didn't go"))
    }

    @Test
    fun catchesThirdPersonDoes() {
        val feedback = LocalFeedbackEngine.reviewWriting("He don't work here.")
        assertTrue(feedback.corrected.contains("He doesn't"))
    }

    @Test
    fun catchesRussianCalqueAgree() {
        val feedback = LocalFeedbackEngine.reviewWriting("I am agree with you.")
        assertTrue(feedback.corrected.contains("I agree"))
    }

    @Test
    fun addsFinalPunctuationAndDoesNotClaimFullChecking() {
        val feedback = LocalFeedbackEngine.reviewWriting("I check the sensor every morning")
        assertTrue(feedback.corrected.endsWith("."))
        assertTrue(feedback.explanationRu.contains("не полная проверка", ignoreCase = true))
    }

    @Test
    fun conversationDoesNotInterruptWhenNoRuleFires() {
        assertNull(LocalFeedbackEngine.reviewConversation("The machine is working well today."))
    }
}
