package com.anton.englishclass.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "grammar_topics")
data class GrammarTopicEntity(
    @PrimaryKey val id: String,
    val level: String,
    val category: String,
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val explanationRu: String,
    val structuresJson: String,
    val usageJson: String,
    val examplesJson: String,
    val mistakesJson: String,
    val orderIndex: Int,
)

@Entity(tableName = "lessons", indices = [Index("grammarTopicId")])
data class LessonEntity(
    @PrimaryKey val id: String,
    val dayNumber: Int,
    val level: String,
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val grammarTopicId: String,
    val explanationRu: String,
    val expressionsJson: String,
    val examplesJson: String,
    val challengeType: String,
    val challengePromptEn: String,
    val challengePromptRu: String,
    val challengeHintRu: String,
    val estimatedMinutes: Int,
    val orderIndex: Int,
    @ColumnInfo(defaultValue = "CURATED") val source: String = "CURATED",
    @ColumnInfo(defaultValue = "0") val generatedAt: Long = 0L,
)

@Entity(
    tableName = "exercises",
    indices = [Index("lessonId"), Index("grammarTopicId")],
)
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val lessonId: String?,
    val grammarTopicId: String?,
    val type: String,
    val prompt: String,
    val optionsJson: String,
    val correctAnswer: String,
    val acceptableJson: String,
    val explanationRu: String,
    val isReview: Boolean,
    val orderIndex: Int,
)

@Entity(tableName = "vocabulary", indices = [Index("category")])
data class VocabularyEntity(
    @PrimaryKey val id: String,
    val category: String,
    val level: String,
    val word: String,
    val translationRu: String,
    val ipa: String,
    val exampleEn: String,
    val exampleRu: String,
    val contextRu: String,
    val related: String,
)

@Entity(tableName = "expressions")
data class ExpressionEntity(
    @PrimaryKey val id: String,
    val expression: String,
    val level: String,
    val literalRu: String,
    val meaningRu: String,
    val situationsRu: String,
    val examplesJson: String,
    val differenceRu: String,
    val orderIndex: Int,
)

@Entity(tableName = "user_vocabulary")
data class UserVocabularyEntity(
    @PrimaryKey val vocabularyId: String,
    val savedAt: Long,
    val dueAt: Long,
    val intervalDays: Int,
    val easeFactor: Double,
    val repetitions: Int,
    val lapses: Int,
    val lastReviewedAt: Long?,
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completedAt: Long?,
    val exercisesCorrect: Int,
    val exercisesTotal: Int,
    val challengeText: String?,
    val challengeDone: Boolean,
    val lastOpenedAt: Long,
    @ColumnInfo(defaultValue = "'[]'") val thinkingJson: String = "[]",
)

@Entity(
    tableName = "exercise_attempts",
    indices = [Index("exerciseId"), Index("grammarTopicId"), Index("createdAt")],
)
data class ExerciseAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val lessonId: String?,
    val grammarTopicId: String?,
    val isCorrect: Boolean,
    val userAnswer: String,
    val correctAnswer: String,
    val createdAt: Long,
)

@Entity(tableName = "skill_stats")
data class SkillStatEntity(
    @PrimaryKey val skillKey: String,
    val correct: Int,
    val total: Int,
    val lastPracticedAt: Long,
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val date: String,
    val exercises: Int,
    val lessonsCompleted: Int,
    val wordsReviewed: Int,
    val practiceSessions: Int,
    val lastUpdatedAt: Long,
)

@Entity(
    tableName = "practice_sessions",
    indices = [Index("type"), Index("createdAt")],
)
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val title: String,
    val userText: String,
    val correctedText: String?,
    val explanationRu: String?,
    val naturalVersion: String?,
    val grammarTopic: String?,
    val aiUsed: Boolean,
    val createdAt: Long,
)
