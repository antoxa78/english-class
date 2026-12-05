package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.ai.TutorService
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.data.ProgressRepository
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.LessonWithProgress
import com.anton.englishclass.domain.TopicAccuracy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiLessonsUiState(
    val isLoading: Boolean = true,
    val aiReady: Boolean = false,
    val levelLabel: String = "A2+",
    val lessons: List<LessonWithProgress> = emptyList(),
    val grammarTopics: List<GrammarTopic> = emptyList(),
    val weakAreas: List<TopicAccuracy> = emptyList(),
    val selectedTopicId: String? = null,
    val generating: Boolean = false,
    val generatedLessonId: String? = null,
    val error: String? = null,
) {
    val effectiveTopicId: String?
        get() = selectedTopicId?.takeIf { selected ->
            grammarTopics.any { it.id == selected }
        } ?: weakAreas.firstOrNull { weak ->
            grammarTopics.any { it.id == weak.topicId }
        }?.topicId ?: grammarTopics.firstOrNull()?.id

    val effectiveTopic: GrammarTopic?
        get() = grammarTopics.firstOrNull { it.id == effectiveTopicId }

    val usesWeakAreaFocus: Boolean
        get() = selectedTopicId == null &&
            weakAreas.any { it.topicId == effectiveTopicId }

    val canGenerate: Boolean
        get() = aiReady && !generating && effectiveTopic != null
}

@HiltViewModel
class AiLessonsViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    progressRepository: ProgressRepository,
    private val tutorService: TutorService,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AiLessonsUiState())
    val uiState: StateFlow<AiLessonsUiState> = _uiState

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        aiReady = prefs.aiReady,
                        levelLabel = prefs.currentLevel.label,
                    )
                }
            }
        }
        viewModelScope.launch {
            learningRepository.observeAiLessons().collect { lessons ->
                _uiState.update {
                    it.copy(lessons = lessons.sortedByDescending { item -> item.lesson.orderIndex })
                }
            }
        }
        viewModelScope.launch {
            learningRepository.observeGrammarTopics().collect { topics ->
                _uiState.update { it.copy(grammarTopics = topics, isLoading = false) }
            }
        }
        viewModelScope.launch {
            progressRepository.observeDashboard().collect { dashboard ->
                _uiState.update { it.copy(weakAreas = dashboard.weakAreas) }
            }
        }
    }

    fun selectTopic(topicId: String?) {
        _uiState.update {
            it.copy(
                selectedTopicId = topicId,
                generatedLessonId = null,
                error = null,
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun generate() {
        val state = _uiState.value
        val topic = state.effectiveTopic ?: return
        if (!state.canGenerate) return

        _uiState.update {
            it.copy(generating = true, error = null, generatedLessonId = null)
        }
        viewModelScope.launch {
            tutorService.generateLesson(
                topic = topic,
                level = state.levelLabel,
                weakAreas = state.weakAreas.map { it.titleRu },
            ).onSuccess { generated ->
                runCatching {
                    learningRepository.saveAiLesson(topic, generated)
                }.onSuccess { lessonId ->
                    _uiState.update {
                        it.copy(generating = false, generatedLessonId = lessonId)
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            generating = false,
                            error = error.message ?: "Could not save the generated lesson",
                        )
                    }
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        generating = false,
                        error = error.message ?: "Could not generate the lesson",
                    )
                }
            }
        }
    }
}
