package com.anton.englishclass.data

import androidx.room.withTransaction
import com.anton.englishclass.ai.GeneratedLesson
import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.ExerciseAttemptEntity
import com.anton.englishclass.database.ExerciseEntity
import com.anton.englishclass.database.LessonEntity
import com.anton.englishclass.database.LessonProgressEntity
import com.anton.englishclass.database.toDomain
import com.anton.englishclass.domain.Exercise
import com.anton.englishclass.domain.Expression
import com.anton.englishclass.domain.GrammarDetailData
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.Lesson
import com.anton.englishclass.domain.LessonDetailData
import com.anton.englishclass.domain.LessonSource
import com.anton.englishclass.domain.LessonWithProgress
import com.anton.englishclass.util.JsonCodec
import com.anton.englishclass.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningRepository @Inject constructor(
    private val database: AppDatabase,
) {
    private val lessonDao = database.lessonDao()
    private val grammarDao = database.grammarTopicDao()
    private val exerciseDao = database.exerciseDao()
    private val expressionDao = database.expressionDao()
    private val progressDao = database.progressDao()
    private val practiceDao = database.practiceDao()

    fun observeLessons(): Flow<List<LessonWithProgress>> = observeBySource(SOURCE_CURATED)

    fun observeAiLessons(): Flow<List<LessonWithProgress>> = observeBySource(SOURCE_AI)

    private fun observeBySource(source: String): Flow<List<LessonWithProgress>> =
        lessonDao.observeLessonsWithProgressBySource(source).map { rows ->
            rows.mapNotNull { row ->
                row.lesson.toDomain().let { LessonWithProgress(it, row.toProgress()) }
            }
        }

    fun observeGrammarTopics(): Flow<List<GrammarTopic>> =
        grammarDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    fun observeExpressions(): Flow<List<Expression>> =
        expressionDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun getLessonDetail(lessonId: String): LessonDetailData? {
        val lessonEntity = lessonDao.getById(lessonId) ?: return null
        val lesson = lessonEntity.toDomain()
        val topic = grammarDao.getById(lesson.grammarTopicId)?.toDomain()
        val exercises = exerciseDao.getForLesson(lessonId).map { it.toDomain() }
        val progress = progressDao.getLessonProgress(lessonId)?.toDomain()
        return LessonDetailData(lesson, topic, exercises, progress)
    }

    suspend fun getGrammarDetail(topicId: String): GrammarDetailData? {
        val topic = grammarDao.getById(topicId)?.toDomain() ?: return null
        val exercises = exerciseDao.getStandaloneForTopic(topicId).map { it.toDomain() }
        return GrammarDetailData(topic, exercises)
    }

    suspend fun getGrammarTopic(topicId: String): GrammarTopic? =
        grammarDao.getById(topicId)?.toDomain()

    suspend fun getExpression(expressionId: String): Expression? =
        expressionDao.getById(expressionId)?.toDomain()

    suspend fun getNextIncompleteLesson(): LessonWithProgress? {
        val lesson = lessonDao.getNextIncomplete(SOURCE_CURATED)?.toDomain() ?: return null
        val progress = progressDao.getLessonProgress(lesson.id)?.toDomain()
        return LessonWithProgress(lesson, progress)
    }

    /**
     * Adds two curated exercises from the same grammar topic to make a lesson
     * longer. They are stable for a given lesson because the selection is ordered.
     */
    suspend fun getExtraPracticeForLesson(
        lesson: Lesson,
        existingExerciseIds: Set<String>,
        limit: Int = 2,
    ): List<Exercise> {
        if (lesson.source != com.anton.englishclass.domain.LessonSource.CURATED) return emptyList()
        return exerciseDao.getStandaloneForTopic(lesson.grammarTopicId)
            .map { it.toDomain() }
            .filter { it.id !in existingExerciseIds }
            .sortedBy { it.orderIndex }
            .take(limit)
    }

    /**
     * Persists an AI-generated lesson as a first-class lesson so it can use the
     * normal exercise, challenge and progress machinery. Curated exercises are
     * cloned as extra practice when the model returns fewer than six tasks.
     */
    suspend fun saveAiLesson(topic: GrammarTopic, generated: GeneratedLesson): String {
        val now = System.currentTimeMillis()
        val lessonId = "ai_lesson_$now"
        val aiCount = lessonDao.countBySource(SOURCE_AI)
        val aiExerciseSeeds = generated.exercises.take(8)
        val curatedExtras = if (aiExerciseSeeds.size < 8) {
            exerciseDao.getStandaloneForTopic(topic.id)
                .take(8 - aiExerciseSeeds.size)
        } else {
            emptyList()
        }

        database.withTransaction {
            lessonDao.insertAll(
                listOf(
                    LessonEntity(
                        id = lessonId,
                        dayNumber = 100 + aiCount,
                        level = topic.level.name,
                        titleEn = generated.titleEn,
                        titleRu = generated.titleRu,
                        summaryRu = generated.summaryRu,
                        grammarTopicId = topic.id,
                        explanationRu = generated.explanationRu,
                        expressionsJson = JsonCodec.encodeExpressionCards(generated.expressions),
                        examplesJson = JsonCodec.encodeExamples(generated.examples),
                        challengeType = generated.challengeType.name,
                        challengePromptEn = generated.challengePromptEn,
                        challengePromptRu = generated.challengePromptRu,
                        challengeHintRu = generated.challengeHintRu,
                        estimatedMinutes = 20,
                        orderIndex = 1000 + aiCount,
                        source = SOURCE_AI,
                        generatedAt = now,
                    ),
                ),
            )

            val generatedExercises = aiExerciseSeeds.mapIndexed { index, exercise ->
                ExerciseEntity(
                    id = "${lessonId}_g$index",
                    lessonId = lessonId,
                    grammarTopicId = topic.id,
                    type = exercise.type.name,
                    prompt = exercise.prompt,
                    optionsJson = JsonCodec.encodeStrings(exercise.options),
                    correctAnswer = exercise.correctAnswer,
                    acceptableJson = JsonCodec.encodeStrings(exercise.acceptableAnswers),
                    explanationRu = exercise.explanationRu,
                    isReview = false,
                    orderIndex = index,
                )
            }
            val extraExercises = curatedExtras.mapIndexed { index, exercise ->
                ExerciseEntity(
                    id = "${lessonId}_x$index",
                    lessonId = lessonId,
                    grammarTopicId = topic.id,
                    type = exercise.type,
                    prompt = exercise.prompt,
                    optionsJson = exercise.optionsJson,
                    correctAnswer = exercise.correctAnswer,
                    acceptableJson = exercise.acceptableJson,
                    explanationRu = exercise.explanationRu,
                    isReview = true,
                    orderIndex = aiExerciseSeeds.size + index,
                )
            }
            exerciseDao.insertAll(generatedExercises + extraExercises)
        }
        return lessonId
    }

    suspend fun recordAttempt(
        exercise: Exercise,
        userAnswer: String,
        isCorrect: Boolean,
    ) {
        val now = System.currentTimeMillis()
        progressDao.insertAttempt(
            ExerciseAttemptEntity(
                exerciseId = exercise.id,
                lessonId = exercise.lessonId,
                grammarTopicId = exercise.grammarTopicId,
                isCorrect = isCorrect,
                userAnswer = userAnswer.take(500),
                correctAnswer = exercise.correctAnswer,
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
    }

    suspend fun recordListeningResult(isCorrect: Boolean) {
        val now = System.currentTimeMillis()
        progressDao.incrementSkill(
            key = SKILL_LISTENING,
            correctIncrement = if (isCorrect) 1 else 0,
            totalIncrement = 1,
            now = now,
        )
        progressDao.incrementDailyActivity(
            date = TimeUtils.todayKey(),
            exercises = 1,
            lessons = 0,
            words = 0,
            sessions = 0,
            now = now,
        )
    }

    suspend fun completeLesson(
        lessonId: String,
        correctAnswers: Int,
        totalExercises: Int,
        challengeText: String,
        challengeDone: Boolean,
        thinkingResponses: Map<String, String> = emptyMap(),
    ) {
        val now = System.currentTimeMillis()
        val existing = progressDao.getLessonProgress(lessonId)
        val wasCompleted = existing?.completedAt != null
        progressDao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completedAt = existing?.completedAt ?: now,
                exercisesCorrect = correctAnswers,
                exercisesTotal = totalExercises,
                challengeText = challengeText,
                challengeDone = challengeDone,
                lastOpenedAt = now,
                thinkingJson = JsonCodec.encodeStringMap(thinkingResponses),
            ),
        )
        if (!wasCompleted) {
            progressDao.incrementDailyActivity(
                date = TimeUtils.todayKey(),
                exercises = 0,
                lessons = 1,
                words = 0,
                sessions = 0,
                now = now,
            )
        }
    }

    suspend fun saveChallenge(lessonId: String, text: String, done: Boolean) {
        val now = System.currentTimeMillis()
        val existing = progressDao.getLessonProgress(lessonId)
        val progress = existing ?: LessonProgressEntity(
            lessonId = lessonId,
            completedAt = null,
            exercisesCorrect = 0,
            exercisesTotal = 0,
            challengeText = null,
            challengeDone = false,
            lastOpenedAt = now,
        )
        progressDao.upsertLessonProgress(
            progress.copy(
                challengeText = text,
                challengeDone = done,
                lastOpenedAt = now,
            ),
        )
    }

    companion object {
        const val SKILL_LISTENING = "listening"
        const val SOURCE_CURATED = "CURATED"
        const val SOURCE_AI = "AI"
    }
}

private fun com.anton.englishclass.database.LessonWithProgressRow.toProgress(): com.anton.englishclass.domain.LessonProgress? {
    val completed = completedAt ?: return null
    return com.anton.englishclass.domain.LessonProgress(
        lessonId = lesson.id,
        completedAt = completed,
        exercisesCorrect = exercisesCorrect ?: 0,
        exercisesTotal = exercisesTotal ?: 0,
        challengeText = null,
        challengeDone = challengeDone ?: false,
        lastOpenedAt = completed,
    )
}
