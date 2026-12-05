package com.anton.englishclass.data

import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.TenseAccuracyRow
import com.anton.englishclass.database.TenseMistakeCountRow
import com.anton.englishclass.database.toDomain
import com.anton.englishclass.domain.tense.TenseDashboard
import com.anton.englishclass.domain.tense.TenseDailySession
import com.anton.englishclass.domain.tense.TenseEvaluation
import com.anton.englishclass.domain.tense.TenseExercise
import com.anton.englishclass.domain.tense.TenseExerciseType
import com.anton.englishclass.domain.tense.TenseMastery
import com.anton.englishclass.domain.tense.TenseMasteryCalculator
import com.anton.englishclass.domain.tense.TenseMistakeCount
import com.anton.englishclass.domain.tense.TenseMistakeType
import com.anton.englishclass.domain.tense.TenseModule
import com.anton.englishclass.domain.tense.TenseModuleDetail
import com.anton.englishclass.domain.tense.TenseModuleSummary
import com.anton.englishclass.domain.tense.TenseReviewScheduler
import com.anton.englishclass.domain.tense.TenseReviewStateSeed
import com.anton.englishclass.domain.tense.TenseUnlockPolicy
import com.anton.englishclass.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TenseRepository @Inject constructor(
    private val database: AppDatabase,
    private val progressRepository: ProgressRepository,
) {
    private val tenseDao = database.tenseDao()
    private val progressDao = database.progressDao()

    fun observeModuleSummaries(): Flow<List<TenseModuleSummary>> = combine(
        tenseDao.observeModules(),
        tenseDao.observeModuleAccuracy(),
        tenseDao.observeReviewStates(),
    ) { moduleEntities, accuracyRows, reviewStates ->
        val modules = moduleEntities.map { it.toDomain() }.sortedBy { it.orderIndex }
        val accuracyByModule = accuracyRows.associateBy { it.moduleId }
        val reviewsByModule = reviewStates.associateBy { it.moduleId }
        val preliminary = modules.map { module ->
            val accuracy = accuracyByModule[module.id] ?: TenseAccuracyRow(module.id, 0, 0)
            val review = reviewsByModule[module.id]
            TenseModuleSummary(
                module = module,
                attempts = accuracy.total,
                correct = accuracy.correct,
                accuracy = if (accuracy.total == 0) 0.0
                else accuracy.correct.toDouble() / accuracy.total,
                mastery = TenseMasteryCalculator.calculate(
                    correct = accuracy.correct,
                    total = accuracy.total,
                    reviewStage = review?.stage ?: 0,
                ),
                isUnlocked = false,
                reviewDueAt = review?.dueAt,
                reviewStage = review?.stage ?: 0,
            )
        }
        val unlockedIds = TenseUnlockPolicy.unlockedModuleIds(preliminary)
        preliminary.mapIndexed { index, summary ->
            val previous = preliminary.getOrNull(index - 1)
            summary.copy(
                isUnlocked = summary.module.id in unlockedIds,
                unlockAfterTitleRu = if (summary.module.id in unlockedIds) null
                else previous?.module?.titleRu,
            )
        }
    }

    fun observeDashboard(): Flow<TenseDashboard> = combine(
        observeModuleSummaries(),
        tenseDao.observeTotals(),
        tenseDao.observeMistakeCounts(),
        progressRepository.observeDashboard(),
    ) { summaries, totals, mistakeRows, appDashboard ->
        val dueModules = summaries.filter { it.isDue && it.isUnlocked }
        val learned = summaries.count { it.attempts > 0 }
        val mastered = summaries.count { it.mastery == TenseMastery.MASTERED }
        val recommended = summaries
            .filter { it.isUnlocked }
            .filter { it.mastery != TenseMastery.MASTERED || it.isDue }
            .minByOrNull { summary ->
                val dueBonus = if (summary.isDue) -0.3 else 0.0
                summary.accuracy + dueBonus
            }
            ?: summaries.firstOrNull { it.isUnlocked }
        TenseDashboard(
            modules = summaries,
            dueModules = dueModules,
            learnedCount = learned,
            masteredCount = mastered,
            accuracy = if (totals.total == 0) 0.0 else totals.correct.toDouble() / totals.total,
            totalAttempts = totals.total,
            topMistakes = mistakeRows.mapNotNull { row ->
                runCatching { TenseMistakeType.valueOf(row.mistakeType) }.getOrNull()
                    ?.let { TenseMistakeCount(it, row.count) }
            }.take(4),
            recommendedModule = recommended?.module,
            streak = appDashboard.streak,
            overallMastery = TenseMasteryCalculator.calculate(
                correct = totals.correct,
                total = totals.total,
                reviewStage = summaries.maxOfOrNull { it.reviewStage } ?: 0,
            ),
        )
    }

    suspend fun getModuleDetail(moduleId: String): TenseModuleDetail? {
        val moduleEntity = tenseDao.getModule(moduleId) ?: return null
        val module = moduleEntity.toDomain()
        val exercises = tenseDao.getExercises(moduleId).map { it.toDomain() }
        val summaries = currentSummaries()
        val summary = summaries.firstOrNull { it.module.id == moduleId }
        return TenseModuleDetail(module, exercises, summary)
    }

    suspend fun getModule(moduleId: String): TenseModule? =
        tenseDao.getModule(moduleId)?.toDomain()

    suspend fun getExercise(exerciseId: String): TenseExercise? =
        tenseDao.getExercise(exerciseId)?.toDomain()

    suspend fun recordAttempt(
        exercise: TenseExercise,
        evaluation: TenseEvaluation,
    ) {
        val now = System.currentTimeMillis()
        val openEnded = exercise.isOpenEnded
        val storedCorrect = evaluation.isCorrect ?: true
        tenseDao.insertAttempt(
            com.anton.englishclass.database.TenseAttemptEntity(
                exerciseId = exercise.id,
                moduleId = exercise.moduleId,
                exerciseType = exercise.type.name,
                isCorrect = storedCorrect,
                isOpenEnded = openEnded,
                userAnswer = evaluation.userAnswer.take(1000),
                correctAnswer = exercise.correctAnswer,
                mistakeType = evaluation.mistakeType?.name,
                createdAt = now,
            ),
        )
        progressDao.incrementDailyActivity(
            date = TimeUtils.todayKey(),
            exercises = 1,
            lessons = 0,
            words = 0,
            sessions = 0,
            now = now,
        )
        progressDao.incrementSkill(
            key = "tense_trainer",
            correctIncrement = if (openEnded || storedCorrect) 1 else 0,
            totalIncrement = 1,
            now = now,
        )
    }

    suspend fun scheduleReview(moduleId: String, accuracy: Double) {
        val now = System.currentTimeMillis()
        val previous = tenseDao.getReviewState(moduleId)?.let {
            TenseReviewStateSeed(
                stage = it.stage,
                dueAt = it.dueAt,
                lastReviewedAt = it.lastReviewedAt,
                successes = it.successes,
                lapses = it.lapses,
            )
        }
        val next = TenseReviewScheduler.schedule(previous, accuracy, now)
        tenseDao.upsertReviewState(
            com.anton.englishclass.database.TenseReviewStateEntity(
                moduleId = moduleId,
                stage = next.stage,
                dueAt = next.dueAt,
                lastReviewedAt = next.lastReviewedAt,
                successes = next.successes,
                lapses = next.lapses,
            ),
        )
    }

    suspend fun buildDailySession(): TenseDailySession? {
        val summaries = currentSummaries()
        val unlocked = summaries.filter { it.isUnlocked }
        if (unlocked.isEmpty()) return null
        val due = unlocked.filter { it.isDue }
        val focus = when {
            due.isNotEmpty() -> due.minByOrNull { it.accuracy }!!
            else -> unlocked.minByOrNull {
                if (it.mastery == TenseMastery.NEW) 0.75 else it.accuracy
            } ?: unlocked.first()
        }
        val unlockedIds = unlocked.map { it.module.id }.toSet()
        val allExercises = tenseDao.getAllExercises()
            .map { it.toDomain() }
            .filter { it.moduleId in unlockedIds }
        val accuracyByModule = unlocked.associate { it.module.id to it.accuracy }
        val regular = allExercises
            .filter {
                it.type != TenseExerciseType.TRANSLATE &&
                    it.type != TenseExerciseType.WRITE_ORIGINAL
            }
            .sortedWith(
                compareBy<TenseExercise> { accuracyByModule[it.moduleId] ?: 0.0 }
                    .thenBy { it.orderIndex },
            )
            .take(5)
        val translation = allExercises.firstOrNull { it.type == TenseExerciseType.TRANSLATE }
        val creation = allExercises.firstOrNull { it.type == TenseExerciseType.WRITE_ORIGINAL }
        val sessionExercises = buildList {
            addAll(regular)
            translation?.let { if (it !in this) add(it) }
            creation?.let { if (it !in this) add(it) }
        }.distinctBy { it.id }
        if (sessionExercises.isEmpty()) return null
        return TenseDailySession(
            focusModule = focus.module,
            revisionExamples = focus.module.examples.take(3),
            exercises = sessionExercises,
        )
    }

    private suspend fun currentSummaries(): List<TenseModuleSummary> {
        val modules = tenseDao.getModules().map { it.toDomain() }.sortedBy { it.orderIndex }
        val accuracyByModule = tenseDao.getModuleAccuracy().associateBy { it.moduleId }
        val reviewsByModule = tenseDao.getReviewStates().associateBy { it.moduleId }
        val preliminary = modules.map { module ->
            val accuracy = accuracyByModule[module.id] ?: TenseAccuracyRow(module.id, 0, 0)
            val review = reviewsByModule[module.id]
            TenseModuleSummary(
                module = module,
                attempts = accuracy.total,
                correct = accuracy.correct,
                accuracy = if (accuracy.total == 0) 0.0
                else accuracy.correct.toDouble() / accuracy.total,
                mastery = TenseMasteryCalculator.calculate(
                    correct = accuracy.correct,
                    total = accuracy.total,
                    reviewStage = review?.stage ?: 0,
                ),
                isUnlocked = false,
                reviewDueAt = review?.dueAt,
                reviewStage = review?.stage ?: 0,
            )
        }
        val unlockedIds = TenseUnlockPolicy.unlockedModuleIds(preliminary)
        return preliminary.mapIndexed { index, summary ->
            val previous = preliminary.getOrNull(index - 1)
            summary.copy(
                isUnlocked = summary.module.id in unlockedIds,
                unlockAfterTitleRu = if (summary.module.id in unlockedIds) null
                else previous?.module?.titleRu,
            )
        }
    }
}
