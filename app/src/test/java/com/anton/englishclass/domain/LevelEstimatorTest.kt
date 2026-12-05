package com.anton.englishclass.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelEstimatorTest {
    @Test
    fun noEvidence_meansNoReadiness() {
        val result = LevelEstimator.calculate(LevelEstimator.Signals(0, 0, 0, 0, 0, 0))
        assertTrue(result.percent == 0)
        assertFalse(result.canAdvance)
    }

    @Test
    fun strongDemonstratedPerformance_allowsB1Advance() {
        val result = LevelEstimator.calculate(
            LevelEstimator.Signals(
                grammarCorrect = 27,
                grammarTotal = 30,
                strongWords = 40,
                listeningCorrect = 8,
                listeningTotal = 10,
                writingSessions = 8,
            ),
        )
        assertTrue(result.percent >= 80)
        assertTrue(result.canAdvance)
    }

    @Test
    fun smallSample_isDiscounted() {
        val tenAttempts = LevelEstimator.calculate(
            LevelEstimator.Signals(
                grammarCorrect = 3,
                grammarTotal = 3,
                strongWords = 5,
                listeningCorrect = 0,
                listeningTotal = 0,
                writingSessions = 0,
            ),
        )
        val thirtyAttempts = LevelEstimator.calculate(
            LevelEstimator.Signals(
                grammarCorrect = 30,
                grammarTotal = 30,
                strongWords = 40,
                listeningCorrect = 10,
                listeningTotal = 10,
                writingSessions = 8,
            ),
        )
        assertTrue(tenAttempts.percent < thirtyAttempts.percent)
        assertFalse(tenAttempts.canAdvance)
    }
}
