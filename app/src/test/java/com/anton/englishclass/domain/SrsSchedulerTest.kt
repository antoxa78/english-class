package com.anton.englishclass.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SrsSchedulerTest {
    private val now = 1_700_000_000_000L
    private val day = 24 * 60 * 60 * 1000L

    @Test
    fun newWord_goodReview_schedulesTomorrow() {
        val result = SrsScheduler.schedule(
            SrsState(dueAt = now),
            SrsGrade.GOOD,
            now,
        )
        assertEquals(1, result.intervalDays)
        assertEquals(1, result.repetitions)
        assertEquals(now + day, result.dueAt)
    }

    @Test
    fun secondGoodReview_usesThreeDayStep() {
        val first = SrsScheduler.schedule(SrsState(dueAt = now), SrsGrade.GOOD, now)
        val second = SrsScheduler.schedule(first, SrsGrade.GOOD, now + day)
        assertEquals(3, second.intervalDays)
    }

    @Test
    fun wrongAnswer_resetsRepetitionsAndReturnsSoon() {
        val state = SrsState(intervalDays = 10, repetitions = 5, easeFactor = 2.4, dueAt = now)
        val result = SrsScheduler.schedule(state, SrsGrade.AGAIN, now)
        assertEquals(0, result.repetitions)
        assertEquals(state.lapses + 1, result.lapses)
        assertEquals(now + 10 * 60 * 1000L, result.dueAt)
    }

    @Test
    fun easyFirstReview_usesTwoDayStep() {
        val result = SrsScheduler.schedule(SrsState(dueAt = now), SrsGrade.EASY, now)
        assertEquals(2, result.intervalDays)
        assertTrue(result.easeFactor > 2.5)
    }

    @Test
    fun easeFactor_neverDropsBelowMinimum() {
        var state = SrsState(dueAt = now, easeFactor = 1.3)
        repeat(5) {
            state = SrsScheduler.schedule(state, SrsGrade.AGAIN, now)
        }
        assertTrue(state.easeFactor >= 1.3)
    }
}
