package com.anton.englishclass.database

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class LessonWithProgressRow(
    @Embedded val lesson: LessonEntity,
    @ColumnInfo(name = "progressCompletedAt") val completedAt: Long?,
    @ColumnInfo(name = "progressCorrect") val exercisesCorrect: Int?,
    @ColumnInfo(name = "progressTotal") val exercisesTotal: Int?,
    @ColumnInfo(name = "progressChallengeDone") val challengeDone: Boolean?,
)

data class VocabularyCardRow(
    @Embedded val word: VocabularyEntity,
    @ColumnInfo(name = "savedAt") val savedAt: Long?,
    @ColumnInfo(name = "dueAt") val dueAt: Long?,
    @ColumnInfo(name = "intervalDays") val intervalDays: Int?,
    @ColumnInfo(name = "easeFactor") val easeFactor: Double?,
    @ColumnInfo(name = "repetitions") val repetitions: Int?,
    @ColumnInfo(name = "lapses") val lapses: Int?,
    @ColumnInfo(name = "lastReviewedAt") val lastReviewedAt: Long?,
)

data class TopicAccuracyRow(
    val topicId: String,
    val titleRu: String,
    val correct: Int,
    val total: Int,
)

data class RecentMistakeRow(
    val prompt: String?,
    val userAnswer: String,
    val correctAnswer: String,
    val explanationRu: String?,
    val topicTitle: String?,
    val createdAt: Long,
)

data class CountPair(
    val correct: Int,
    val total: Int,
)
