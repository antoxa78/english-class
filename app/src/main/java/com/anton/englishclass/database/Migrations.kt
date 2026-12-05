package com.anton.englishclass.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Version 2 adds AI-generated lessons to the same table as curated lessons.
 * Curated lesson estimates were increased by four minutes because the lesson
 * screen appends extra practice exercises from the grammar course.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE lessons ADD COLUMN source TEXT NOT NULL DEFAULT 'CURATED'",
        )
        db.execSQL(
            "ALTER TABLE lessons ADD COLUMN generatedAt INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "UPDATE lessons SET estimatedMinutes = estimatedMinutes + 4 WHERE source = 'CURATED'",
        )
    }
}

/**
 * Version 3 persists the learner's own “Think for yourself” sentences and
 * reflects the final, longer lesson estimates. Extension exercises themselves
 * are seeded separately each launch, so no exercise rows need migrating here.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE lesson_progress ADD COLUMN thinkingJson TEXT NOT NULL DEFAULT '[]'",
        )
        db.execSQL(
            "UPDATE lessons SET estimatedMinutes = estimatedMinutes + 4 WHERE source = 'CURATED'",
        )
    }
}

/** Version 4 introduces the standalone, performance-unlocked Tense Trainer. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tense_modules (
                id TEXT NOT NULL,
                orderIndex INTEGER NOT NULL,
                level TEXT NOT NULL,
                kind TEXT NOT NULL,
                titleEn TEXT NOT NULL,
                titleRu TEXT NOT NULL,
                summaryRu TEXT NOT NULL,
                explanationRu TEXT NOT NULL,
                formulaRu TEXT NOT NULL,
                usageJson TEXT NOT NULL,
                examplesJson TEXT NOT NULL,
                timelineJson TEXT NOT NULL,
                comparisonJson TEXT,
                estimatedMinutes INTEGER NOT NULL,
                isAvailable INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tense_exercises (
                id TEXT NOT NULL,
                moduleId TEXT NOT NULL,
                type TEXT NOT NULL,
                prompt TEXT NOT NULL,
                optionsJson TEXT NOT NULL,
                correctAnswer TEXT NOT NULL,
                acceptableJson TEXT NOT NULL,
                explanationRu TEXT NOT NULL,
                mistakeType TEXT NOT NULL,
                optionFeedbackJson TEXT NOT NULL,
                extraExampleEn TEXT,
                extraExampleRu TEXT,
                similarExerciseId TEXT,
                isOpenEnded INTEGER NOT NULL,
                orderIndex INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_tense_exercises_moduleId ON tense_exercises(moduleId)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tense_attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                exerciseId TEXT NOT NULL,
                moduleId TEXT NOT NULL,
                exerciseType TEXT NOT NULL,
                isCorrect INTEGER NOT NULL,
                isOpenEnded INTEGER NOT NULL,
                userAnswer TEXT NOT NULL,
                correctAnswer TEXT NOT NULL,
                mistakeType TEXT,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_tense_attempts_moduleId ON tense_attempts(moduleId)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_tense_attempts_exerciseId ON tense_attempts(exerciseId)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_tense_attempts_createdAt ON tense_attempts(createdAt)",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tense_review_state (
                moduleId TEXT NOT NULL,
                stage INTEGER NOT NULL,
                dueAt INTEGER NOT NULL,
                lastReviewedAt INTEGER,
                successes INTEGER NOT NULL,
                lapses INTEGER NOT NULL,
                PRIMARY KEY(moduleId)
            )
            """.trimIndent(),
        )
    }
}
