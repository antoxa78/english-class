package com.anton.englishclass.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.AppLanguage
import com.anton.englishclass.data.BackupRepository
import com.anton.englishclass.data.ImportSummary
import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.data.ThemeMode
import com.anton.englishclass.data.UserPreferences
import com.anton.englishclass.domain.CefrLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SettingsEvent {
    data object ExportSuccess : SettingsEvent
    data class ImportSuccess(val summary: ImportSummary) : SettingsEvent
    data class Failure(val message: String) : SettingsEvent
    data object ResetDone : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val backupRepository: BackupRepository,
) : ViewModel() {
    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(),
        )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy

    private val eventChannel = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setTheme(mode) }
    }

    fun setLevel(level: CefrLevel) {
        viewModelScope.launch { preferencesRepository.setLevel(level) }
    }

    fun setDailyGoal(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setDailyGoal(minutes) }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { preferencesRepository.setTtsSpeed(speed) }
    }

    fun export(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            backupRepository.exportTo(uri)
                .onSuccess { eventChannel.send(SettingsEvent.ExportSuccess) }
                .onFailure { eventChannel.send(SettingsEvent.Failure(it.message ?: "Export failed")) }
            _isBusy.value = false
        }
    }

    fun import(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            backupRepository.importFrom(uri)
                .onSuccess { eventChannel.send(SettingsEvent.ImportSuccess(it)) }
                .onFailure { eventChannel.send(SettingsEvent.Failure(it.message ?: "Import failed")) }
            _isBusy.value = false
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching { backupRepository.resetProgress() }
                .onSuccess { eventChannel.send(SettingsEvent.ResetDone) }
                .onFailure { eventChannel.send(SettingsEvent.Failure(it.message ?: "Reset failed")) }
            _isBusy.value = false
        }
    }
}
