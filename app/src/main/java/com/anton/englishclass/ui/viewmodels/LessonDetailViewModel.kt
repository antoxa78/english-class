package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.domain.ChallengeType
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.Lesson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LessonDetailUiState(
    val isLoading: Boolean = true,
    val lesson: Lesson? = null,
    val grammarTopic: GrammarTopic? = null,
    val exercises: List<ExerciseUiState> = emptyList(),
    val extraExerciseCount: Int = 0,
    val challengeText: String = "",
    val challengeDone: Boolean = false,
    val thinkingResponses: Map<String, String> = emptyMap(),
    val showAnswerKey: Boolean = false,
    val completed: Boolean = false,
    val justCompleted: Boolean = false,
    val error: String? = null,
    val actionError: String? = null,
) {
    val allExercisesChecked: Boolean
        get() = exercises.isNotEmpty() && exercises.all { it.isChecked }

    val challengeSatisfied: Boolean
        get() = when (lesson?.challengeType) {
            ChallengeType.SPEAKING -> challengeDone
            ChallengeType.WRITING -> challengeText.trim().isNotEmpty()
            null -> true
        }

    val thinkingComplete: Boolean
        get() = THINKING_PROMPT_IDS.all { id ->
            thinkingResponses[id]?.isNotBlank() == true
        }

    val canFinish: Boolean
        get() = allExercisesChecked && challengeSatisfied && thinkingComplete && !completed

    val correctCount: Int get() = exercises.count { it.isCorrect }

    companion object {
        val THINKING_PROMPT_IDS = listOf("think_1", "think_2")
    }
}

@HiltViewModel
class LessonDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learningRepository: LearningRepository,
) : ViewModel() {
    private val lessonId: String = checkNotNull(savedStateHandle["lessonId"])
    private val _uiState = MutableStateFlow(LessonDetailUiState())
    val uiState: StateFlow<LessonDetailUiState> = _uiState

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { learningRepository.getLessonDetail(lessonId) }
                .onSuccess { detail ->
                    if (detail == null) {
                        _uiState.update {
                            it.copy(isLoading = false, error = "Lesson not found")
                        }
                        return@onSuccess
                    }
                    val baseIds = detail.exercises.map { it.id }.toSet()
                    val extras = learningRepository.getExtraPracticeForLesson(
                        lesson = detail.lesson,
                        existingExerciseIds = baseIds,
                        limit = 2,
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            lesson = detail.lesson,
                            grammarTopic = detail.grammarTopic,
                            exercises = (detail.exercises + extras).map(::exerciseUiState),
                            extraExerciseCount = extras.size,
                            challengeText = detail.progress?.challengeText.orEmpty(),
                            challengeDone = detail.progress?.challengeDone == true,
                            thinkingResponses = detail.progress?.thinkingResponses.orEmpty(),
                            completed = detail.progress?.isCompleted == true,
                        )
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
            else state.copy(selectedOption = optionIndex, result = null)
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
            runCatching {
                learningRepository.recordAttempt(state.exercise, result.userAnswer, result.isCorrect)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(actionError = error.message ?: "Could not save the answer")
                }
            }
        }
    }

    fun toggleAnswerKey() {
        _uiState.update { it.copy(showAnswerKey = !it.showAnswerKey) }
    }

    fun updateChallengeText(value: String) {
        _uiState.update { it.copy(challengeText = value) }
    }

    fun toggleSpokenChallenge() {
        _uiState.update { it.copy(challengeDone = !it.challengeDone) }
    }

    fun updateThinkingResponse(promptId: String, value: String) {
        _uiState.update {
            it.copy(thinkingResponses = it.thinkingResponses + (promptId to value))
        }
    }

    fun finishLesson() {
        val state = _uiState.value
        if (!state.canFinish) return
        val lesson = state.lesson ?: return
        viewModelScope.launch {
            runCatching {
                learningRepository.completeLesson(
                    lessonId = lesson.id,
                    correctAnswers = state.correctCount,
                    totalExercises = state.exercises.size,
                    challengeText = state.challengeText,
                    challengeDone = true,
                    thinkingResponses = state.thinkingResponses
                        .filterValues { it.isNotBlank() },
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(completed = true, justCompleted = true, actionError = null)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(actionError = error.message ?: "Could not finish the lesson")
                }
            }
        }
    }

    fun dismissActionError() {
        _uiState.update { it.copy(actionError = null) }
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
