package com.anton.englishclass.data

import androidx.room.withTransaction
import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.TenseExerciseEntity
import com.anton.englishclass.database.TenseModuleEntity
import com.anton.englishclass.learning.tense.TenseContent
import com.anton.englishclass.util.JsonCodec
import com.anton.englishclass.util.TenseJsonCodec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TenseSeeder @Inject constructor(
    private val database: AppDatabase,
) {
    suspend fun ensureSeeded() {
        val dao = database.tenseDao()
        database.withTransaction {
            dao.insertModules(
                TenseContent.modules.map { module ->
                    TenseModuleEntity(
                        id = module.id,
                        orderIndex = module.orderIndex,
                        level = module.level.name,
                        kind = module.kind.name,
                        titleEn = module.titleEn,
                        titleRu = module.titleRu,
                        summaryRu = module.summaryRu,
                        explanationRu = module.explanationRu,
                        formulaRu = module.formulaRu,
                        usageJson = JsonCodec.encodeStrings(module.usage),
                        examplesJson = JsonCodec.encodeExamples(module.examples),
                        timelineJson = TenseJsonCodec.encodeTimeline(module.timeline),
                        comparisonJson = TenseJsonCodec.encodeComparison(module.comparison),
                        estimatedMinutes = module.estimatedMinutes,
                        isAvailable = true,
                    )
                },
            )
            dao.insertExercises(
                TenseContent.exercises.mapIndexed { index, exercise ->
                    TenseExerciseEntity(
                        id = exercise.id,
                        moduleId = exercise.moduleId,
                        type = exercise.type.name,
                        prompt = exercise.prompt,
                        optionsJson = JsonCodec.encodeStrings(exercise.options),
                        correctAnswer = exercise.correctAnswer,
                        acceptableJson = JsonCodec.encodeStrings(exercise.acceptableAnswers),
                        explanationRu = exercise.explanationRu,
                        mistakeType = exercise.mistakeType.name,
                        optionFeedbackJson = JsonCodec.encodeStringMap(exercise.optionFeedback),
                        extraExampleEn = exercise.extraExampleEn,
                        extraExampleRu = exercise.extraExampleRu,
                        similarExerciseId = exercise.similarExerciseId,
                        isOpenEnded = exercise.isOpenEnded,
                        orderIndex = index,
                    )
                },
            )
        }
    }
}
