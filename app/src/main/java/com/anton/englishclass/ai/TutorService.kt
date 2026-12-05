package com.anton.englishclass.ai

import com.anton.englishclass.data.PreferencesRepository
import com.anton.englishclass.domain.WritingFeedback
import com.anton.englishclass.learning.LocalFeedbackEngine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TutorService @Inject constructor(
    private val aiProvider: AiProvider,
    private val preferencesRepository: PreferencesRepository,
) {
    suspend fun isAiReady(): Boolean = preferencesRepository.current().aiReady

    suspend fun conversationReply(
        level: String,
        topic: String,
        history: List<AiMessage>,
    ): Result<ConversationTurn> {
        val config = preferencesRepository.current()
        if (!config.aiReady) {
            return Result.failure(IllegalStateException("AI is not configured"))
        }
        val messages = buildList {
            add(AiMessage("system", TutorPrompts.conversationSystem(level, topic)))
            addAll(history)
        }
        return aiProvider.chat(messages, temperature = 0.7, maxTokens = 500)
            .mapCatching { raw ->
                val parsed = TutorPrompts.parseConversation(raw)
                if (parsed.reply.isBlank()) {
                    throw IllegalStateException("AI вернул ответ без текста. Попробуйте ещё раз.")
                }
                parsed
            }
    }

    suspend fun writingFeedback(text: String, level: String): WritingFeedback {
        val config = preferencesRepository.current()
        if (!config.aiReady) {
            return LocalFeedbackEngine.reviewWriting(text)
        }
        val result = aiProvider.chat(
            messages = TutorPrompts.reviewMessages(text, level),
            temperature = 0.3,
            maxTokens = 900,
        )
        val parsed = result.getOrNull()?.let(TutorPrompts::parseWriting)
        if (parsed != null) {
            return parsed.copy(original = text.trim())
        }
        val fallback = LocalFeedbackEngine.reviewWriting(text)
        val reason = result.exceptionOrNull()?.message ?: "AI вернул ответ в неожиданном формате."
        return fallback.copy(
            explanationRu = fallback.explanationRu +
                "\n\nAI недоступен: $reason\nПоказана офлайн-проверка.",
        )
    }

    suspend fun testConnection(): Result<String> = aiProvider.testConnection()

    suspend fun generateLesson(
        topic: com.anton.englishclass.domain.GrammarTopic,
        level: String,
        weakAreas: List<String>,
    ): Result<GeneratedLesson> {
        val config = preferencesRepository.current()
        if (!config.aiReady) {
            return Result.failure(IllegalStateException("AI is not configured"))
        }
        return aiProvider.chat(
            messages = TutorPrompts.lessonGenerationMessages(topic, level, weakAreas),
            temperature = 0.45,
            maxTokens = 5000,
        ).mapCatching { raw ->
            GeneratedLessonParser.parse(raw)
                ?: throw IllegalStateException(
                    "AI вернул урок в неожиданном формате. Попробуйте создать ещё раз.",
                )
        }
    }
}
