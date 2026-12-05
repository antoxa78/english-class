package com.anton.englishclass.domain

/**
 * A deliberately small SM-2 style scheduler.
 * Vocabulary is due at a point in time; a wrong answer returns it in 10 minutes,
 * while successful reviews grow the interval. It is easy to reason about and
 * predictable for a daily 10–20 minute routine.
 */
data class SrsState(
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val dueAt: Long = 0L,
    val lastReviewedAt: Long? = null,
)

enum class SrsGrade { AGAIN, HARD, GOOD, EASY }

object SrsScheduler {
    private const val MIN_EASE = 1.3
    private const val TEN_MINUTES_MS = 10 * 60 * 1000L
    private const val DAY_MS = 24 * 60 * 60 * 1000L

    fun schedule(
        state: SrsState,
        grade: SrsGrade,
        now: Long = System.currentTimeMillis(),
    ): SrsState {
        val ease = state.easeFactor.coerceAtLeast(MIN_EASE)
        return when (grade) {
            SrsGrade.AGAIN -> state.copy(
                intervalDays = 0,
                repetitions = 0,
                lapses = state.lapses + 1,
                easeFactor = (ease - 0.2).coerceAtLeast(MIN_EASE),
                dueAt = now + TEN_MINUTES_MS,
                lastReviewedAt = now,
            )

            SrsGrade.HARD -> {
                val interval = if (state.repetitions == 0) 1 else (state.intervalDays * 1.2).toInt().coerceAtLeast(1)
                state.copy(
                    intervalDays = interval,
                    repetitions = state.repetitions + 1,
                    easeFactor = (ease - 0.15).coerceAtLeast(MIN_EASE),
                    dueAt = now + interval * DAY_MS,
                    lastReviewedAt = now,
                )
            }

            SrsGrade.GOOD -> {
                val interval = when (state.repetitions) {
                    0 -> 1
                    1 -> 3
                    else -> (state.intervalDays * ease).toInt().coerceAtLeast(1)
                }
                state.copy(
                    intervalDays = interval,
                    repetitions = state.repetitions + 1,
                    easeFactor = ease,
                    dueAt = now + interval * DAY_MS,
                    lastReviewedAt = now,
                )
            }

            SrsGrade.EASY -> {
                val interval = when (state.repetitions) {
                    0 -> 2
                    1 -> 5
                    else -> (state.intervalDays * ease * 1.3).toInt().coerceAtLeast(1)
                }
                state.copy(
                    intervalDays = interval,
                    repetitions = state.repetitions + 1,
                    easeFactor = (ease + 0.1).coerceAtMost(3.0),
                    dueAt = now + interval * DAY_MS,
                    lastReviewedAt = now,
                )
            }
        }
    }
}
