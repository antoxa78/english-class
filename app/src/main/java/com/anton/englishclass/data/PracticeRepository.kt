package com.anton.englishclass.data

import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.toDomain
import com.anton.englishclass.database.PracticeSessionEntity
import com.anton.englishclass.domain.PracticeSession
import com.anton.englishclass.domain.PracticeType
import com.anton.englishclass.domain.WritingFeedback
import com.anton.englishclass.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PracticeRepository @Inject constructor(
    private val database: AppDatabase,
) {
    private val practiceDao = database.practiceDao()
    private val progressDao = database.progressDao()

    fun observeRecentWriting(limit: Int = 10): Flow<List<PracticeSession>> =
        practiceDao.observeRecent(limit * 2).map { rows ->
            rows.filter { it.type == PracticeType.WRITING.name }
                .take(limit)
                .map { it.toDomain() }
        }

    fun observeRecentConversations(limit: Int = 10): Flow<List<PracticeSession>> =
        practiceDao.observeRecent(limit * 2).map { rows ->
            rows.filter { it.type == PracticeType.CONVERSATION.name }
                .take(limit)
                .map { it.toDomain() }
        }

    suspend fun saveWriting(feedback: WritingFeedback, title: String): PracticeSession {
        val now = System.currentTimeMillis()
        val entity = PracticeSessionEntity(
            type = PracticeType.WRITING.name,
            title = title,
            userText = feedback.original,
            correctedText = feedback.corrected,
            explanationRu = feedback.explanationRu,
            naturalVersion = feedback.naturalVersion,
            grammarTopic = feedback.grammarTopic,
            aiUsed = feedback.aiUsed,
            createdAt = now,
        )
        val id = practiceDao.insert(entity)
        incrementPracticeActivity(now)
        return entity.copy(id = id).toDomain()
    }

    suspend fun saveConversationSummary(
        title: String,
        summary: String,
        corrections: List<WritingFeedback>,
        aiUsed: Boolean,
    ): PracticeSession {
        val now = System.currentTimeMillis()
        val entity = PracticeSessionEntity(
            type = PracticeType.CONVERSATION.name,
            title = title,
            userText = summary,
            correctedText = corrections.lastOrNull()?.corrected,
            explanationRu = corrections.joinToString("\n\n") { it.explanationRu }.ifBlank { null },
            naturalVersion = corrections.lastOrNull()?.naturalVersion,
            grammarTopic = corrections.firstOrNull()?.grammarTopic,
            aiUsed = aiUsed,
            createdAt = now,
        )
        val id = practiceDao.insert(entity)
        incrementPracticeActivity(now)
        return entity.copy(id = id).toDomain()
    }

    suspend fun saveSpeakingPractice(
        title: String,
        target: String,
        recognized: String,
        matchPercent: Int,
    ) {
        val now = System.currentTimeMillis()
        practiceDao.insert(
            PracticeSessionEntity(
                type = PracticeType.SPEAKING.name,
                title = title,
                userText = recognized,
                correctedText = target,
                explanationRu = "Совпадение слов: $matchPercent%. Это оценка распознавания, а не полная оценка произношения.",
                naturalVersion = null,
                grammarTopic = null,
                aiUsed = false,
                createdAt = now,
            ),
        )
        incrementPracticeActivity(now)
    }

    private suspend fun incrementPracticeActivity(now: Long) {
        progressDao.incrementDailyActivity(
            date = TimeUtils.todayKey(),
            exercises = 0,
            lessons = 0,
            words = 0,
            sessions = 1,
            now = now,
        )
    }
}
