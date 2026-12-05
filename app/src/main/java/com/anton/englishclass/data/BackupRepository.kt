package com.anton.englishclass.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.DailyActivityEntity
import com.anton.englishclass.database.ExerciseAttemptEntity
import com.anton.englishclass.database.LessonProgressEntity
import com.anton.englishclass.database.PracticeSessionEntity
import com.anton.englishclass.database.SkillStatEntity
import com.anton.englishclass.database.UserVocabularyEntity
import com.anton.englishclass.domain.CefrLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class ImportSummary(
    val words: Int,
    val lessons: Int,
    val attempts: Int,
    val sessions: Int,
)

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val preferencesRepository: PreferencesRepository,
) {
    suspend fun exportTo(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = buildBackupJson()
            context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                output.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Не удалось открыть файл для записи")
        }
    }

    suspend fun importFrom(uri: Uri): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Не удалось прочитать файл")
            require(raw.length < 4_000_000) { "Файл резервной копии слишком большой" }
            restoreFromJson(raw)
        }
    }

    suspend fun resetProgress() = withContext(Dispatchers.IO) {
        database.withTransaction {
            database.userVocabularyDao().clear()
            database.progressDao().clearAttempts()
            database.progressDao().clearLessonProgress()
            database.progressDao().clearSkillStats()
            database.progressDao().clearDailyActivity()
            database.practiceDao().clear()
            database.tenseDao().clearAttempts()
            database.tenseDao().clearReviewStates()
        }
        preferencesRepository.setLevel(CefrLevel.A2_PLUS)
    }

    private suspend fun buildBackupJson(): String {
        val prefs = preferencesRepository.current()
        val userVocabulary = database.userVocabularyDao().getAll()
        val lessonProgress = database.progressDao().getAllLessonProgress()
        val attempts = database.progressDao().getAllAttempts()
        val daily = database.progressDao().getAllDailyActivity()
        val skills = database.progressDao().getSkillStats()
        val sessions = database.practiceDao().getAll()
        val tenseAttempts = database.tenseDao().getAllAttemptsForBackup()
        val tenseReviewStates = database.tenseDao().getAllReviewStatesForBackup()

        return JSONObject().apply {
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put(
                "preferences",
                JSONObject().apply {
                    put("language", prefs.language.code)
                    put("theme", prefs.themeMode.name)
                    put("level", prefs.currentLevel.name)
                    put("dailyGoalMinutes", prefs.dailyGoalMinutes)
                    put("ttsSpeed", prefs.ttsSpeed)
                },
            )
            put(
                "userVocabulary",
                JSONArray().apply {
                    userVocabulary.forEach { item ->
                        put(
                            JSONObject()
                                .put("vocabularyId", item.vocabularyId)
                                .put("savedAt", item.savedAt)
                                .put("dueAt", item.dueAt)
                                .put("intervalDays", item.intervalDays)
                                .put("easeFactor", item.easeFactor)
                                .put("repetitions", item.repetitions)
                                .put("lapses", item.lapses)
                                .put("lastReviewedAt", item.lastReviewedAt ?: JSONObject.NULL),
                        )
                    }
                },
            )
            put(
                "lessonProgress",
                JSONArray().apply {
                    lessonProgress.forEach { item ->
                        put(
                            JSONObject()
                                .put("lessonId", item.lessonId)
                                .put("completedAt", item.completedAt ?: JSONObject.NULL)
                                .put("exercisesCorrect", item.exercisesCorrect)
                                .put("exercisesTotal", item.exercisesTotal)
                                .put("challengeText", item.challengeText ?: JSONObject.NULL)
                                .put("challengeDone", item.challengeDone)
                                .put("lastOpenedAt", item.lastOpenedAt)
                                .put("thinkingJson", item.thinkingJson),
                        )
                    }
                },
            )
            put(
                "attempts",
                JSONArray().apply {
                    attempts.forEach { item ->
                        put(
                            JSONObject()
                                .put("exerciseId", item.exerciseId)
                                .put("lessonId", item.lessonId ?: JSONObject.NULL)
                                .put("grammarTopicId", item.grammarTopicId ?: JSONObject.NULL)
                                .put("isCorrect", item.isCorrect)
                                .put("userAnswer", item.userAnswer)
                                .put("correctAnswer", item.correctAnswer)
                                .put("createdAt", item.createdAt),
                        )
                    }
                },
            )
            put(
                "dailyActivity",
                JSONArray().apply {
                    daily.forEach { item ->
                        put(
                            JSONObject()
                                .put("date", item.date)
                                .put("exercises", item.exercises)
                                .put("lessonsCompleted", item.lessonsCompleted)
                                .put("wordsReviewed", item.wordsReviewed)
                                .put("practiceSessions", item.practiceSessions)
                                .put("lastUpdatedAt", item.lastUpdatedAt),
                        )
                    }
                },
            )
            put(
                "skillStats",
                JSONArray().apply {
                    skills.forEach { item ->
                        put(
                            JSONObject()
                                .put("skillKey", item.skillKey)
                                .put("correct", item.correct)
                                .put("total", item.total)
                                .put("lastPracticedAt", item.lastPracticedAt),
                        )
                    }
                },
            )
            put(
                "practiceSessions",
                JSONArray().apply {
                    sessions.forEach { item ->
                        put(
                            JSONObject()
                                .put("type", item.type)
                                .put("title", item.title)
                                .put("userText", item.userText)
                                .put("correctedText", item.correctedText ?: JSONObject.NULL)
                                .put("explanationRu", item.explanationRu ?: JSONObject.NULL)
                                .put("naturalVersion", item.naturalVersion ?: JSONObject.NULL)
                                .put("grammarTopic", item.grammarTopic ?: JSONObject.NULL)
                                .put("aiUsed", item.aiUsed)
                                .put("createdAt", item.createdAt),
                        )
                    }
                },
            )
            put(
                "tenseAttempts",
                JSONArray().apply {
                    tenseAttempts.forEach { item ->
                        put(
                            JSONObject()
                                .put("exerciseId", item.exerciseId)
                                .put("moduleId", item.moduleId)
                                .put("exerciseType", item.exerciseType)
                                .put("isCorrect", item.isCorrect)
                                .put("isOpenEnded", item.isOpenEnded)
                                .put("userAnswer", item.userAnswer)
                                .put("correctAnswer", item.correctAnswer)
                                .put("mistakeType", item.mistakeType ?: JSONObject.NULL)
                                .put("createdAt", item.createdAt),
                        )
                    }
                },
            )
            put(
                "tenseReviewStates",
                JSONArray().apply {
                    tenseReviewStates.forEach { item ->
                        put(
                            JSONObject()
                                .put("moduleId", item.moduleId)
                                .put("stage", item.stage)
                                .put("dueAt", item.dueAt)
                                .put("lastReviewedAt", item.lastReviewedAt ?: JSONObject.NULL)
                                .put("successes", item.successes)
                                .put("lapses", item.lapses),
                        )
                    }
                },
            )
        }.toString(2)
    }

    private suspend fun restoreFromJson(raw: String): ImportSummary {
        val root = JSONObject(raw)
        require(root.optInt("schemaVersion", -1) == 1) {
            "Неподдерживаемая версия резервной копии"
        }
        val vocabularyArray = root.optJSONArray("userVocabulary") ?: JSONArray()
        val progressArray = root.optJSONArray("lessonProgress") ?: JSONArray()
        val attemptsArray = root.optJSONArray("attempts") ?: JSONArray()
        val dailyArray = root.optJSONArray("dailyActivity") ?: JSONArray()
        val skillsArray = root.optJSONArray("skillStats") ?: JSONArray()
        val sessionsArray = root.optJSONArray("practiceSessions") ?: JSONArray()
        val tenseAttemptsArray = root.optJSONArray("tenseAttempts") ?: JSONArray()
        val tenseReviewsArray = root.optJSONArray("tenseReviewStates") ?: JSONArray()

        val vocabulary = (0 until vocabularyArray.length()).mapNotNull { index ->
            vocabularyArray.optJSONObject(index)?.let { obj ->
                UserVocabularyEntity(
                    vocabularyId = obj.optString("vocabularyId"),
                    savedAt = obj.optLong("savedAt"),
                    dueAt = obj.optLong("dueAt"),
                    intervalDays = obj.optInt("intervalDays"),
                    easeFactor = obj.optDouble("easeFactor", 2.5),
                    repetitions = obj.optInt("repetitions"),
                    lapses = obj.optInt("lapses"),
                    lastReviewedAt = obj.optLongOrNull("lastReviewedAt"),
                )
            }
        }.filter { it.vocabularyId.isNotBlank() }

        val progress = (0 until progressArray.length()).mapNotNull { index ->
            progressArray.optJSONObject(index)?.let { obj ->
                LessonProgressEntity(
                    lessonId = obj.optString("lessonId"),
                    completedAt = obj.optLongOrNull("completedAt"),
                    exercisesCorrect = obj.optInt("exercisesCorrect"),
                    exercisesTotal = obj.optInt("exercisesTotal"),
                    challengeText = obj.optStringOrNull("challengeText"),
                    challengeDone = obj.optBoolean("challengeDone"),
                    lastOpenedAt = obj.optLong("lastOpenedAt"),
                    thinkingJson = obj.optString("thinkingJson").ifBlank { "[]" },
                )
            }
        }.filter { it.lessonId.isNotBlank() }

        val attempts = (0 until attemptsArray.length()).mapNotNull { index ->
            attemptsArray.optJSONObject(index)?.let { obj ->
                ExerciseAttemptEntity(
                    exerciseId = obj.optString("exerciseId"),
                    lessonId = obj.optStringOrNull("lessonId"),
                    grammarTopicId = obj.optStringOrNull("grammarTopicId"),
                    isCorrect = obj.optBoolean("isCorrect"),
                    userAnswer = obj.optString("userAnswer"),
                    correctAnswer = obj.optString("correctAnswer"),
                    createdAt = obj.optLong("createdAt"),
                )
            }
        }.filter { it.exerciseId.isNotBlank() }

        val daily = (0 until dailyArray.length()).mapNotNull { index ->
            dailyArray.optJSONObject(index)?.let { obj ->
                DailyActivityEntity(
                    date = obj.optString("date"),
                    exercises = obj.optInt("exercises"),
                    lessonsCompleted = obj.optInt("lessonsCompleted"),
                    wordsReviewed = obj.optInt("wordsReviewed"),
                    practiceSessions = obj.optInt("practiceSessions"),
                    lastUpdatedAt = obj.optLong("lastUpdatedAt"),
                )
            }
        }.filter { it.date.isNotBlank() }

        val skills = (0 until skillsArray.length()).mapNotNull { index ->
            skillsArray.optJSONObject(index)?.let { obj ->
                SkillStatEntity(
                    skillKey = obj.optString("skillKey"),
                    correct = obj.optInt("correct"),
                    total = obj.optInt("total"),
                    lastPracticedAt = obj.optLong("lastPracticedAt"),
                )
            }
        }.filter { it.skillKey.isNotBlank() }

        val sessions = (0 until sessionsArray.length()).mapNotNull { index ->
            sessionsArray.optJSONObject(index)?.let { obj ->
                PracticeSessionEntity(
                    type = obj.optString("type"),
                    title = obj.optString("title"),
                    userText = obj.optString("userText"),
                    correctedText = obj.optStringOrNull("correctedText"),
                    explanationRu = obj.optStringOrNull("explanationRu"),
                    naturalVersion = obj.optStringOrNull("naturalVersion"),
                    grammarTopic = obj.optStringOrNull("grammarTopic"),
                    aiUsed = obj.optBoolean("aiUsed"),
                    createdAt = obj.optLong("createdAt"),
                )
            }
        }.filter { it.type.isNotBlank() }

        val tenseAttempts = (0 until tenseAttemptsArray.length()).mapNotNull { index ->
            tenseAttemptsArray.optJSONObject(index)?.let { obj ->
                com.anton.englishclass.database.TenseAttemptEntity(
                    exerciseId = obj.optString("exerciseId"),
                    moduleId = obj.optString("moduleId"),
                    exerciseType = obj.optString("exerciseType"),
                    isCorrect = obj.optBoolean("isCorrect"),
                    isOpenEnded = obj.optBoolean("isOpenEnded"),
                    userAnswer = obj.optString("userAnswer"),
                    correctAnswer = obj.optString("correctAnswer"),
                    mistakeType = obj.optStringOrNull("mistakeType"),
                    createdAt = obj.optLong("createdAt"),
                )
            }
        }.filter { it.exerciseId.isNotBlank() && it.moduleId.isNotBlank() }

        val tenseReviews = (0 until tenseReviewsArray.length()).mapNotNull { index ->
            tenseReviewsArray.optJSONObject(index)?.let { obj ->
                com.anton.englishclass.database.TenseReviewStateEntity(
                    moduleId = obj.optString("moduleId"),
                    stage = obj.optInt("stage"),
                    dueAt = obj.optLong("dueAt"),
                    lastReviewedAt = obj.optLongOrNull("lastReviewedAt"),
                    successes = obj.optInt("successes"),
                    lapses = obj.optInt("lapses"),
                )
            }
        }.filter { it.moduleId.isNotBlank() }

        val hasTenseProgress = root.has("tenseAttempts") || root.has("tenseReviewStates")

        database.withTransaction {
            database.userVocabularyDao().clear()
            database.progressDao().clearAttempts()
            database.progressDao().clearLessonProgress()
            database.progressDao().clearSkillStats()
            database.progressDao().clearDailyActivity()
            database.practiceDao().clear()
            if (hasTenseProgress) {
                database.tenseDao().clearAttempts()
                database.tenseDao().clearReviewStates()
            }

            database.userVocabularyDao().insertAll(vocabulary)
            database.progressDao().insertLessonProgressAll(progress)
            database.progressDao().insertAttempts(attempts)
            database.progressDao().insertDailyActivity(daily)
            database.progressDao().insertSkillStats(skills)
            database.practiceDao().insertAll(sessions)
            if (hasTenseProgress) {
                database.tenseDao().insertAttemptsForBackup(tenseAttempts)
                database.tenseDao().insertReviewStatesForBackup(tenseReviews)
            }
        }

        root.optJSONObject("preferences")?.let { prefs ->
            prefs.optString("language").takeIf { it.isNotBlank() }?.let {
                preferencesRepository.setLanguage(AppLanguage.fromCode(it))
            }
            prefs.optString("theme").takeIf { it.isNotBlank() }?.let { value ->
                runCatching { ThemeMode.valueOf(value) }.getOrNull()
                    ?.let { preferencesRepository.setTheme(it) }
            }
            prefs.optString("level").takeIf { it.isNotBlank() }?.let {
                preferencesRepository.setLevel(CefrLevel.fromKey(it))
            }
            if (prefs.has("dailyGoalMinutes")) {
                preferencesRepository.setDailyGoal(prefs.optInt("dailyGoalMinutes"))
            }
            if (prefs.has("ttsSpeed")) {
                preferencesRepository.setTtsSpeed(prefs.optDouble("ttsSpeed", 0.9).toFloat())
            }
        }

        return ImportSummary(
            words = vocabulary.size,
            lessons = progress.size,
            attempts = attempts.size,
            sessions = sessions.size,
        )
    }
}

private fun JSONObject.optLongOrNull(key: String): Long? =
    if (has(key) && !isNull(key)) optLong(key) else null

private fun JSONObject.optStringOrNull(key: String): String? =
    if (has(key) && !isNull(key)) optString(key).takeIf { it.isNotBlank() } else null
