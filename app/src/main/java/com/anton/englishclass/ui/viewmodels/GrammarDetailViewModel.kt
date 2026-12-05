package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.domain.GrammarTopic
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GrammarDetailUiState(
    val isLoading: Boolean = true,
    val topic: GrammarTopic? = null,
    val exercises: List<ExerciseUiState> = emptyList(),
    val showAnswerKey: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class GrammarDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learningRepository: LearningRepository,
) : ViewModel() {
    private val topicId: String = checkNotNull(savedStateHandle["topicId"])
    private val _uiState = MutableStateFlow(GrammarDetailUiState())
    val uiState: StateFlow<GrammarDetailUiState> = _uiState

    init {
        viewModelScope.launch {
            runCatching { learningRepository.getGrammarDetail(topicId) }
                .onSuccess { detail ->
                    if (detail == null) {
                        _uiState.update { it.copy(isLoading = false, error = "Topic not found") }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                topic = detail.topic,
                                exercises = detail.exercises.map(::exerciseUiState),
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Load error")
                    }
                }
        }
    }

    fun selectOption(exerciseId: String, optionIndex: Int) {
        updateExercise(exerciseId) { state ->
            if (state.isCorrect) state else state.copy(selectedOption = optionIndex, result = null)
        }
    }

    fun updateTextAnswer(exerciseId: String, value: String) {
        updateExercise(exerciseId) { state ->
            if (state.isCorrect) state else state.copy(textAnswer = value, result = null)
        }
    }

    fun checkExercise(exerciseId: String) {
        val state = _uiState.value.exercises.firstOrNull { it.exercise.id == exerciseId } ?: return
        if (state.answer.isBlank()) return
        val result = evaluateExercise(state)
        updateExercise(exerciseId) { it.copy(result = result) }
        viewModelScope.launch {
            learningRepository.recordAttempt(state.exercise, result.userAnswer, result.isCorrect)
        }
    }

    fun toggleAnswerKey() {
        _uiState.update { it.copy(showAnswerKey = !it.showAnswerKey) }
    }

    private fun updateExercise(exerciseId: String, transform: (ExerciseUiState) -> ExerciseUiState) {
        _uiState.update { state ->
            state.copy(
                exercises = state.exercises.map { exerciseState ->
                    if (exerciseState.exercise.id == exerciseId) transform(exerciseState)
                    else exerciseState
                },
            )
        }
    }
}
