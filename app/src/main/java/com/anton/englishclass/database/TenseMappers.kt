package com.anton.englishclass.database

import com.anton.englishclass.domain.tense.TenseExercise
import com.anton.englishclass.domain.tense.TenseExerciseType
import com.anton.englishclass.domain.tense.TenseKind
import com.anton.englishclass.domain.tense.TenseLevel
import com.anton.englishclass.domain.tense.TenseMistakeType
import com.anton.englishclass.domain.tense.TenseModule
import com.anton.englishclass.domain.tense.TenseReviewState
import com.anton.englishclass.domain.tense.TenseTimeline
import com.anton.englishclass.domain.tense.TimelineStyle
import com.anton.englishclass.util.JsonCodec
import com.anton.englishclass.util.TenseJsonCodec

fun TenseModuleEntity.toDomain(): TenseModule = TenseModule(
    id = id,
    orderIndex = orderIndex,
    level = runCatching { TenseLevel.valueOf(level) }.getOrDefault(TenseLevel.BEGINNER),
    kind = runCatching { TenseKind.valueOf(kind) }.getOrDefault(TenseKind.TENSE),
    titleEn = titleEn,
    titleRu = titleRu,
    summaryRu = summaryRu,
    explanationRu = explanationRu,
    formulaRu = formulaRu,
    usage = JsonCodec.decodeStrings(usageJson),
    examples = JsonCodec.decodeExamples(examplesJson),
    timeline = TenseJsonCodec.decodeTimeline(timelineJson) ?: TenseTimeline(
        style = TimelineStyle.POINT,
        startFraction = 0.5f,
        endFraction = 0.5f,
        labelEn = "",
        labelRu = "",
    ),
    comparison = TenseJsonCodec.decodeComparison(comparisonJson),
    estimatedMinutes = estimatedMinutes,
)

fun TenseExerciseEntity.toDomain(): TenseExercise = TenseExercise(
    id = id,
    moduleId = moduleId,
    type = runCatching { TenseExerciseType.valueOf(type) }
        .getOrDefault(TenseExerciseType.MULTIPLE_CHOICE),
    prompt = prompt,
    options = JsonCodec.decodeStrings(optionsJson),
    correctAnswer = correctAnswer,
    acceptableAnswers = JsonCodec.decodeStrings(acceptableJson),
    explanationRu = explanationRu,
    mistakeType = runCatching { TenseMistakeType.valueOf(mistakeType) }
        .getOrDefault(TenseMistakeType.OTHER),
    optionFeedback = JsonCodec.decodeStringMap(optionFeedbackJson),
    extraExampleEn = extraExampleEn,
    extraExampleRu = extraExampleRu,
    similarExerciseId = similarExerciseId,
    isOpenEnded = isOpenEnded,
    orderIndex = orderIndex,
)

fun TenseReviewStateEntity.toDomain(): TenseReviewState = TenseReviewState(
    moduleId = moduleId,
    stage = stage,
    dueAt = dueAt,
    lastReviewedAt = lastReviewedAt,
    successes = successes,
    lapses = lapses,
)
