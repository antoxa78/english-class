package com.anton.englishclass.learning

import com.anton.englishclass.domain.CefrLevel
import com.anton.englishclass.domain.ChallengeType
import com.anton.englishclass.domain.CommonMistake
import com.anton.englishclass.domain.Example
import com.anton.englishclass.domain.ExerciseType
import com.anton.englishclass.domain.ExpressionCard
import com.anton.englishclass.domain.GrammarCategory
import com.anton.englishclass.domain.StructurePoint

data class ExerciseSeed(
    val id: String,
    val type: ExerciseType,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val acceptableAnswers: List<String> = emptyList(),
    val explanationRu: String,
    val isReview: Boolean = false,
)

data class GrammarTopicSeed(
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
    val exercises: List<ExerciseSeed>,
)

data class LessonSeed(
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
    val exercises: List<ExerciseSeed>,
)

data class VocabularySeed(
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

data class ExpressionSeed(
    val id: String,
    val expression: String,
    val level: CefrLevel,
    val literalRu: String,
    val meaningRu: String,
    val situationsRu: String,
    val examples: List<Example>,
    val differenceRu: String,
)

internal fun mc(
    id: String,
    prompt: String,
    options: List<String>,
    correct: String,
    explanationRu: String,
    isReview: Boolean = false,
): ExerciseSeed = ExerciseSeed(
    id = id,
    type = ExerciseType.MULTIPLE_CHOICE,
    prompt = prompt,
    options = options,
    correctAnswer = correct,
    explanationRu = explanationRu,
    isReview = isReview,
)

internal fun fill(
    id: String,
    prompt: String,
    correct: String,
    explanationRu: String,
    acceptable: List<String> = emptyList(),
    isReview: Boolean = false,
): ExerciseSeed = ExerciseSeed(
    id = id,
    type = ExerciseType.FILL_BLANK,
    prompt = prompt,
    correctAnswer = correct,
    acceptableAnswers = acceptable,
    explanationRu = explanationRu,
    isReview = isReview,
)

internal fun translate(
    id: String,
    prompt: String,
    correct: String,
    explanationRu: String,
    acceptable: List<String> = emptyList(),
    isReview: Boolean = false,
): ExerciseSeed = ExerciseSeed(
    id = id,
    type = ExerciseType.TRANSLATE,
    prompt = prompt,
    correctAnswer = correct,
    acceptableAnswers = acceptable,
    explanationRu = explanationRu,
    isReview = isReview,
)

internal fun completeWord(
    id: String,
    prompt: String,
    correct: String,
    explanationRu: String,
    acceptable: List<String> = emptyList(),
): ExerciseSeed = ExerciseSeed(
    id = id,
    type = ExerciseType.COMPLETE_WORD,
    prompt = prompt,
    correctAnswer = correct,
    acceptableAnswers = acceptable,
    explanationRu = explanationRu,
)

internal fun translateToRussian(
    id: String,
    prompt: String,
    correct: String,
    explanationRu: String,
    acceptable: List<String> = emptyList(),
): ExerciseSeed = ExerciseSeed(
    id = id,
    type = ExerciseType.TRANSLATE_TO_RU,
    prompt = prompt,
    correctAnswer = correct,
    acceptableAnswers = acceptable,
    explanationRu = explanationRu,
)
