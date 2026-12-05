package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.learning.ListeningContent
import com.anton.englishclass.learning.ListeningExercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListeningUiState(
    val isLoading: Boolean = true,
    val exercise: ListeningExercise? = null,
    val showTranscript: Boolean = false,
    val showTranslation: Boolean = false,
    val selectedAnswers: Map<Int, String> = emptyMap(),
    val results: Map<Int, Boolean> = emptyMap(),
    val error: String? = null,
) {
    val answeredCount: Int get() = results.size
    val totalQuestions: Int get() = exercise?.questions?.size ?: 0
}

@HiltViewModel
class ListeningViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learningRepository: LearningRepository,
) : ViewModel() {
    private val exerciseId: String = checkNotNull(savedStateHandle["exerciseId"])
    private val _uiState = MutableStateFlow(ListeningUiState())
    val uiState: StateFlow<ListeningUiState> = _uiState

    init {
        val exercise = ListeningContent.byId(exerciseId)
        _uiState.update {
            it.copy(
                isLoading = false,
                exercise = exercise,
                error = if (exercise == null) "Listening exercise not found" else null,
            )
        }
    }

    fun toggleTranscript() {
        _uiState.update { it.copy(showTranscript = !it.showTranscript) }
    }

    fun toggleTranslation() {
        _uiState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    fun answerQuestion(questionIndex: Int, option: String) {
        val state = _uiState.value
        if (state.results.containsKey(questionIndex)) return
        val question = state.exercise?.questions?.getOrNull(questionIndex) ?: return
        val isCorrect = option == question.correctAnswer
        _uiState.update {
            it.copy(
                selectedAnswers = it.selectedAnswers + (questionIndex to option),
                results = it.results + (questionIndex to isCorrect),
            )
        }
        viewModelScope.launch {
            learningRepository.recordListeningResult(isCorrect)
        }
    }
}
