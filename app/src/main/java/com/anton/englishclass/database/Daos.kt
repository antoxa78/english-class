package com.anton.englishclass.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GrammarTopicDao {
    @Query("SELECT * FROM grammar_topics ORDER BY orderIndex")
    fun observeAll(): Flow<List<GrammarTopicEntity>>

    @Query("SELECT * FROM grammar_topics ORDER BY orderIndex")
    suspend fun getAll(): List<GrammarTopicEntity>

    @Query("SELECT * FROM grammar_topics WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): GrammarTopicEntity?

    @Query("SELECT COUNT(*) FROM grammar_topics")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GrammarTopicEntity>)
}

@Dao
interface LessonDao {
    @Query(
        """
        SELECT l.*,
               p.completedAt AS progressCompletedAt,
               p.exercisesCorrect AS progressCorrect,
               p.exercisesTotal AS progressTotal,
               p.challengeDone AS progressChallengeDone
        FROM lessons l
        LEFT JOIN lesson_progress p ON p.lessonId = l.id
        WHERE l.source = :source
        ORDER BY l.orderIndex
        """,
    )
    fun observeLessonsWithProgressBySource(source: String): Flow<List<LessonWithProgressRow>>

    @Query("SELECT * FROM lessons ORDER BY orderIndex")
    suspend fun getAll(): List<LessonEntity>

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LessonEntity?

    @Query(
        """
        SELECT l.* FROM lessons l
        LEFT JOIN lesson_progress p ON p.lessonId = l.id
        WHERE p.completedAt IS NULL AND l.source = :source
        ORDER BY l.orderIndex
        LIMIT 1
        """,
    )
    suspend fun getNextIncomplete(source: String = "CURATED"): LessonEntity?

    @Query(
        """
        SELECT COUNT(*) FROM lessons l
        INNER JOIN lesson_progress p ON p.lessonId = l.id
        WHERE p.completedAt IS NOT NULL AND l.source = :source
        """,
    )
    fun observeCompletedCountBySource(source: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM lessons WHERE source = :source")
    fun observeTotalCountBySource(source: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM lessons WHERE source = :source")
    suspend fun countBySource(source: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LessonEntity>)
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY isReview, orderIndex")
    suspend fun getForLesson(lessonId: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE grammarTopicId = :topicId ORDER BY isReview, orderIndex")
    suspend fun getForTopic(topicId: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE grammarTopicId = :topicId AND lessonId IS NULL ORDER BY isReview, orderIndex")
    suspend fun getStandaloneForTopic(topicId: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExerciseEntity?

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExerciseEntity>)
}

@Dao
interface VocabularyDao {
    @Query(
        """
        SELECT v.*, uv.savedAt AS savedAt, uv.dueAt AS dueAt, uv.intervalDays AS intervalDays,
               uv.easeFactor AS easeFactor, uv.repetitions AS repetitions, uv.lapses AS lapses,
               uv.lastReviewedAt AS lastReviewedAt
        FROM vocabulary v
        LEFT JOIN user_vocabulary uv ON uv.vocabularyId = v.id
        WHERE (:category IS NULL OR v.category = :category)
          AND (:query = '' OR v.word LIKE '%' || :query || '%' OR v.translationRu LIKE '%' || :query || '%')
        ORDER BY v.category, v.word
        """,
    )
    fun observeCatalog(category: String?, query: String): Flow<List<VocabularyCardRow>>

    @Query(
        """
        SELECT v.*, uv.savedAt AS savedAt, uv.dueAt AS dueAt, uv.intervalDays AS intervalDays,
               uv.easeFactor AS easeFactor, uv.repetitions AS repetitions, uv.lapses AS lapses,
               uv.lastReviewedAt AS lastReviewedAt
        FROM vocabulary v
        INNER JOIN user_vocabulary uv ON uv.vocabularyId = v.id
        WHERE uv.savedAt IS NOT NULL
          AND (:category IS NULL OR v.category = :category)
          AND (:query = '' OR v.word LIKE '%' || :query || '%' OR v.translationRu LIKE '%' || :query || '%')
        ORDER BY uv.savedAt DESC
        """,
    )
    fun observeSaved(category: String?, query: String): Flow<List<VocabularyCardRow>>

    @Query(
        """
        SELECT v.*, uv.savedAt AS savedAt, uv.dueAt AS dueAt, uv.intervalDays AS intervalDays,
               uv.easeFactor AS easeFactor, uv.repetitions AS repetitions, uv.lapses AS lapses,
               uv.lastReviewedAt AS lastReviewedAt
        FROM vocabulary v
        INNER JOIN user_vocabulary uv ON uv.vocabularyId = v.id
        WHERE uv.dueAt <= :now
        ORDER BY uv.dueAt
        LIMIT :limit
        """,
    )
    suspend fun getDueCards(now: Long, limit: Int = 20): List<VocabularyCardRow>

    @Query("SELECT * FROM vocabulary WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): VocabularyEntity?

    @Query("SELECT translationRu FROM vocabulary WHERE id != :excludeId ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomTranslations(excludeId: String, limit: Int): List<String>

    @Query("SELECT COUNT(*) FROM vocabulary")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<VocabularyEntity>)
}

@Dao
interface ExpressionDao {
    @Query("SELECT * FROM expressions ORDER BY orderIndex")
    fun observeAll(): Flow<List<ExpressionEntity>>

    @Query("SELECT * FROM expressions ORDER BY orderIndex")
    suspend fun getAll(): List<ExpressionEntity>

    @Query("SELECT * FROM expressions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExpressionEntity?

    @Query("SELECT COUNT(*) FROM expressions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExpressionEntity>)
}

@Dao
interface UserVocabularyDao {
    @Query("SELECT * FROM user_vocabulary WHERE vocabularyId = :id LIMIT 1")
    suspend fun getById(id: String): UserVocabularyEntity?

    @Query("SELECT * FROM user_vocabulary")
    suspend fun getAll(): List<UserVocabularyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: UserVocabularyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<UserVocabularyEntity>)

    @Query("DELETE FROM user_vocabulary WHERE vocabularyId = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM user_vocabulary")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM user_vocabulary")
    fun observeSavedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_vocabulary WHERE dueAt <= :now")
    fun observeDueCount(now: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_vocabulary WHERE dueAt <= :now")
    suspend fun getDueCount(now: Long): Int

    @Query("SELECT COUNT(*) FROM user_vocabulary WHERE repetitions >= 1")
    fun observeLearnedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_vocabulary WHERE repetitions >= 2")
    fun observeStrongCount(): Flow<Int>
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllLessonProgress(): List<LessonProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonProgressAll(items: List<LessonProgressEntity>)

    @Query("SELECT * FROM exercise_attempts ORDER BY createdAt")
    suspend fun getAllAttempts(): List<ExerciseAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ExerciseAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempts(items: List<ExerciseAttemptEntity>)

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isCorrect THEN 1 ELSE 0 END), 0) AS correct,
               COUNT(*) AS total
        FROM exercise_attempts
        """,
    )
    fun observeAttemptTotals(): Flow<CountPair>

    @Query(
        """
        SELECT a.grammarTopicId AS topicId, g.titleRu AS titleRu,
               SUM(CASE WHEN a.isCorrect THEN 1 ELSE 0 END) AS correct,
               COUNT(*) AS total
        FROM exercise_attempts a
        INNER JOIN grammar_topics g ON g.id = a.grammarTopicId
        WHERE a.grammarTopicId IS NOT NULL
        GROUP BY a.grammarTopicId, g.titleRu
        ORDER BY (1.0 * SUM(CASE WHEN a.isCorrect THEN 1 ELSE 0 END) / COUNT(*)) ASC
        """,
    )
    fun observeTopicAccuracy(): Flow<List<TopicAccuracyRow>>

    @Query(
        """
        SELECT COUNT(*) FROM (
            SELECT a.grammarTopicId
            FROM exercise_attempts a
            WHERE a.grammarTopicId IS NOT NULL
            GROUP BY a.grammarTopicId
            HAVING COUNT(*) >= 4
               AND (1.0 * SUM(CASE WHEN a.isCorrect THEN 1 ELSE 0 END) / COUNT(*)) >= 0.8
        )
        """,
    )
    fun observeMasteredTopicCount(): Flow<Int>

    @Query(
        """
        SELECT e.prompt AS prompt, a.userAnswer AS userAnswer, a.correctAnswer AS correctAnswer,
               e.explanationRu AS explanationRu, g.titleRu AS topicTitle, a.createdAt AS createdAt
        FROM exercise_attempts a
        LEFT JOIN exercises e ON e.id = a.exerciseId
        LEFT JOIN grammar_topics g ON g.id = a.grammarTopicId
        WHERE a.isCorrect = 0
        ORDER BY a.createdAt DESC
        LIMIT :limit
        """,
    )
    fun observeRecentMistakes(limit: Int = 5): Flow<List<RecentMistakeRow>>

    @Query("SELECT * FROM skill_stats")
    fun observeSkillStats(): Flow<List<SkillStatEntity>>

    @Query("SELECT * FROM skill_stats")
    suspend fun getSkillStats(): List<SkillStatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillStats(items: List<SkillStatEntity>)

    @Query(
        """
        INSERT INTO skill_stats(skillKey, correct, total, lastPracticedAt)
        VALUES (:key, :correctIncrement, :totalIncrement, :now)
        ON CONFLICT(skillKey) DO UPDATE SET
            correct = correct + :correctIncrement,
            total = total + :totalIncrement,
            lastPracticedAt = :now
        """,
    )
    suspend fun incrementSkill(
        key: String,
        correctIncrement: Int,
        totalIncrement: Int,
        now: Long,
    )

    @Query(
        """
        INSERT INTO daily_activity(date, exercises, lessonsCompleted, wordsReviewed, practiceSessions, lastUpdatedAt)
        VALUES (:date, :exercises, :lessons, :words, :sessions, :now)
        ON CONFLICT(date) DO UPDATE SET
            exercises = exercises + :exercises,
            lessonsCompleted = lessonsCompleted + :lessons,
            wordsReviewed = wordsReviewed + :words,
            practiceSessions = practiceSessions + :sessions,
            lastUpdatedAt = :now
        """,
    )
    suspend fun incrementDailyActivity(
        date: String,
        exercises: Int,
        lessons: Int,
        words: Int,
        sessions: Int,
        now: Long,
    )

    @Query("SELECT * FROM daily_activity WHERE date >= :fromDate ORDER BY date")
    fun observeActivitySince(fromDate: String): Flow<List<DailyActivityEntity>>

    @Query(
        """
        SELECT date FROM daily_activity
        WHERE (exercises + lessonsCompleted + wordsReviewed + practiceSessions) > 0
        ORDER BY date DESC
        LIMIT 400
        """,
    )
    fun observeActiveDates(): Flow<List<String>>

    @Query("SELECT * FROM daily_activity")
    suspend fun getAllDailyActivity(): List<DailyActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyActivity(items: List<DailyActivityEntity>)

    @Query("SELECT * FROM exercise_attempts")
    suspend fun getAttemptsForBackup(): List<ExerciseAttemptEntity>

    @Query("DELETE FROM exercise_attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM skill_stats")
    suspend fun clearSkillStats()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivity()
}

@Dao
interface PracticeDao {
    @Insert
    suspend fun insert(session: PracticeSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PracticeSessionEntity>)

    @Query("SELECT * FROM practice_sessions ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 10): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM practice_sessions ORDER BY createdAt DESC")
    suspend fun getAll(): List<PracticeSessionEntity>

    @Query("SELECT COUNT(*) FROM practice_sessions")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM practice_sessions WHERE type = :type")
    fun observeCountByType(type: String): Flow<Int>

    @Query("DELETE FROM practice_sessions")
    suspend fun clear()
}
