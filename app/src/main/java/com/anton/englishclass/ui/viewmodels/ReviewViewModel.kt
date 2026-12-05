package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.VocabularyRepository
import com.anton.englishclass.domain.VocabularyCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewQuestion(
    val card: VocabularyCard,
    val options: List<String>,
)

data class ReviewUiState(
    val isLoading: Boolean = true,
    val questions: List<ReviewQuestion> = emptyList(),
    val index: Int = 0,
    val selectedOption: String? = null,
    val answered: Boolean = false,
    val isCorrect: Boolean? = null,
    val correctCount: Int = 0,
    val finished: Boolean = false,
    val error: String? = null,
) {
    val current: ReviewQuestion? get() = questions.getOrNull(index)
    val total: Int get() = questions.size
    val hasCards: Boolean get() = questions.isNotEmpty()
    val currentNumber: Int get() = (index + 1).coerceAtMost(total)
}

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val repository: VocabularyRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { ReviewUiState(isLoading = true) }
            runCatching {
                val cards = repository.getDueCards(limit = 20)
                val dueTranslations = cards.map { it.word.translationRu }.distinct()
                cards.map { card ->
                    val correct = card.word.translationRu
                    val distractors = dueTranslations
                        .filter { it != correct }
                        .shuffled()
                        .take(3)
                        .toMutableList()
                    if (distractors.size < 3) {
                        val extra = repository.getRandomTranslations(card.word.id, 8)
                        distractors += extra.filter { it != correct && it !in distractors }
                    }
                    val options = (distractors.distinct().take(3) + correct)
                        .distinct()
                        .shuffled()
                    ReviewQuestion(card = card, options = options)
                }
            }.onSuccess { questions ->
                _uiState.update {
                    it.copy(isLoading = false, questions = questions)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message ?: "Could not load review")
                }
            }
        }
    }

    fun selectOption(option: String) {
        _uiState.update { state ->
            if (state.answered) state else state.copy(selectedOption = option)
        }
    }

    fun checkAnswer() {
        val state = _uiState.value
        val question = state.current ?: return
        val selected = state.selectedOption ?: return
        if (state.answered) return
        val correct = selected == question.card.word.translationRu
        viewModelScope.launch {
            runCatching {
                repository.review(question.card.word.id, correct)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        answered = true,
                        isCorrect = correct,
                        correctCount = it.correctCount + if (correct) 1 else 0,
                    )
                }
            }.onFailure { error ->
                _uiState.update { it.copy(error = error.message) }
            }
        }
    }

    fun next() {
        _uiState.update { state ->
            if (state.index + 1 >= state.questions.size) {
                state.copy(finished = true)
            } else {
                state.copy(
                    index = state.index + 1,
                    selectedOption = null,
                    answered = false,
                    isCorrect = null,
                )
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
