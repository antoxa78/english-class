package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.ContentSeeder
import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.data.TenseSeeder
import com.anton.englishclass.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val preferences: UserPreferences = UserPreferences(),
    val preferencesLoaded: Boolean = false,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val contentSeeder: ContentSeeder,
    private val tenseSeeder: TenseSeeder,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val loading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)
    private val storedPreferences = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    val uiState = combine(
        loading,
        error,
        storedPreferences,
    ) { isLoading, errorMessage, prefs ->
        MainUiState(
            isLoading = isLoading,
            error = errorMessage,
            preferences = prefs ?: UserPreferences(),
            preferencesLoaded = prefs != null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainUiState(),
    )

    init {
        seed()
    }

    fun retry() {
        if (loading.value) return
        seed()
    }

    private fun seed() {
        loading.value = true
        error.value = null
        viewModelScope.launch {
            runCatching {
                contentSeeder.ensureSeeded()
                tenseSeeder.ensureSeeded()
            }.onFailure { error.value = it.message ?: "Content error" }
            loading.value = false
        }
    }
}
