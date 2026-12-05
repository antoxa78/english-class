package com.anton.englishclass.data

import androidx.room.withTransaction
import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.ExerciseEntity
import com.anton.englishclass.database.ExpressionEntity
import com.anton.englishclass.database.GrammarTopicEntity
import com.anton.englishclass.database.LessonEntity
import com.anton.englishclass.database.VocabularyEntity
import com.anton.englishclass.learning.ExpressionContent
import com.anton.englishclass.learning.GrammarContent
import com.anton.englishclass.learning.LessonContent
import com.anton.englishclass.learning.LessonExtensionContent
import com.anton.englishclass.learning.VocabularyContent
import com.anton.englishclass.util.JsonCodec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentSeeder @Inject constructor(
    private val database: AppDatabase,
) {
    suspend fun ensureSeeded() {
        val grammarDao = database.grammarTopicDao()
        val lessonDao = database.lessonDao()
        val vocabularyDao = database.vocabularyDao()
        val expressionDao = database.expressionDao()
        val exerciseDao = database.exerciseDao()

        val alreadySeeded = grammarDao.count() > 0 &&
            lessonDao.count() > 0 &&
            vocabularyDao.count() > 0 &&
            expressionDao.count() > 0 &&
            exerciseDao.count() > 0

        if (!alreadySeeded) {
            database.withTransaction {
            grammarDao.insertAll(
                GrammarContent.topics.mapIndexed { index, topic ->
                    GrammarTopicEntity(
                        id = topic.id,
                        level = topic.level.name,
                        category = topic.category.key,
                        titleEn = topic.titleEn,
                        titleRu = topic.titleRu,
                        summaryRu = topic.summaryRu,
                        explanationRu = topic.explanationRu,
                        structuresJson = JsonCodec.encodeStructures(topic.structures),
                        usageJson = JsonCodec.encodeStrings(topic.usage),
                        examplesJson = JsonCodec.encodeExamples(topic.examples),
                        mistakesJson = JsonCodec.encodeMistakes(topic.commonMistakes),
                        orderIndex = index,
                    )
                },
            )

            val grammarExercises = GrammarContent.topics.flatMap { topic ->
                topic.exercises.mapIndexed { index, exercise ->
                    ExerciseEntity(
                        id = exercise.id,
                        lessonId = null,
                        grammarTopicId = topic.id,
                        type = exercise.type.name,
                        prompt = exercise.prompt,
                        optionsJson = JsonCodec.encodeStrings(exercise.options),
                        correctAnswer = exercise.correctAnswer,
                        acceptableJson = JsonCodec.encodeStrings(exercise.acceptableAnswers),
                        explanationRu = exercise.explanationRu,
                        isReview = exercise.isReview,
                        orderIndex = index,
                    )
                }
            }

            val lessonExercises = LessonContent.lessons.flatMap { lesson ->
                lesson.exercises.mapIndexed { index, exercise ->
                    ExerciseEntity(
                        id = exercise.id,
                        lessonId = lesson.id,
                        grammarTopicId = lesson.grammarTopicId,
                        type = exercise.type.name,
                        prompt = exercise.prompt,
                        optionsJson = JsonCodec.encodeStrings(exercise.options),
                        correctAnswer = exercise.correctAnswer,
                        acceptableJson = JsonCodec.encodeStrings(exercise.acceptableAnswers),
                        explanationRu = exercise.explanationRu,
                        isReview = exercise.isReview,
                        orderIndex = index,
                    )
                }
            }

            exerciseDao.insertAll(grammarExercises + lessonExercises)

            lessonDao.insertAll(
                LessonContent.lessons.map { lesson ->
                    LessonEntity(
                        id = lesson.id,
                        dayNumber = lesson.dayNumber,
                        level = lesson.level.name,
                        titleEn = lesson.titleEn,
                        titleRu = lesson.titleRu,
                        summaryRu = lesson.summaryRu,
                        grammarTopicId = lesson.grammarTopicId,
                        explanationRu = lesson.explanationRu,
                        expressionsJson = JsonCodec.encodeExpressionCards(lesson.expressions),
                        examplesJson = JsonCodec.encodeExamples(lesson.examples),
                        challengeType = lesson.challengeType.name,
                        challengePromptEn = lesson.challengePromptEn,
                        challengePromptRu = lesson.challengePromptRu,
                        challengeHintRu = lesson.challengeHintRu,
                        estimatedMinutes = lesson.estimatedMinutes + 8,
                        orderIndex = lesson.dayNumber - 1,
                        source = "CURATED",
                        generatedAt = 0L,
                    )
                },
            )

            vocabularyDao.insertAll(
                VocabularyContent.words.map { word ->
                    VocabularyEntity(
                        id = word.id,
                        category = word.category,
                        level = word.level.name,
                        word = word.word,
                        translationRu = word.translationRu,
                        ipa = word.ipa,
                        exampleEn = word.exampleEn,
                        exampleRu = word.exampleRu,
                        contextRu = word.contextRu,
                        related = word.related,
                    )
                },
            )

            expressionDao.insertAll(
                ExpressionContent.expressions.mapIndexed { index, expression ->
                    ExpressionEntity(
                        id = expression.id,
                        expression = expression.expression,
                        level = expression.level.name,
                        literalRu = expression.literalRu,
                        meaningRu = expression.meaningRu,
                        situationsRu = expression.situationsRu,
                        examplesJson = JsonCodec.encodeExamples(expression.examples),
                        differenceRu = expression.differenceRu,
                        orderIndex = index,
                    )
                },
            )
        }
        }

        seedLessonExtensions()
    }

    /**
     * Extension exercises are seeded on every launch with stable IDs. This gives
     * existing installs the new word-completion and two-way translation tasks
     * without touching user progress.
     */
    private suspend fun seedLessonExtensions() {
        val lessonsById = LessonContent.lessons.associateBy { it.id }
        val extensionEntities = LessonExtensionContent.exercisesByLesson.flatMap { (lessonId, exercises) ->
            val lesson = lessonsById[lessonId] ?: return@flatMap emptyList()
            exercises.mapIndexed { index, exercise ->
                ExerciseEntity(
                    id = exercise.id,
                    lessonId = lessonId,
                    grammarTopicId = lesson.grammarTopicId,
                    type = exercise.type.name,
                    prompt = exercise.prompt,
                    optionsJson = JsonCodec.encodeStrings(exercise.options),
                    correctAnswer = exercise.correctAnswer,
                    acceptableJson = JsonCodec.encodeStrings(exercise.acceptableAnswers),
                    explanationRu = exercise.explanationRu,
                    isReview = exercise.isReview,
                    orderIndex = 100 + index,
                )
            }
        }
        if (extensionEntities.isNotEmpty()) {
            database.withTransaction {
                database.exerciseDao().insertAll(extensionEntities)
            }
        }
    }
}
