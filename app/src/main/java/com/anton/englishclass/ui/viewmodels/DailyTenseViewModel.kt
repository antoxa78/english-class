package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.TenseRepository
import com.anton.englishclass.domain.tense.TenseDailySession
import com.anton.englishclass.domain.tense.TenseExerciseType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DailyTenseUiState(
    val isLoading: Boolean = true,
    val session: TenseDailySession? = null,
    val exercises: List<TenseExerciseUiState> = emptyList(),
    val finished: Boolean = false,
    val accuracy: Double = 0.0,
    val error: String? = null,
) {
    val assessedCount: Int get() = exercises.count { !it.exercise.isOpenEnded }
    val correctCount: Int get() = exercises.count { !it.exercise.isOpenEnded && it.isCorrect }
    val allChecked: Boolean get() = exercises.isNotEmpty() && exercises.all { it.isChecked }
    val canFinish: Boolean get() = allChecked && !finished && assessedCount > 0
}

@HiltViewModel
class DailyTenseViewModel @Inject constructor(
    private val repository: TenseRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DailyTenseUiState())
    val uiState: StateFlow<DailyTenseUiState> = _uiState

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { DailyTenseUiState(isLoading = true) }
            runCatching { repository.buildDailySession() }
                .onSuccess { session ->
                    _uiState.update {
                        if (session == null) {
                            it.copy(
                                isLoading = false,
                                error = "No tense exercises are available yet.",
                            )
                        } else {
                            it.copy(
                                isLoading = false,
                                session = session,
                                exercises = session.exercises.map(::tenseExerciseUiState),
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
        update(exerciseId) { state ->
            if (state.isCorrect) state
            else state.copy(selectedOptionIndex = optionIndex, result = null)
        }
    }

    fun updateText(exerciseId: String, value: String) {
        update(exerciseId) { state ->
            if (state.isCorrect) state else state.copy(textAnswer = value, result = null)
        }
    }

    fun toggleWord(exerciseId: String, wordIndex: Int) {
        update(exerciseId) { state ->
            if (state.isCorrect) return@update state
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
        update(exerciseId) { it.copy(result = evaluation) }
        viewModelScope.launch {
            repository.recordAttempt(state.exercise, evaluation)
        }
    }

    fun finishSession() {
        val state = _uiState.value
        val session = state.session ?: return
        if (!state.canFinish) return
        val accuracy = if (state.assessedCount == 0) 0.0
        else state.correctCount.toDouble() / state.assessedCount
        viewModelScope.launch {
            repository.scheduleReview(session.focusModule.id, accuracy)
            _uiState.update { it.copy(finished = true, accuracy = accuracy) }
        }
    }

    private fun update(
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
