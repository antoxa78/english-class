package com.anton.englishclass.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tense_modules")
data class TenseModuleEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val level: String,
    val kind: String,
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val explanationRu: String,
    val formulaRu: String,
    val usageJson: String,
    val examplesJson: String,
    val timelineJson: String,
    val comparisonJson: String?,
    val estimatedMinutes: Int,
    val isAvailable: Boolean,
)

@Entity(tableName = "tense_exercises", indices = [Index("moduleId")])
data class TenseExerciseEntity(
    @PrimaryKey val id: String,
    val moduleId: String,
    val type: String,
    val prompt: String,
    val optionsJson: String,
    val correctAnswer: String,
    val acceptableJson: String,
    val explanationRu: String,
    val mistakeType: String,
    val optionFeedbackJson: String,
    val extraExampleEn: String?,
    val extraExampleRu: String?,
    val similarExerciseId: String?,
    val isOpenEnded: Boolean,
    val orderIndex: Int,
)

@Entity(
    tableName = "tense_attempts",
    indices = [Index("moduleId"), Index("exerciseId"), Index("createdAt")],
)
data class TenseAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val moduleId: String,
    val exerciseType: String,
    val isCorrect: Boolean,
    val isOpenEnded: Boolean,
    val userAnswer: String,
    val correctAnswer: String,
    val mistakeType: String?,
    val createdAt: Long,
)

@Entity(tableName = "tense_review_state")
data class TenseReviewStateEntity(
    @PrimaryKey val moduleId: String,
    val stage: Int,
    val dueAt: Long,
    val lastReviewedAt: Long?,
    val successes: Int,
    val lapses: Int,
)
