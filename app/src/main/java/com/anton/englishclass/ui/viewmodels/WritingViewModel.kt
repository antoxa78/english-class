package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.ai.TutorService
import com.anton.englishclass.data.PracticeRepository
import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.domain.PracticeSession
import com.anton.englishclass.domain.WritingFeedback
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WritingUiState(
    val text: String = "",
    val isChecking: Boolean = false,
    val feedback: WritingFeedback? = null,
    val aiReady: Boolean = false,
    val levelLabel: String = "A2+",
    val recent: List<PracticeSession> = emptyList(),
    val error: String? = null,
) {
    val canCheck: Boolean get() = text.trim().length >= 10 && !isChecking
}

@HiltViewModel
class WritingViewModel @Inject constructor(
    private val tutorService: TutorService,
    private val practiceRepository: PracticeRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(WritingUiState())
    val uiState: StateFlow<WritingUiState> = _uiState
    val recent = practiceRepository.observeRecentWriting(8).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(aiReady = prefs.aiReady, levelLabel = prefs.currentLevel.label)
                }
            }
        }
    }

    fun updateText(value: String) {
        _uiState.update { it.copy(text = value, feedback = null, error = null) }
    }

    fun clear() {
        _uiState.update { it.copy(text = "", feedback = null, error = null) }
    }

    fun check() {
        val state = _uiState.value
        if (!state.canCheck) return
        _uiState.update { it.copy(isChecking = true, error = null) }
        viewModelScope.launch {
            runCatching {
                tutorService.writingFeedback(state.text, state.levelLabel)
            }.onSuccess { feedback ->
                runCatching {
                    practiceRepository.saveWriting(feedback, title = "Writing practice")
                }
                _uiState.update { it.copy(isChecking = false, feedback = feedback) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isChecking = false,
                        error = error.message ?: "Could not check the text",
                    )
                }
            }
        }
    }
}
