package com.anton.englishclass.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TenseDao {
    @Query("SELECT * FROM tense_modules ORDER BY orderIndex")
    fun observeModules(): Flow<List<TenseModuleEntity>>

    @Query("SELECT * FROM tense_modules WHERE id = :moduleId LIMIT 1")
    suspend fun getModule(moduleId: String): TenseModuleEntity?

    @Query("SELECT * FROM tense_modules ORDER BY orderIndex")
    suspend fun getModules(): List<TenseModuleEntity>

    @Query("SELECT * FROM tense_review_state")
    suspend fun getReviewStates(): List<TenseReviewStateEntity>

    @Query("SELECT * FROM tense_exercises WHERE moduleId = :moduleId ORDER BY orderIndex")
    suspend fun getExercises(moduleId: String): List<TenseExerciseEntity>

    @Query("SELECT * FROM tense_exercises WHERE id = :exerciseId LIMIT 1")
    suspend fun getExercise(exerciseId: String): TenseExerciseEntity?

    @Query("SELECT * FROM tense_exercises ORDER BY moduleId, orderIndex")
    suspend fun getAllExercises(): List<TenseExerciseEntity>

    @Query("SELECT * FROM tense_review_state")
    fun observeReviewStates(): Flow<List<TenseReviewStateEntity>>

    @Query("SELECT * FROM tense_review_state WHERE moduleId = :moduleId LIMIT 1")
    suspend fun getReviewState(moduleId: String): TenseReviewStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewState(state: TenseReviewStateEntity)

    @Query(
        """
        SELECT moduleId,
               SUM(CASE WHEN isCorrect THEN 1 ELSE 0 END) AS correct,
               COUNT(*) AS total
        FROM tense_attempts
        WHERE isOpenEnded = 0
        GROUP BY moduleId
        """,
    )
    fun observeModuleAccuracy(): Flow<List<TenseAccuracyRow>>

    @Query(
        """
        SELECT moduleId,
               SUM(CASE WHEN isCorrect THEN 1 ELSE 0 END) AS correct,
               COUNT(*) AS total
        FROM tense_attempts
        WHERE isOpenEnded = 0
        GROUP BY moduleId
        """,
    )
    suspend fun getModuleAccuracy(): List<TenseAccuracyRow>

    @Query(
        """
        SELECT mistakeType, COUNT(*) AS count
        FROM tense_attempts
        WHERE isCorrect = 0 AND isOpenEnded = 0 AND mistakeType IS NOT NULL
        GROUP BY mistakeType
        ORDER BY count DESC
        """,
    )
    fun observeMistakeCounts(): Flow<List<TenseMistakeCountRow>>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isCorrect THEN 1 ELSE 0 END), 0) AS correct,
               COUNT(*) AS total
        FROM tense_attempts
        WHERE isOpenEnded = 0
        """,
    )
    fun observeTotals(): Flow<TenseTotalsRow>

    @Query("SELECT COUNT(*) FROM tense_attempts")
    fun observeAttemptCount(): Flow<Int>

    @Insert
    suspend fun insertAttempt(attempt: TenseAttemptEntity)

    @Query("SELECT * FROM tense_attempts ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecentAttempts(limit: Int = 20): Flow<List<TenseAttemptEntity>>

    @Query("SELECT * FROM tense_attempts")
    suspend fun getAllAttemptsForBackup(): List<TenseAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttemptsForBackup(items: List<TenseAttemptEntity>)

    @Query("SELECT * FROM tense_review_state")
    suspend fun getAllReviewStatesForBackup(): List<TenseReviewStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewStatesForBackup(items: List<TenseReviewStateEntity>)

    @Query("DELETE FROM tense_attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM tense_review_state")
    suspend fun clearReviewStates()

    @Query("SELECT COUNT(*) FROM tense_modules")
    suspend fun moduleCount(): Int

    @Query("SELECT COUNT(*) FROM tense_exercises")
    suspend fun exerciseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(items: List<TenseModuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(items: List<TenseExerciseEntity>)
}
