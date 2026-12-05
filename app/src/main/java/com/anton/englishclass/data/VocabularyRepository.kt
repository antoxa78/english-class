package com.anton.englishclass.data

import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.toDomain
import com.anton.englishclass.database.UserVocabularyEntity
import com.anton.englishclass.domain.SrsGrade
import com.anton.englishclass.domain.SrsScheduler
import com.anton.englishclass.domain.SrsState
import com.anton.englishclass.domain.VocabularyCard
import com.anton.englishclass.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VocabularyRepository @Inject constructor(
    private val database: AppDatabase,
) {
    private val vocabularyDao = database.vocabularyDao()
    private val userVocabularyDao = database.userVocabularyDao()
    private val progressDao = database.progressDao()

    fun observeCatalog(
        category: String?,
        query: String,
        savedOnly: Boolean = false,
    ): Flow<List<VocabularyCard>> {
        val now = System.currentTimeMillis()
        val flow = if (savedOnly) {
            vocabularyDao.observeSaved(category, query.trim())
        } else {
            vocabularyDao.observeCatalog(category, query.trim())
        }
        return flow.map { rows -> rows.map { it.toDomain(now) } }
    }

    suspend fun getDueCards(limit: Int = 20): List<VocabularyCard> {
        val now = System.currentTimeMillis()
        return vocabularyDao.getDueCards(now, limit).map { it.toDomain(now) }
    }

    fun observeDueCount(): Flow<Int> =
        userVocabularyDao.observeDueCount(System.currentTimeMillis())

    fun observeSavedCount(): Flow<Int> = userVocabularyDao.observeSavedCount()

    suspend fun getRandomTranslations(excludeId: String, limit: Int = 6): List<String> =
        vocabularyDao.getRandomTranslations(excludeId, limit)

    suspend fun toggleSaved(wordId: String): Boolean {
        val existing = userVocabularyDao.getById(wordId)
        return if (existing != null) {
            userVocabularyDao.deleteById(wordId)
            false
        } else {
            val now = System.currentTimeMillis()
            userVocabularyDao.insert(
                UserVocabularyEntity(
                    vocabularyId = wordId,
                    savedAt = now,
                    // New cards are immediately available for review. Using 0 also
                    // keeps count queries correct when their "now" was captured earlier.
                    dueAt = 0L,
                    intervalDays = 0,
                    easeFactor = 2.5,
                    repetitions = 0,
                    lapses = 0,
                    lastReviewedAt = null,
                ),
            )
            true
        }
    }

    /** Returns the next due timestamp after scheduling. */
    suspend fun review(wordId: String, correct: Boolean): Long {
        val now = System.currentTimeMillis()
        val existing = userVocabularyDao.getById(wordId) ?: UserVocabularyEntity(
            vocabularyId = wordId,
            savedAt = now,
            dueAt = now,
            intervalDays = 0,
            easeFactor = 2.5,
            repetitions = 0,
            lapses = 0,
            lastReviewedAt = null,
        )
        val scheduled = SrsScheduler.schedule(
            state = SrsState(
                intervalDays = existing.intervalDays,
                easeFactor = existing.easeFactor,
                repetitions = existing.repetitions,
                lapses = existing.lapses,
                dueAt = existing.dueAt,
                lastReviewedAt = existing.lastReviewedAt,
            ),
            grade = if (correct) SrsGrade.GOOD else SrsGrade.AGAIN,
            now = now,
        )
        userVocabularyDao.insert(
            existing.copy(
                dueAt = scheduled.dueAt,
                intervalDays = scheduled.intervalDays,
                easeFactor = scheduled.easeFactor,
                repetitions = scheduled.repetitions,
                lapses = scheduled.lapses,
                lastReviewedAt = scheduled.lastReviewedAt,
            ),
        )
        progressDao.incrementSkill(
            key = "vocabulary",
            correctIncrement = if (correct) 1 else 0,
            totalIncrement = 1,
            now = now,
        )
        progressDao.incrementDailyActivity(
            date = TimeUtils.todayKey(),
            exercises = 0,
            lessons = 0,
            words = 1,
            sessions = 0,
            now = now,
        )
        return scheduled.dueAt
    }
}
