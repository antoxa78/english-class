package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.TenseRepository
import com.anton.englishclass.domain.tense.TenseExerciseType
import com.anton.englishclass.domain.tense.TenseModuleDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TenseLessonUiState(
    val isLoading: Boolean = true,
    val detail: TenseModuleDetail? = null,
    val exercises: List<TenseExerciseUiState> = emptyList(),
    val similarExercise: TenseExerciseUiState? = null,
    val finished: Boolean = false,
    val accuracy: Double = 0.0,
    val error: String? = null,
) {
    val assessedCount: Int get() = exercises.count { !it.exercise.isOpenEnded }
    val correctCount: Int get() = exercises.count {
        !it.exercise.isOpenEnded && it.isCorrect
    }

    val allChecked: Boolean
        get() = exercises.isNotEmpty() && exercises.all { it.isChecked }

    val canFinish: Boolean get() = allChecked && !finished && assessedCount > 0
}

@HiltViewModel
class TenseLessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TenseRepository,
) : ViewModel() {
    private val moduleId: String = checkNotNull(savedStateHandle["moduleId"])
    private val _uiState = MutableStateFlow(TenseLessonUiState())
    val uiState: StateFlow<TenseLessonUiState> = _uiState

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, finished = false, accuracy = 0.0) }
            runCatching { repository.getModuleDetail(moduleId) }
                .onSuccess { detail ->
                    if (detail == null) {
                        _uiState.update {
                            it.copy(isLoading = false, error = "Tense module not found")
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                detail = detail,
                                exercises = detail.exercises.map(::tenseExerciseUiState),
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
            if (state.isCorrect) state
            else state.copy(selectedOptionIndex = optionIndex, result = null)
        }
    }

    fun updateText(exerciseId: String, value: String) {
        updateExercise(exerciseId) { state ->
            if (state.isCorrect) state else state.copy(textAnswer = value, result = null)
        }
    }

    fun toggleWord(exerciseId: String, wordIndex: Int) {
        updateExercise(exerciseId) { state ->
            if (state.isCorrect) return@updateExercise state
            val next = if (wordIndex in state.selectedWordIndices) {
                state.selectedWordIndices - wordIndex
            } else {
                state.selectedWordIndices + wordIndex
            }
            state.copy(selectedWordIndices = next, result = null)
        }
    }

    fun checkExercise(exerciseId: String) {
        val state = _uiState.value.exercises.firstOrNull { it.exercise.id == exerciseId } ?: return
        if (state.isChecked) return
        if (!state.exercise.isOpenEnded && state.answer.isBlank()) return
        if (state.exercise.type == TenseExerciseType.WRITE_ORIGINAL && state.textAnswer.isBlank()) return

        val evaluation = state.evaluate()
        updateExercise(exerciseId) { it.copy(result = evaluation) }
        viewModelScope.launch {
            repository.recordAttempt(state.exercise, evaluation)
        }
    }

    fun practiceSimilar(exerciseId: String) {
        val state = _uiState.value.exercises.firstOrNull { it.exercise.id == exerciseId } ?: return
        val similarId = state.result?.similarExerciseId ?: return
        viewModelScope.launch {
            val similar = repository.getExercise(similarId) ?: return@launch
            _uiState.update {
                it.copy(similarExercise = tenseExerciseUiState(similar, isSimilar = true))
            }
        }
    }

    fun dismissSimilar() {
        _uiState.update { it.copy(similarExercise = null) }
    }

    fun selectSimilarOption(optionIndex: Int) {
        _uiState.update { state ->
            val similar = state.similarExercise ?: return@update state
            if (similar.isCorrect) state else state.copy(
                similarExercise = similar.copy(
                    selectedOptionIndex = optionIndex,
                    result = null,
                ),
            )
        }
    }

    fun updateSimilarText(value: String) {
        _uiState.update { state ->
            val similar = state.similarExercise ?: return@update state
            if (similar.isCorrect) state else state.copy(
                similarExercise = similar.copy(textAnswer = value, result = null),
            )
        }
    }

    fun toggleSimilarWord(wordIndex: Int) {
        _uiState.update { state ->
            val similar = state.similarExercise ?: return@update state
            if (similar.isCorrect) return@update state
            val next = if (wordIndex in similar.selectedWordIndices) {
                similar.selectedWordIndices - wordIndex
            } else {
                similar.selectedWordIndices + wordIndex
            }
            state.copy(similarExercise = similar.copy(selectedWordIndices = next, result = null))
        }
    }

    fun checkSimilar() {
        val similar = _uiState.value.similarExercise ?: return
        if (similar.isChecked) return
        if (!similar.exercise.isOpenEnded && similar.answer.isBlank()) return
        val evaluation = similar.evaluate()
        _uiState.update {
            it.copy(similarExercise = similar.copy(result = evaluation))
        }
        viewModelScope.launch {
            repository.recordAttempt(similar.exercise, evaluation)
        }
    }

    fun finishLesson() {
        val state = _uiState.value
        val detail = state.detail ?: return
        if (!state.canFinish) return
        val accuracy = if (state.assessedCount == 0) 0.0
        else state.correctCount.toDouble() / state.assessedCount
        viewModelScope.launch {
            repository.scheduleReview(detail.module.id, accuracy)
            _uiState.update { it.copy(finished = true, accuracy = accuracy) }
        }
    }

    private fun updateExercise(
        exerciseId: String,
        transform: (TenseExerciseUiState) -> TenseExerciseUiState,
    ) {
        _uiState.update { state ->
            state.copy(
                exercises = state.exercises.map { exercise ->
                    if (exercise.exercise.id == exerciseId) transform(exercise) else exercise
                },
            )
        }
    }
}
