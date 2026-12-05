package com.anton.englishclass.ui.viewmodels

import com.anton.englishclass.domain.AnswerMatcher
import com.anton.englishclass.domain.Exercise
import com.anton.englishclass.domain.ExerciseType

data class AnswerResultUi(
    val isCorrect: Boolean,
    val userAnswer: String,
    val correctAnswer: String,
    val explanationRu: String,
)

data class ExerciseUiState(
    val exercise: Exercise,
    val selectedOption: Int? = null,
    val textAnswer: String = "",
    val result: AnswerResultUi? = null,
) {
    val answer: String
        get() = when (exercise.type) {
            ExerciseType.MULTIPLE_CHOICE -> selectedOption?.let { exercise.options.getOrNull(it) }.orEmpty()
            else -> textAnswer.trim()
        }

    val isChecked: Boolean get() = result != null
    val isCorrect: Boolean get() = result?.isCorrect == true
}

fun exerciseUiState(exercise: Exercise): ExerciseUiState = ExerciseUiState(exercise = exercise)

fun evaluateExercise(state: ExerciseUiState): AnswerResultUi {
    val answer = state.answer
    val isCorrect = when (state.exercise.type) {
        ExerciseType.MULTIPLE_CHOICE -> AnswerMatcher.normalize(answer) ==
            AnswerMatcher.normalize(state.exercise.correctAnswer)
        ExerciseType.TRANSLATE_TO_RU -> AnswerMatcher.isCorrect(answer, state.exercise)
        else -> AnswerMatcher.isCorrect(answer, state.exercise)
    }
    return AnswerResultUi(
        isCorrect = isCorrect,
        userAnswer = answer,
        correctAnswer = state.exercise.correctAnswer,
        explanationRu = state.exercise.explanationRu,
    )
}
