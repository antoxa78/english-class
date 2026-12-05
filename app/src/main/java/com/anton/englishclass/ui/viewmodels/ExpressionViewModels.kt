package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.domain.Expression
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpressionsViewModel @Inject constructor(
    learningRepository: LearningRepository,
) : ViewModel() {
    val expressions = learningRepository.observeExpressions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}

data class ExpressionDetailUiState(
    val isLoading: Boolean = true,
    val expression: Expression? = null,
    val error: String? = null,
)

@HiltViewModel
class ExpressionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learningRepository: LearningRepository,
) : ViewModel() {
    private val expressionId: String = checkNotNull(savedStateHandle["expressionId"])
    private val _uiState = MutableStateFlow(ExpressionDetailUiState())
    val uiState: StateFlow<ExpressionDetailUiState> = _uiState

    init {
        viewModelScope.launch {
            runCatching { learningRepository.getExpression(expressionId) }
                .onSuccess { expression ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            expression = expression,
                            error = if (expression == null) "Expression not found" else null,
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
}
