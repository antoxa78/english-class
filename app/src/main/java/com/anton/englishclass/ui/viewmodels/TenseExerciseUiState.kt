package com.anton.englishclass.ui.viewmodels

import com.anton.englishclass.domain.tense.TenseAnswerChecker
import com.anton.englishclass.domain.tense.TenseEvaluation
import com.anton.englishclass.domain.tense.TenseExercise
import com.anton.englishclass.domain.tense.TenseExerciseType

data class TenseExerciseUiState(
    val exercise: TenseExercise,
    val selectedOptionIndex: Int? = null,
    val textAnswer: String = "",
    val selectedWordIndices: List<Int> = emptyList(),
    val result: TenseEvaluation? = null,
    val isSimilar: Boolean = false,
) {
    val selectedOption: String?
        get() = selectedOptionIndex?.let { exercise.options.getOrNull(it) }

    val answer: String
        get() = when (exercise.type) {
            TenseExerciseType.MULTIPLE_CHOICE, TenseExerciseType.CHOOSE_TENSE ->
                selectedOption.orEmpty()
            TenseExerciseType.WORD_ORDER ->
                selectedWordIndices.mapNotNull { exercise.options.getOrNull(it) }.joinToString(" ")
            else -> textAnswer.trim()
        }

    val isChecked: Boolean get() = result != null
    val isCorrect: Boolean get() = result?.isCorrect == true
}

fun tenseExerciseUiState(exercise: TenseExercise, isSimilar: Boolean = false) =
    TenseExerciseUiState(exercise = exercise, isSimilar = isSimilar)

fun TenseExerciseUiState.evaluate(): TenseEvaluation =
    TenseAnswerChecker.evaluate(
        exercise = exercise,
        userAnswer = textAnswer,
        selectedOption = when (exercise.type) {
            TenseExerciseType.MULTIPLE_CHOICE, TenseExerciseType.CHOOSE_TENSE -> selectedOption
            else -> if (exercise.type == TenseExerciseType.WORD_ORDER) answer else null
        },
    )
