package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.data.ProgressRepository
import com.anton.englishclass.domain.CefrLevel
import com.anton.englishclass.domain.DashboardStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgressUiState(
    val isLoading: Boolean = true,
    val dashboard: DashboardStats? = null,
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    val uiState = progressRepository.observeDashboard()
        .map { ProgressUiState(isLoading = false, dashboard = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProgressUiState(),
        )

    fun advanceToB1() {
        viewModelScope.launch {
            preferencesRepository.setLevel(CefrLevel.B1)
        }
    }
}
