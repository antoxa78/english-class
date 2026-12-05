package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.TenseRepository
import com.anton.englishclass.domain.tense.TenseDashboard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class TenseDashboardUiState(
    val isLoading: Boolean = true,
    val dashboard: TenseDashboard? = null,
)

@HiltViewModel
class TenseDashboardViewModel @Inject constructor(
    repository: TenseRepository,
) : ViewModel() {
    val uiState = repository.observeDashboard()
        .map { TenseDashboardUiState(isLoading = false, dashboard = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TenseDashboardUiState(),
        )
}
