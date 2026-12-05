package com.anton.englishclass.domain.tense

import com.anton.englishclass.domain.Example

enum class TenseLevel { BEGINNER, INTERMEDIATE, ADVANCED, PRACTICAL }

enum class TenseKind { TENSE, COMPARISON }

enum class TenseExerciseType {
    MULTIPLE_CHOICE,
    FILL_BLANK,
    TRANSLATE,
    CORRECT_MISTAKE,
    WORD_ORDER,
    CHOOSE_TENSE,
    WRITE_ORIGINAL,
}

enum class TenseMistakeType {
    WRONG_TENSE,
    WRONG_AUXILIARY,
    INCORRECT_VERB_FORM,
    WORD_ORDER,
    MISSING_PREPOSITION,
    INCORRECT_TIME_EXPRESSION,
    TENSE_CONFUSION,
    OTHER,
}

enum class TenseMastery { NEW, LEARNING, PRACTICING, ALMOST_MASTERED, MASTERED }

enum class TimelineStyle { POINT, RANGE, REPEATED, RESULT, ONGOING }

data class TenseTimeline(
    val style: TimelineStyle,
    val startFraction: Float,
    val endFraction: Float,
    val labelEn: String,
    val labelRu: String,
)

data class TenseComparisonEntry(
    val tenseEn: String,
    val tenseRu: String,
    val sentenceEn: String,
    val sentenceRu: String,
    val whyRu: String,
    val timeMarkersRu: String,
    val timeline: TenseTimeline,
)

data class TenseComparison(
    val introRu: String,
    val entries: List<TenseComparisonEntry>,
)

data class TenseModule(
    val id: String,
    val orderIndex: Int,
    val level: TenseLevel,
    val kind: TenseKind,
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val explanationRu: String,
    val formulaRu: String,
    val usage: List<String>,
    val examples: List<Example>,
    val timeline: TenseTimeline,
    val comparison: TenseComparison?,
    val estimatedMinutes: Int,
)

data class TenseExercise(
    val id: String,
    val moduleId: String,
    val type: TenseExerciseType,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val acceptableAnswers: List<String>,
    val explanationRu: String,
    val mistakeType: TenseMistakeType,
    val optionFeedback: Map<String, String>,
    val extraExampleEn: String?,
    val extraExampleRu: String?,
    val similarExerciseId: String?,
    val isOpenEnded: Boolean,
    val orderIndex: Int,
)

data class TenseAttempt(
    val exerciseId: String,
    val moduleId: String,
    val exerciseType: TenseExerciseType,
    val isCorrect: Boolean,
    val isOpenEnded: Boolean,
    val userAnswer: String,
    val correctAnswer: String,
    val mistakeType: TenseMistakeType?,
    val createdAt: Long,
)

data class TenseReviewState(
    val moduleId: String,
    val stage: Int,
    val dueAt: Long,
    val lastReviewedAt: Long?,
    val successes: Int,
    val lapses: Int,
)

data class TenseModuleSummary(
    val module: TenseModule,
    val attempts: Int,
    val correct: Int,
    val accuracy: Double,
    val mastery: TenseMastery,
    val isUnlocked: Boolean,
    val reviewDueAt: Long?,
    val reviewStage: Int,
    val unlockAfterTitleRu: String? = null,
) {
    val isDue: Boolean
        get() = reviewDueAt != null && reviewDueAt <= System.currentTimeMillis()
    val percent: Int get() = (accuracy * 100).toInt()
}

data class TenseModuleDetail(
    val module: TenseModule,
    val exercises: List<TenseExercise>,
    val summary: TenseModuleSummary?,
)

data class TenseMistakeCount(
    val type: TenseMistakeType,
    val count: Int,
)

data class TenseDashboard(
    val modules: List<TenseModuleSummary>,
    val dueModules: List<TenseModuleSummary>,
    val learnedCount: Int,
    val masteredCount: Int,
    val accuracy: Double,
    val totalAttempts: Int,
    val topMistakes: List<TenseMistakeCount>,
    val recommendedModule: TenseModule?,
    val streak: Int,
    val overallMastery: TenseMastery,
)

data class TenseDailySession(
    val focusModule: TenseModule,
    val revisionExamples: List<Example>,
    val exercises: List<TenseExercise>,
)

data class TenseEvaluation(
    val isCorrect: Boolean?,
    val userAnswer: String,
    val correctAnswer: String,
    val explanationRu: String,
    val mistakeType: TenseMistakeType?,
    val optionFeedback: String?,
    val extraExampleEn: String?,
    val extraExampleRu: String?,
    val similarExerciseId: String?,
)

/**
 * Deliberately simple and transparent SRS ladder.
 * Stage 0 means "review immediately/next session"; stages 1-5 are 1, 3, 7, 14, 30 days.
 */
data class TenseReviewStateSeed(
    val stage: Int,
    val dueAt: Long,
    val lastReviewedAt: Long?,
    val successes: Int,
    val lapses: Int,
)

object TenseReviewScheduler {
    val INTERVAL_DAYS = listOf(0, 1, 3, 7, 14, 30)
    private const val DAY_MS = 24 * 60 * 60 * 1000L

    fun schedule(
        previous: TenseReviewStateSeed?,
        accuracy: Double,
        now: Long,
    ): TenseReviewStateSeed {
        // Repeating a lesson before its scheduled review must not fast-forward
        // the memory ladder. Mistakes still reset it immediately.
        if (previous != null &&
            previous.lastReviewedAt != null &&
            previous.dueAt > now &&
            accuracy >= 0.8
        ) {
            return previous
        }
        val previousStage = previous?.stage ?: 0
        return if (accuracy >= 0.8) {
            val stage = (previousStage + 1).coerceAtMost(INTERVAL_DAYS.lastIndex)
            TenseReviewStateSeed(
                stage = stage,
                dueAt = now + INTERVAL_DAYS[stage] * DAY_MS,
                lastReviewedAt = now,
                successes = (previous?.successes ?: 0) + 1,
                lapses = previous?.lapses ?: 0,
            )
        } else {
            TenseReviewStateSeed(
                stage = 0,
                dueAt = now,
                lastReviewedAt = now,
                successes = 0,
                lapses = (previous?.lapses ?: 0) + 1,
            )
        }
    }
}

object TenseMasteryCalculator {
    fun calculate(correct: Int, total: Int, reviewStage: Int): TenseMastery {
        if (total == 0) return TenseMastery.NEW
        val accuracy = correct.toDouble() / total
        return when {
            total < 4 || accuracy < 0.60 -> TenseMastery.LEARNING
            total < 8 || accuracy < 0.75 || reviewStage < 1 -> TenseMastery.PRACTICING
            total < 12 || accuracy < 0.85 || reviewStage < 3 -> TenseMastery.ALMOST_MASTERED
            else -> TenseMastery.MASTERED
        }
    }
}

object TenseUnlockPolicy {
    /**
     * A module unlocks when the previous available module has at least four
     * assessed answers and 60% accuracy. This prevents skipping straight to
     * advanced tenses based on a single click or quiz.
     */
    fun unlockedModuleIds(summaries: List<TenseModuleSummary>): Set<String> {
        val sorted = summaries.sortedBy { it.module.orderIndex }
        if (sorted.isEmpty()) return emptySet()
        val unlocked = mutableSetOf(sorted.first().module.id)
        for (index in 1 until sorted.size) {
            val previous = sorted[index - 1]
            if (previous.attempts >= 4 && previous.accuracy >= 0.60) {
                unlocked += sorted[index].module.id
            } else {
                break
            }
        }
        return unlocked
    }
}

object TenseAnswerChecker {
    private const val RUSSIAN_STOP_WORDS =
        "это что как для или если при над под без был была были быть есть его её их мне меня нас вас они она оно мы вы ты он я"

    fun evaluate(
        exercise: TenseExercise,
        userAnswer: String,
        selectedOption: String? = null,
    ): TenseEvaluation {
        val answer = selectedOption ?: userAnswer.trim()
        if (exercise.isOpenEnded) {
            return TenseEvaluation(
                isCorrect = null,
                userAnswer = answer,
                correctAnswer = "",
                explanationRu = exercise.explanationRu,
                mistakeType = null,
                optionFeedback = null,
                extraExampleEn = exercise.extraExampleEn,
                extraExampleRu = exercise.extraExampleRu,
                similarExerciseId = exercise.similarExerciseId,
            )
        }
        val normalized = normalize(answer)
        val accepted = exercise.allAcceptedAnswers.any { normalize(it) == normalized }
        val isCorrect = accepted
        val optionFeedback = if (!isCorrect && selectedOption != null) {
            exercise.optionFeedback[selectedOption]
        } else {
            null
        }
        return TenseEvaluation(
            isCorrect = isCorrect,
            userAnswer = answer,
            correctAnswer = exercise.correctAnswer,
            explanationRu = exercise.explanationRu,
            mistakeType = if (isCorrect) null else exercise.mistakeType,
            optionFeedback = optionFeedback,
            extraExampleEn = exercise.extraExampleEn,
            extraExampleRu = exercise.extraExampleRu,
            similarExerciseId = exercise.similarExerciseId,
        )
    }

    fun normalize(value: String): String = value
        .lowercase()
        .replace('’', '\'')
        .replace(Regex("[^\\p{L}\\p{N}'\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    /** Kept for future flexible translation checking. */
    @Suppress("unused")
    private fun tokenOverlap(reference: String, answer: String): Double {
        val ref = normalize(reference).split(' ').filter { it.length >= 3 && it !in RUSSIAN_STOP_WORDS }
        val user = normalize(answer).split(' ').toSet()
        if (ref.isEmpty()) return 0.0
        return ref.count { it in user }.toDouble() / ref.size
    }
}

val TenseExercise.allAcceptedAnswers: List<String>
    get() = (listOf(correctAnswer) + acceptableAnswers).filter { it.isNotBlank() }.distinct()
