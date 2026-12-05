package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.ai.AiModel
import com.anton.englishclass.ai.AiProvider
import com.anton.englishclass.ai.AiProviderCatalog
import com.anton.englishclass.ai.AiProviderCost
import com.anton.englishclass.ai.AiProviderType
import com.anton.englishclass.ai.ModelSort
import com.anton.englishclass.ai.TutorService
import com.anton.englishclass.data.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiSettingsUiState(
    val isLoading: Boolean = true,
    val enabled: Boolean = false,
    val selectedProvider: AiProviderType = AiProviderType.CUSTOM,
    val endpoint: String = "https://api.openai.com/v1",
    val apiKey: String = "",
    val model: String = "gpt-4o-mini",
    val timeoutSeconds: Int = 60,
    val showKey: Boolean = false,
    val isTesting: Boolean = false,
    val isSaving: Boolean = false,
    val testSuccess: Boolean? = null,
    val testMessage: String? = null,
    val savedEvent: Boolean = false,
    val modelSheetOpen: Boolean = false,
    val models: List<AiModel> = emptyList(),
    val modelsLoading: Boolean = false,
    val modelsError: String? = null,
    val modelQuery: String = "",
    val freeOnly: Boolean = false,
    val modelSort: ModelSort = ModelSort.POPULAR,
) {
    val canSave: Boolean
        get() = endpoint.isNotBlank() && model.isNotBlank() && !isSaving && !isTesting
}

@HiltViewModel
class AiSettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val tutorService: TutorService,
    private val aiProvider: AiProvider,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AiSettingsUiState())
    val uiState: StateFlow<AiSettingsUiState> = _uiState

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository.current()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    enabled = prefs.aiEnabled,
                    selectedProvider = AiProviderCatalog.detect(prefs.aiEndpoint),
                    endpoint = prefs.aiEndpoint,
                    apiKey = prefs.aiApiKey,
                    model = prefs.aiModel,
                    timeoutSeconds = prefs.aiTimeoutSeconds,
                )
            }
        }
    }

    fun setEnabled(value: Boolean) = _uiState.update { it.copy(enabled = value) }
    fun setEndpoint(value: String) = _uiState.update {
        it.copy(
            endpoint = value,
            selectedProvider = AiProviderCatalog.detect(value),
            models = emptyList(),
            modelsError = null,
            testSuccess = null,
            testMessage = null,
        )
    }

    /**
     * Switching provider clears the old key so an OpenAI key is never sent to
     * OpenRouter/Gemini/Groq by accident. The user enters the new provider's key.
     */
    fun selectProvider(type: AiProviderType) {
        val preset = AiProviderCatalog.byType(type) ?: return
        val current = _uiState.value
        if (type == AiProviderType.CUSTOM) {
            _uiState.update {
                it.copy(
                    selectedProvider = type,
                    testSuccess = null,
                    testMessage = null,
                )
            }
            return
        }
        if (current.selectedProvider == type) return
        _uiState.update {
            it.copy(
                selectedProvider = type,
                endpoint = preset.endpoint,
                model = preset.defaultModel,
                apiKey = "",
                showKey = false,
                freeOnly = preset.cost != AiProviderCost.PAID,
                models = emptyList(),
                modelsError = null,
                testSuccess = null,
                testMessage = null,
            )
        }
    }
    fun setApiKey(value: String) = _uiState.update {
        it.copy(
            apiKey = value,
            models = emptyList(),
            modelsError = null,
            testSuccess = null,
            testMessage = null,
        )
    }
    fun setModel(value: String) = _uiState.update {
        it.copy(
            model = value,
            testSuccess = null,
            testMessage = null,
        )
    }
    fun setTimeout(value: Int) = _uiState.update { it.copy(timeoutSeconds = value.coerceIn(10, 180)) }
    fun toggleShowKey() = _uiState.update { it.copy(showKey = !it.showKey) }
    fun consumeSavedEvent() = _uiState.update { it.copy(savedEvent = false) }

    fun openModelBrowser() {
        _uiState.update { it.copy(modelSheetOpen = true, modelsError = null) }
        loadModels()
    }

    fun closeModelBrowser() {
        _uiState.update { it.copy(modelSheetOpen = false) }
    }

    fun refreshModels() {
        loadModels()
    }

    fun setModelQuery(value: String) {
        _uiState.update { it.copy(modelQuery = value) }
    }

    fun setFreeOnly(value: Boolean) {
        _uiState.update { it.copy(freeOnly = value) }
    }

    fun toggleFreeOnly() {
        _uiState.update { it.copy(freeOnly = !it.freeOnly) }
    }

    fun setModelSort(sort: ModelSort) {        _uiState.update { it.copy(modelSort = sort) }
    }

    fun selectModel(modelId: String) {
        _uiState.update {
            it.copy(
                model = modelId,
                modelSheetOpen = false,
                testSuccess = null,
                testMessage = null,
            )
        }
    }

    fun loadModels() {
        val state = _uiState.value
        if (state.modelsLoading) return
        if (state.endpoint.isBlank()) {
            _uiState.update {
                it.copy(modelsError = "Set an API endpoint first.", models = emptyList())
            }
            return
        }
        _uiState.update { it.copy(modelsLoading = true, modelsError = null) }
        viewModelScope.launch {
            aiProvider.listModels(
                endpoint = state.endpoint,
                apiKey = state.apiKey,
                timeoutSeconds = state.timeoutSeconds,
            ).onSuccess { models ->
                _uiState.update {
                    it.copy(modelsLoading = false, models = models, modelsError = null)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        modelsLoading = false,
                        models = emptyList(),
                        modelsError = error.message ?: "Could not load models",
                    )
                }
            }
        }
    }

    fun save() {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            runCatching { persist(state) }
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, savedEvent = true) }
                }
                .onFailure {
                    _uiState.update { it.copy(isSaving = false) }
                }
        }
    }

    fun testConnection() {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isTesting = true, testSuccess = null, testMessage = null)
            }
            runCatching { persist(state) }
            val result = tutorService.testConnection()
            result.onSuccess { answer ->
                _uiState.update {
                    it.copy(
                        isTesting = false,
                        testSuccess = true,
                        testMessage = answer.take(160),
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isTesting = false,
                        testSuccess = false,
                        testMessage = error.message ?: "Unknown error",
                    )
                }
            }
        }
    }

    private suspend fun persist(state: AiSettingsUiState) {
        preferencesRepository.saveAiSettings(
            enabled = state.enabled,
            endpoint = state.endpoint,
            apiKey = state.apiKey,
            model = state.model,
            timeoutSeconds = state.timeoutSeconds,
        )
    }
}
