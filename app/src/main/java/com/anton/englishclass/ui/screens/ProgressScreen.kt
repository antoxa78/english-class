package com.anton.englishclass.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.DashboardStats
import com.anton.englishclass.domain.LevelReadiness
import com.anton.englishclass.domain.RecentMistake
import com.anton.englishclass.domain.TopicAccuracy
import com.anton.englishclass.ui.components.AccuracyBar
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.ScoreBar
import com.anton.englishclass.ui.components.SettingsAction
import com.anton.englishclass.ui.components.StatTile
import com.anton.englishclass.ui.components.WeeklyActivityChart
import com.anton.englishclass.ui.viewmodels.ProgressViewModel

@Composable
fun ProgressScreen(
    onOpenSettings: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenGrammarTopic: (String) -> Unit,
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.progress_title),
                subtitle = stringResource(R.string.progress_subtitle),
                actions = { SettingsAction(onClick = onOpenSettings) },
            )
        },
    ) { padding ->
        val dashboard = state.dashboard
        if (state.isLoading || dashboard == null) {
            LoadingPanel(modifier = Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { LevelCard(dashboard) }

            if (dashboard.readiness.canAdvance && dashboard.currentLevel != com.anton.englishclass.domain.CefrLevel.B1) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.advance_ready_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = stringResource(R.string.advance_ready_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(Modifier.height(8.dp))
                            FilledTonalButton(onClick = viewModel::advanceToB1) {
                                Text(stringResource(R.string.confirm_advance))
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.stats_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            value = "${dashboard.lessonsCompleted}/${dashboard.totalLessons}",
                            label = stringResource(R.string.lessons_completed),
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.MenuBook,
                        )
                        StatTile(
                            value = "${dashboard.grammarTopicsMastered}/${dashboard.totalGrammarTopics}",
                            label = stringResource(R.string.grammar_mastered_stat),
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.Insights,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            value = "${dashboard.wordsLearned}/${dashboard.savedWords}",
                            label = stringResource(R.string.words_learned_stat),
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.Style,
                        )
                        StatTile(
                            value = "${dashboard.accuracyPercent}%",
                            label = stringResource(R.string.accuracy_label),
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.CheckCircle,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            value = "${dashboard.streak}",
                            label = stringResource(R.string.streak_label),
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            value = if (dashboard.listening.total == 0) "—" else
                                "${(dashboard.listening.accuracy * 100).toInt()}%",
                            label = stringResource(R.string.listening_label),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            value = "${dashboard.writingSessions}",
                            label = stringResource(R.string.writing_sessions_label),
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            value = "${dashboard.speakingSessions}",
                            label = stringResource(R.string.speaking_sessions_label),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.weekly_activity),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        WeeklyActivityChart(dashboard.weekly.days)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${stringResource(R.string.daily_goal_label)}: " +
                                stringResource(R.string.daily_goal_value, dashboard.dailyGoalMinutes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.weak_areas_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (dashboard.weakAreas.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Text(
                            text = stringResource(R.string.weak_areas_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(dashboard.weakAreas, key = { it.topicId }) { topic ->
                    WeakAreaCard(topic, onOpenGrammarTopic)
                }
            }

            dashboard.recommendedLessonId?.let { lessonId ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.next_lesson_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dashboard.recommendedLessonTitleRu.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(Modifier.height(8.dp))
                            FilledTonalButton(onClick = { onOpenLesson(lessonId) }) {
                                Text(stringResource(R.string.view_lesson))
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }

            if (dashboard.recentMistakes.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.recent_mistakes_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                items(dashboard.recentMistakes.take(3)) { mistake ->
                    RecentMistakeCard(mistake)
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = stringResource(R.string.level_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LevelCard(dashboard: DashboardStats) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = dashboard.currentLevel.label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Icon(
                    Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "B1",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { dashboard.readiness.percent / 100f },
                        modifier = Modifier.size(72.dp),
                        strokeWidth = 7.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Text(
                        text = "${dashboard.readiness.percent}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.readiness_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.readiness_explanation),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.readiness_breakdown),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            ReadinessBars(dashboard.readiness)
        }
    }
}

@Composable
private fun ReadinessBars(readiness: LevelReadiness) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScoreBar(stringResource(R.string.grammar_score), readiness.grammarScore)
        ScoreBar(stringResource(R.string.vocabulary_score), readiness.vocabularyScore)
        ScoreBar(stringResource(R.string.listening_score), readiness.listeningScore)
        ScoreBar(stringResource(R.string.writing_score), readiness.writingScore)
    }
}

@Composable
private fun WeakAreaCard(topic: TopicAccuracy, onOpenGrammarTopic: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = topic.titleRu,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.topic_accuracy, topic.correct, topic.total),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(4.dp))
            AccuracyBar("", topic.correct, topic.total)
            FilledTonalButton(
                onClick = { onOpenGrammarTopic(topic.topicId) },
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Text(stringResource(R.string.practice_grammar))
            }
        }
    }
}

@Composable
private fun RecentMistakeCard(mistake: RecentMistake) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = mistake.prompt,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${stringResource(R.string.your_answer)}: ${mistake.userAnswer}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = "${stringResource(R.string.correct_answer)}: ${mistake.correctAnswer}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            if (mistake.explanationRu.isNotBlank()) {
                Text(
                    text = mistake.explanationRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
