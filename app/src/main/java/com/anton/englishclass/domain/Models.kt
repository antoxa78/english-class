package com.anton.englishclass.domain

/** CEFR levels used by the course. A2+ is the starting point of this app. */
enum class CefrLevel(val label: String) {
    A2("A2"),
    A2_PLUS("A2+"),
    B1("B1"),
    B1_PLUS("B1+");

    companion object {
        fun fromKey(key: String?): CefrLevel = entries.firstOrNull { it.name == key } ?: A2_PLUS
    }
}

enum class ExerciseType {
    MULTIPLE_CHOICE,
    FILL_BLANK,
    TRANSLATE,
    COMPLETE_WORD,
    TRANSLATE_TO_RU,
}

enum class ChallengeType { SPEAKING, WRITING }

enum class LessonSource { CURATED, AI }

enum class PracticeType { WRITING, CONVERSATION, SPEAKING }

enum class GrammarCategory(val key: String) {
    TENSES("tenses"),
    FOUNDATIONS("foundations"),
    MODALS_CONDITIONALS("modals_conditionals"),
    SENTENCE_SKILLS("sentence_skills");

    companion object {
        fun fromKey(key: String): GrammarCategory = entries.firstOrNull { it.key == key } ?: FOUNDATIONS
    }
}

data class Example(
    val en: String,
    val ru: String,
    /** Optional Russian label such as «Утверждение», «Отрицание», «Вопрос». */
    val labelRu: String? = null,
)

data class StructurePoint(val form: String, val example: String)

data class CommonMistake(val wrong: String, val right: String, val whyRu: String)

data class GrammarTopic(
    val id: String,
    val level: CefrLevel,
    val category: GrammarCategory,
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val explanationRu: String,
    val structures: List<StructurePoint>,
    val usage: List<String>,
    val examples: List<Example>,
    val commonMistakes: List<CommonMistake>,
    val orderIndex: Int,
)

data class ExpressionCard(val en: String, val ru: String)

data class Lesson(
    val id: String,
    val dayNumber: Int,
    val level: CefrLevel,
    val titleEn: String,
    val titleRu: String,
    val summaryRu: String,
    val grammarTopicId: String,
    val explanationRu: String,
    val expressions: List<ExpressionCard>,
    val examples: List<Example>,
    val challengeType: ChallengeType,
    val challengePromptEn: String,
    val challengePromptRu: String,
    val challengeHintRu: String,
    val estimatedMinutes: Int,
    val orderIndex: Int,
    val source: LessonSource = LessonSource.CURATED,
    val generatedAt: Long = 0L,
)

data class Exercise(
    val id: String,
    val lessonId: String?,
    val grammarTopicId: String?,
    val type: ExerciseType,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val acceptableAnswers: List<String>,
    val explanationRu: String,
    val isReview: Boolean,
    val orderIndex: Int,
) {
    val allAcceptedAnswers: List<String>
        get() = (listOf(correctAnswer) + acceptableAnswers).distinct()
}

data class LessonProgress(
    val lessonId: String,
    val completedAt: Long?,
    val exercisesCorrect: Int,
    val exercisesTotal: Int,
    val challengeText: String?,
    val challengeDone: Boolean,
    val lastOpenedAt: Long,
    val thinkingResponses: Map<String, String> = emptyMap(),
) {
    val isCompleted: Boolean get() = completedAt != null
}

data class LessonWithProgress(
    val lesson: Lesson,
    val progress: LessonProgress?,
) {
    val isCompleted: Boolean get() = progress?.isCompleted == true
}

data class VocabularyWord(
    val id: String,
    val category: String,
    val level: CefrLevel,
    val word: String,
    val translationRu: String,
    val ipa: String,
    val exampleEn: String,
    val exampleRu: String,
    val contextRu: String,
    val related: String,
)

data class VocabularyProgress(
    val savedAt: Long,
    val dueAt: Long,
    val intervalDays: Int,
    val easeFactor: Double,
    val repetitions: Int,
    val lapses: Int,
    val lastReviewedAt: Long?,
) {
    val isStrong: Boolean get() = repetitions >= 2
}

data class VocabularyCard(
    val word: VocabularyWord,
    val progress: VocabularyProgress?,
    val isDue: Boolean = false,
) {
    val isSaved: Boolean get() = progress != null
}

data class Expression(
    val id: String,
    val expression: String,
    val level: CefrLevel,
    val literalRu: String,
    val meaningRu: String,
    val situationsRu: String,
    val examples: List<Example>,
    val differenceRu: String,
    val orderIndex: Int,
)

data class GrammarExerciseSet(
    val topic: GrammarTopic,
    val exercises: List<Exercise>,
)

data class LessonDetailData(
    val lesson: Lesson,
    val grammarTopic: GrammarTopic?,
    val exercises: List<Exercise>,
    val progress: LessonProgress?,
)

data class GrammarDetailData(
    val topic: GrammarTopic,
    val exercises: List<Exercise>,
)

data class TopicAccuracy(
    val topicId: String,
    val titleRu: String,
    val correct: Int,
    val total: Int,
) {
    val accuracy: Double get() = if (total == 0) 0.0 else correct.toDouble() / total
}

data class DayActivity(
    val isoDate: String,
    /** ISO day of week, 1 = Monday … 7 = Sunday. */
    val dayOfWeek: Int,
    val count: Int,
)

data class RecentMistake(
    val prompt: String,
    val userAnswer: String,
    val correctAnswer: String,
    val explanationRu: String,
    val topicTitle: String?,
    val createdAt: Long,
)

data class WeeklySummary(
    val days: List<DayActivity>,
    val activeDays: Int,
    val totalActivities: Int,
)

data class SkillAccuracy(
    val correct: Int,
    val total: Int,
) {
    val accuracy: Double get() = if (total == 0) 0.0 else correct.toDouble() / total
}

data class LevelReadiness(
    val percent: Int,
    val grammarScore: Int,
    val vocabularyScore: Int,
    val listeningScore: Int,
    val writingScore: Int,
    val canAdvance: Boolean,
) {
    companion object {
        val EMPTY = LevelReadiness(0, 0, 0, 0, 0, false)
    }
}

data class DashboardStats(
    val currentLevel: CefrLevel,
    val lessonsCompleted: Int,
    val totalLessons: Int,
    val wordsLearned: Int,
    val savedWords: Int,
    val dueWords: Int,
    val grammarTopicsMastered: Int,
    val totalGrammarTopics: Int,
    val totalExercises: Int,
    val correctExercises: Int,
    val streak: Int,
    val weekly: WeeklySummary,
    val weakAreas: List<TopicAccuracy>,
    val recentMistakes: List<RecentMistake>,
    val readiness: LevelReadiness,
    val listening: SkillAccuracy,
    val writingSessions: Int,
    val speakingSessions: Int,
    val dailyGoalMinutes: Int = 15,
    val recommendedLessonId: String? = null,
    val recommendedLessonTitleRu: String? = null,
) {
    val accuracyPercent: Int
        get() = if (totalExercises == 0) 0 else (correctExercises * 100) / totalExercises
}

data class PracticeSession(
    val id: Long,
    val type: PracticeType,
    val title: String,
    val userText: String,
    val correctedText: String?,
    val explanationRu: String?,
    val naturalVersion: String?,
    val grammarTopic: String?,
    val aiUsed: Boolean,
    val createdAt: Long,
)

data class WritingFeedback(
    val original: String,
    val corrected: String,
    val explanationRu: String,
    val naturalVersion: String,
    val grammarTopic: String,
    val aiUsed: Boolean,
) {
    val hasChanges: Boolean get() = corrected.trim() != original.trim()
}
