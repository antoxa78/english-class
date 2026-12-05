package com.anton.englishclass.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        GrammarTopicEntity::class,
        LessonEntity::class,
        ExerciseEntity::class,
        VocabularyEntity::class,
        ExpressionEntity::class,
        UserVocabularyEntity::class,
        LessonProgressEntity::class,
        ExerciseAttemptEntity::class,
        SkillStatEntity::class,
        DailyActivityEntity::class,
        PracticeSessionEntity::class,
        TenseModuleEntity::class,
        TenseExerciseEntity::class,
        TenseAttemptEntity::class,
        TenseReviewStateEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun grammarTopicDao(): GrammarTopicDao
    abstract fun lessonDao(): LessonDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun expressionDao(): ExpressionDao
    abstract fun userVocabularyDao(): UserVocabularyDao
    abstract fun progressDao(): ProgressDao
    abstract fun practiceDao(): PracticeDao
    abstract fun tenseDao(): TenseDao
}
