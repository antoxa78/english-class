package com.anton.englishclass.data

import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.toDomain
import com.anton.englishclass.database.RecentMistakeRow
import com.anton.englishclass.database.SkillStatEntity
import com.anton.englishclass.database.TopicAccuracyRow
import com.anton.englishclass.domain.DashboardStats
import com.anton.englishclass.domain.DayActivity
import com.anton.englishclass.domain.LevelEstimator
import com.anton.englishclass.domain.RecentMistake
import com.anton.englishclass.domain.SkillAccuracy
import com.anton.englishclass.domain.TopicAccuracy
import com.anton.englishclass.domain.WeeklySummary
import com.anton.englishclass.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepository @Inject constructor(
    database: AppDatabase,
    private val preferencesRepository: PreferencesRepository,
) {
    private val lessonDao = database.lessonDao()
    private val grammarDao = database.grammarTopicDao()
    private val progressDao = database.progressDao()
    private val vocabularyDao = database.userVocabularyDao()
    private val practiceDao = database.practiceDao()

    fun observeDashboard(): Flow<DashboardStats> {
        val now = System.currentTimeMillis()
        val weekStart = TimeUtils.dateKey(LocalDate.now().minusDays(6))

        data class LessonsBlock(
            val rows: List<com.anton.englishclass.database.LessonWithProgressRow>,
            val completed: Int,
            val total: Int,
        )

        data class VocabularyBlock(
            val saved: Int,
            val learned: Int,
            val due: Int,
            val strong: Int,
        )

        data class TopicsBlock(
            val accuracy: List<TopicAccuracyRow>,
            val mastered: Int,
            val total: Int,
            val recentMistakes: List<RecentMistakeRow>,
        )

        data class ActivityBlock(
            val daily: List<com.anton.englishclass.database.DailyActivityEntity>,
            val activeDates: List<String>,
            val skills: List<SkillStatEntity>,
            val writingSessions: Int,
            val speakingSessions: Int,
        )

        val lessonsFlow = combine(
            lessonDao.observeLessonsWithProgressBySource(LearningRepository.SOURCE_CURATED),
            lessonDao.observeCompletedCountBySource(LearningRepository.SOURCE_CURATED),
            lessonDao.observeTotalCountBySource(LearningRepository.SOURCE_CURATED),
        ) { rows, completed, total -> LessonsBlock(rows, completed, total) }

        val vocabularyFlow = combine(
            vocabularyDao.observeSavedCount(),
            vocabularyDao.observeLearnedCount(),
            vocabularyDao.observeDueCount(now),
            vocabularyDao.observeStrongCount(),
        ) { saved, learned, due, strong -> VocabularyBlock(saved, learned, due, strong) }

        val baseFlow = combine(
            lessonsFlow,
            vocabularyFlow,
            progressDao.observeAttemptTotals(),
        ) { lessons, vocabulary, attempts -> Triple(lessons, vocabulary, attempts) }

        val topicsFlow = combine(
            progressDao.observeTopicAccuracy(),
            progressDao.observeMasteredTopicCount(),
            grammarDao.observeAll(),
            progressDao.observeRecentMistakes(),
        ) { accuracy, mastered, grammarTopics, mistakes ->
            TopicsBlock(accuracy, mastered, grammarTopics.size, mistakes)
        }

        val activityFlow = combine(
            progressDao.observeActivitySince(weekStart),
            progressDao.observeActiveDates(),
            progressDao.observeSkillStats(),
            practiceDao.observeCountByType(com.anton.englishclass.domain.PracticeType.WRITING.name),
            practiceDao.observeCountByType(com.anton.englishclass.domain.PracticeType.SPEAKING.name),
        ) { daily, activeDates, skills, writingSessions, speakingSessions ->
            ActivityBlock(daily, activeDates, skills, writingSessions, speakingSessions)
        }

        return combine(
            baseFlow,
            topicsFlow,
            activityFlow,
            preferencesRepository.preferences,
        ) { base, topics, activity, prefs ->
            val (lessons, vocabulary, attempts) = base
            val week = buildWeeklySummary(activity.daily)
            val streak = calculateStreak(activity.activeDates)
            val weakAreas = topics.accuracy
                .filter { it.total >= 2 && it.correct.toDouble() / it.total < 0.8 }
                .map { TopicAccuracy(it.topicId, it.titleRu, it.correct, it.total) }
                .take(4)
            val listening = activity.skills.firstOrNull { it.skillKey == "listening" }
            val readiness = LevelEstimator.calculate(
                LevelEstimator.Signals(
                    grammarCorrect = attempts.correct,
                    grammarTotal = attempts.total,
                    strongWords = vocabulary.strong,
                    listeningCorrect = listening?.correct ?: 0,
                    listeningTotal = listening?.total ?: 0,
                    writingSessions = activity.writingSessions,
                ),
            )
            val recommended = lessons.rows
                .sortedBy { it.lesson.orderIndex }
                .firstOrNull { it.completedAt == null }
            DashboardStats(
                currentLevel = prefs.currentLevel,
                lessonsCompleted = lessons.completed,
                totalLessons = lessons.total,
                wordsLearned = vocabulary.learned,
                savedWords = vocabulary.saved,
                dueWords = vocabulary.due,
                grammarTopicsMastered = topics.mastered,
                totalGrammarTopics = topics.total,
                totalExercises = attempts.total,
                correctExercises = attempts.correct,
                streak = streak,
                weekly = week,
                weakAreas = weakAreas,
                recentMistakes = topics.recentMistakes.mapNotNull { row ->
                    val prompt = row.prompt ?: return@mapNotNull null
                    RecentMistake(
                        prompt = prompt,
                        userAnswer = row.userAnswer,
                        correctAnswer = row.correctAnswer,
                        explanationRu = row.explanationRu.orEmpty(),
                        topicTitle = row.topicTitle,
                        createdAt = row.createdAt,
                    )
                },
                readiness = readiness,
                listening = SkillAccuracy(listening?.correct ?: 0, listening?.total ?: 0),
                writingSessions = activity.writingSessions,
                speakingSessions = activity.speakingSessions,
                dailyGoalMinutes = prefs.dailyGoalMinutes,
                recommendedLessonId = recommended?.lesson?.id,
                recommendedLessonTitleRu = recommended?.lesson?.titleRu,
            )
        }
    }

    fun observeTopicAccuracy(): Flow<List<TopicAccuracy>> =
        progressDao.observeTopicAccuracy().map { rows ->
            rows.map { TopicAccuracy(it.topicId, it.titleRu, it.correct, it.total) }
        }

    private fun buildWeeklySummary(daily: List<com.anton.englishclass.database.DailyActivityEntity>): WeeklySummary {
        val byDate = daily.associateBy { it.date }
        val days = TimeUtils.lastNDates(7).map { date ->
            val row = byDate[TimeUtils.dateKey(date)]
            val count = row?.let {
                it.exercises + it.lessonsCompleted + it.wordsReviewed + it.practiceSessions
            } ?: 0
            DayActivity(
                isoDate = TimeUtils.dateKey(date),
                dayOfWeek = date.dayOfWeek.value,
                count = count,
            )
        }
        return WeeklySummary(
            days = days,
            activeDays = days.count { it.count > 0 },
            totalActivities = days.sumOf { it.count },
        )
    }

    private fun calculateStreak(activeDateKeys: List<String>): Int {
        if (activeDateKeys.isEmpty()) return 0
        val active = activeDateKeys.toSet()
        val today = LocalDate.now()
        var cursor = if (TimeUtils.dateKey(today) in active) today else today.minusDays(1)
        if (TimeUtils.dateKey(cursor) !in active) return 0
        var streak = 0
        while (TimeUtils.dateKey(cursor) in active && streak < 400) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
