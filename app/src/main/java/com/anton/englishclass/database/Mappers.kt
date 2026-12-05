package com.anton.englishclass.database

import com.anton.englishclass.domain.CefrLevel
import com.anton.englishclass.domain.ChallengeType
import com.anton.englishclass.domain.CommonMistake
import com.anton.englishclass.domain.Example
import com.anton.englishclass.domain.Exercise
import com.anton.englishclass.domain.ExerciseType
import com.anton.englishclass.domain.Expression
import com.anton.englishclass.domain.GrammarCategory
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.Lesson
import com.anton.englishclass.domain.LessonProgress
import com.anton.englishclass.domain.LessonSource
import com.anton.englishclass.domain.PracticeSession
import com.anton.englishclass.domain.PracticeType
import com.anton.englishclass.domain.VocabularyCard
import com.anton.englishclass.domain.VocabularyProgress
import com.anton.englishclass.domain.VocabularyWord
import com.anton.englishclass.util.JsonCodec

fun GrammarTopicEntity.toDomain(): GrammarTopic = GrammarTopic(
    id = id,
    level = CefrLevel.fromKey(level),
    category = GrammarCategory.fromKey(category),
    titleEn = titleEn,
    titleRu = titleRu,
    summaryRu = summaryRu,
    explanationRu = explanationRu,
    structures = JsonCodec.decodeStructures(structuresJson),
    usage = JsonCodec.decodeStrings(usageJson),
    examples = JsonCodec.decodeExamples(examplesJson),
    commonMistakes = JsonCodec.decodeMistakes(mistakesJson),
    orderIndex = orderIndex,
)

fun LessonEntity.toDomain(): Lesson = Lesson(
    id = id,
    dayNumber = dayNumber,
    level = CefrLevel.fromKey(level),
    titleEn = titleEn,
    titleRu = titleRu,
    summaryRu = summaryRu,
    grammarTopicId = grammarTopicId,
    explanationRu = explanationRu,
    expressions = JsonCodec.decodeExpressionCards(expressionsJson),
    examples = JsonCodec.decodeExamples(examplesJson),
    challengeType = runCatching { ChallengeType.valueOf(challengeType) }.getOrDefault(ChallengeType.WRITING),
    challengePromptEn = challengePromptEn,
    challengePromptRu = challengePromptRu,
    challengeHintRu = challengeHintRu,
    estimatedMinutes = estimatedMinutes,
    orderIndex = orderIndex,
    source = runCatching { LessonSource.valueOf(source) }.getOrDefault(LessonSource.CURATED),
    generatedAt = generatedAt,
)

fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    lessonId = lessonId,
    grammarTopicId = grammarTopicId,
    type = runCatching { ExerciseType.valueOf(type) }.getOrDefault(ExerciseType.MULTIPLE_CHOICE),
    prompt = prompt,
    options = JsonCodec.decodeStrings(optionsJson),
    correctAnswer = correctAnswer,
    acceptableAnswers = JsonCodec.decodeStrings(acceptableJson),
    explanationRu = explanationRu,
    isReview = isReview,
    orderIndex = orderIndex,
)

fun VocabularyEntity.toDomain(): VocabularyWord = VocabularyWord(
    id = id,
    category = category,
    level = CefrLevel.fromKey(level),
    word = word,
    translationRu = translationRu,
    ipa = ipa,
    exampleEn = exampleEn,
    exampleRu = exampleRu,
    contextRu = contextRu,
    related = related,
)

fun VocabularyCardRow.toDomain(now: Long = System.currentTimeMillis()): VocabularyCard {
    val progress = savedAt?.let {
        VocabularyProgress(
            savedAt = it,
            dueAt = dueAt ?: it,
            intervalDays = intervalDays ?: 0,
            easeFactor = easeFactor ?: 2.5,
            repetitions = repetitions ?: 0,
            lapses = lapses ?: 0,
            lastReviewedAt = lastReviewedAt,
        )
    }
    return VocabularyCard(
        word = word.toDomain(),
        progress = progress,
        isDue = progress != null && progress.dueAt <= now,
    )
}

fun LessonProgressEntity.toDomain(): LessonProgress = LessonProgress(
    lessonId = lessonId,
    completedAt = completedAt,
    exercisesCorrect = exercisesCorrect,
    exercisesTotal = exercisesTotal,
    challengeText = challengeText,
    challengeDone = challengeDone,
    lastOpenedAt = lastOpenedAt,
    thinkingResponses = JsonCodec.decodeStringMap(thinkingJson),
)

fun PracticeSessionEntity.toDomain(): PracticeSession = PracticeSession(
    id = id,
    type = runCatching { PracticeType.valueOf(type) }.getOrDefault(PracticeType.WRITING),
    title = title,
    userText = userText,
    correctedText = correctedText,
    explanationRu = explanationRu,
    naturalVersion = naturalVersion,
    grammarTopic = grammarTopic,
    aiUsed = aiUsed,
    createdAt = createdAt,
)

fun ExpressionEntity.toDomain(): Expression = Expression(
    id = id,
    expression = expression,
    level = CefrLevel.fromKey(level),
    literalRu = literalRu,
    meaningRu = meaningRu,
    situationsRu = situationsRu,
    examples = JsonCodec.decodeExamples(examplesJson),
    differenceRu = differenceRu,
    orderIndex = orderIndex,
)

fun CommonMistake.identity(): String = wrong + right
