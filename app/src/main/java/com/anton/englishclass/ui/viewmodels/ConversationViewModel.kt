package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.ai.AiMessage
import com.anton.englishclass.ai.TutorService
import com.anton.englishclass.data.PracticeRepository
import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.domain.WritingFeedback
import com.anton.englishclass.learning.ConversationContent
import com.anton.englishclass.learning.ConversationScenario
import com.anton.englishclass.learning.LocalFeedbackEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConversationMessage(
    val id: Long,
    val fromTutor: Boolean,
    val text: String,
    val hintRu: String? = null,
    val feedback: WritingFeedback? = null,
    val offlineFallback: Boolean = false,
)

data class ConversationUiState(
    val scenarios: List<ConversationScenario> = ConversationContent.scenarios,
    val scenario: ConversationScenario? = null,
    val messages: List<ConversationMessage> = emptyList(),
    val input: String = "",
    val isSending: Boolean = false,
    val aiReady: Boolean = false,
    val levelLabel: String = "A2+",
    val usedAi: Boolean = false,
    val offlineQuestionIndex: Int = 1,
    val practiceComplete: Boolean = false,
    val sessionEnded: Boolean = false,
    val showSummary: Boolean = false,
    val summary: List<WritingFeedback> = emptyList(),
    val summarySaved: Boolean = false,
    val error: String? = null,
) {
    val userMessageCount: Int get() = messages.count { !it.fromTutor }
    val canSummarize: Boolean get() = userMessageCount >= 1 && !isSending
}

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val tutorService: TutorService,
    private val practiceRepository: PracticeRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState
    private var nextMessageId = 1L

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(aiReady = prefs.aiReady, levelLabel = prefs.currentLevel.label)
                }
            }
        }
    }

    fun selectScenario(scenario: ConversationScenario) {
        nextMessageId = 1L
        val opening = scenario.questions.firstOrNull()
        _uiState.update {
            it.copy(
                scenario = scenario,
                messages = listOf(
                    ConversationMessage(
                        id = nextMessageId++,
                        fromTutor = true,
                        text = opening?.en ?: "Hello! Let's practise English together.",
                        hintRu = opening?.ru,
                    ),
                ),
                input = "",
                isSending = false,
                usedAi = false,
                offlineQuestionIndex = 1,
                practiceComplete = false,
                sessionEnded = false,
                showSummary = false,
                summary = emptyList(),
                summarySaved = false,
                error = null,
            )
        }
    }

    fun changeScenario() {
        nextMessageId = 1L
        _uiState.update {
            it.copy(
                scenario = null,
                messages = emptyList(),
                input = "",
                isSending = false,
                usedAi = false,
                offlineQuestionIndex = 1,
                practiceComplete = false,
                sessionEnded = false,
                showSummary = false,
                summary = emptyList(),
                summarySaved = false,
                error = null,
            )
        }
    }

    fun updateInput(value: String) {
        _uiState.update { it.copy(input = value) }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun send() {
        val state = _uiState.value
        val scenario = state.scenario ?: return
        val text = state.input.trim()
        if (text.isBlank() || state.isSending || state.sessionEnded) return

        val userMessage = ConversationMessage(
            id = nextMessageId++,
            fromTutor = false,
            text = text,
        )
        val historyMessages = state.messages + userMessage
        _uiState.update {
            it.copy(
                messages = historyMessages,
                input = "",
                isSending = true,
                error = null,
            )
        }

        viewModelScope.launch {
            if (state.aiReady) {
                val history = historyMessages.map { message ->
                    AiMessage(
                        role = if (message.fromTutor) "assistant" else "user",
                        content = message.text,
                    )
                }
                val result = tutorService.conversationReply(
                    level = state.levelLabel,
                    topic = scenario.aiTopicEn,
                    history = history,
                )
                result.onSuccess { turn ->
                    val feedback = buildFeedback(
                        original = text,
                        correction = turn.correction,
                        whyRu = turn.whyRu,
                        natural = turn.natural,
                        aiUsed = true,
                    )
                    _uiState.update {
                        it.copy(
                            messages = it.messages + ConversationMessage(
                                id = nextMessageId++,
                                fromTutor = true,
                                text = turn.reply,
                                feedback = feedback,
                            ),
                            isSending = false,
                            usedAi = true,
                        )
                    }
                }.onFailure { error ->
                    val local = LocalFeedbackEngine.reviewConversation(text)
                    val fallback = offlineReply(state, scenario)
                    _uiState.update {
                        it.copy(
                            messages = it.messages + ConversationMessage(
                                id = nextMessageId++,
                                fromTutor = true,
                                text = fallback.first,
                                hintRu = fallback.second,
                                feedback = local,
                                offlineFallback = true,
                            ),
                            isSending = false,
                            offlineQuestionIndex = it.offlineQuestionIndex + 1,
                            practiceComplete = fallback.third,
                            error = error.message ?: "AI error",
                        )
                    }
                }
            } else {
                val local = LocalFeedbackEngine.reviewConversation(text)
                val fallback = offlineReply(state, scenario)
                _uiState.update {
                    it.copy(
                        messages = it.messages + ConversationMessage(
                            id = nextMessageId++,
                            fromTutor = true,
                            text = fallback.first,
                            hintRu = fallback.second,
                            feedback = local,
                        ),
                        isSending = false,
                        offlineQuestionIndex = it.offlineQuestionIndex + 1,
                        practiceComplete = fallback.third,
                    )
                }
            }
        }
    }

    private fun buildFeedback(
        original: String,
        correction: String?,
        whyRu: String?,
        natural: String?,
        aiUsed: Boolean,
    ): WritingFeedback? {
        val corrected = correction?.takeIf { it.isNotBlank() } ?: original
        val naturalVersion = natural?.takeIf { it.isNotBlank() }
        if (corrected == original && naturalVersion == null) return null
        return WritingFeedback(
            original = original,
            corrected = corrected,
            explanationRu = whyRu.orEmpty(),
            naturalVersion = naturalVersion ?: corrected,
            grammarTopic = "Conversation",
            aiUsed = aiUsed,
        )
    }

    /** Returns text, Russian hint and whether the scripted questions are finished. */
    private fun offlineReply(
        state: ConversationUiState,
        scenario: ConversationScenario,
    ): Triple<String, String?, Boolean> {
        val index = state.offlineQuestionIndex
        val question = scenario.questions.getOrNull(index)
        return if (question != null) {
            Triple(question.en, question.ru, false)
        } else {
            Triple(
                "Great practice! You have finished the questions for this topic. " +
                    "Finish the session to see your summary.",
                "Отличная практика! Вопросы этой темы закончились. Завершите сессию, чтобы увидеть итоги.",
                true,
            )
        }
    }

    fun summarize() {
        val state = _uiState.value
        if (state.showSummary) return
        val corrections = state.messages
            .mapNotNull { it.feedback }
            .distinctBy { it.original + it.corrected }
        if (state.summarySaved) {
            _uiState.update { it.copy(showSummary = true, summary = corrections) }
            return
        }
        val scenario = state.scenario ?: return
        viewModelScope.launch {
            val summaryText = if (corrections.isEmpty()) {
                "No significant mistakes found."
            } else {
                corrections.joinToString("\n") { "${it.original} → ${it.corrected}" }
            }
            runCatching {
                practiceRepository.saveConversationSummary(
                    title = scenario.titleEn,
                    summary = summaryText,
                    corrections = corrections,
                    aiUsed = state.usedAi,
                )
            }
            _uiState.update {
                it.copy(
                    showSummary = true,
                    summary = corrections,
                    summarySaved = true,
                    sessionEnded = true,
                )
            }
        }
    }

    fun dismissSummary() {
        _uiState.update { it.copy(showSummary = false) }
    }
}
