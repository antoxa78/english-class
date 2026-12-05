package com.anton.englishclass.domain.tense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TenseReviewSchedulerTest {
    private val now = 1_700_000_000_000L
    private val day = 24 * 60 * 60 * 1000L

    @Test
    fun firstGoodSession_schedulesTomorrow() {
        val state = TenseReviewScheduler.schedule(null, accuracy = 0.9, now = now)
        assertEquals(1, state.stage)
        assertEquals(now + day, state.dueAt)
        assertEquals(1, state.successes)
    }

    @Test
    fun perfectSessionAdvancesThroughLadder() {
        var state: TenseReviewStateSeed? = null
        var time = now
        var lastReviewTime = now
        repeat(5) {
            lastReviewTime = time
            state = TenseReviewScheduler.schedule(state, accuracy = 0.95, now = time)
            time += 40 * day
        }
        assertEquals(5, state!!.stage)
        assertEquals(lastReviewTime + 30 * day, state!!.dueAt)
    }

    @Test
    fun repeatingBeforeDueDoesNotAdvanceLadder() {
        val first = TenseReviewScheduler.schedule(null, 0.9, now)
        val repeated = TenseReviewScheduler.schedule(first, 0.95, now + day / 2)
        assertEquals(first.stage, repeated.stage)
        assertEquals(first.dueAt, repeated.dueAt)
    }

    @Test
    fun mistakeResetsToImmediateReview() {
        val state = TenseReviewScheduler.schedule(
            TenseReviewStateSeed(4, now + day, now, 5, 0),
            accuracy = 0.4,
            now = now,
        )
        assertEquals(0, state.stage)
        assertEquals(now, state.dueAt)
        assertEquals(0, state.successes)
        assertEquals(1, state.lapses)
    }

    @Test
    fun masteryRequiresRepeatedPerformance() {
        assertEquals(TenseMastery.NEW, TenseMasteryCalculator.calculate(0, 0, 0))
        assertEquals(TenseMastery.LEARNING, TenseMasteryCalculator.calculate(3, 3, 0))
        assertEquals(
            TenseMastery.ALMOST_MASTERED,
            TenseMasteryCalculator.calculate(10, 12, 3),
        )
        assertEquals(
            TenseMastery.MASTERED,
            TenseMasteryCalculator.calculate(12, 12, 4),
        )
        assertTrue(TenseMasteryCalculator.calculate(8, 10, 2) != TenseMastery.MASTERED)
    }
}
