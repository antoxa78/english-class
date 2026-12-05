package com.anton.englishclass.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.CefrLevel
import com.anton.englishclass.domain.Expression
import com.anton.englishclass.domain.GrammarCategory
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.LessonWithProgress
import com.anton.englishclass.domain.TopicAccuracy
import com.anton.englishclass.ui.components.AccuracyBar
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SettingsAction
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.AiLessonsUiState
import com.anton.englishclass.ui.viewmodels.AiLessonsViewModel
import com.anton.englishclass.ui.viewmodels.LessonsUiState
import com.anton.englishclass.ui.viewmodels.LessonsViewModel

@Composable
fun LessonsScreen(
    onOpenLesson: (String) -> Unit,
    onOpenGrammarTopic: (String) -> Unit,
    onOpenExpression: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: LessonsViewModel = hiltViewModel(),
    aiViewModel: AiLessonsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.lessons_title),
                subtitle = stringResource(R.string.lessons_subtitle),
                actions = { SettingsAction(onClick = onOpenSettings) },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    text = { Text(stringResource(R.string.tab_lessons)) },
                )
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = { Text(stringResource(R.string.tab_grammar)) },
                )
                Tab(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    text = { Text(stringResource(R.string.tab_expressions)) },
                )
                Tab(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    text = { Text(stringResource(R.string.tab_ai_lessons)) },
                )
            }
            when {
                state.isLoading && tab != 3 -> LoadingPanel()
                tab == 0 -> DailyLessonsTab(state, onOpenLesson)
                tab == 1 -> GrammarTab(state, onOpenGrammarTopic)
                tab == 2 -> ExpressionsTab(state, onOpenExpression)
                else -> AiLessonsTab(
                    state = aiState,
                    onOpenLesson = onOpenLesson,
                    onOpenAiSettings = onOpenAiSettings,
                    onSelectTopic = aiViewModel::selectTopic,
                    onGenerate = aiViewModel::generate,
                    onClearError = aiViewModel::clearError,
                )
            }
        }
    }
}

@Composable
private fun DailyLessonsTab(
    state: LessonsUiState,
    onOpenLesson: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.lessons_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(state.lessons, key = { it.lesson.id }) { lesson ->
            LessonListCard(lesson, onOpenLesson)
        }
    }
}

@Composable
private fun LessonListCard(lesson: LessonWithProgress, onOpenLesson: (String) -> Unit) {
    val item = lesson.lesson
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpenLesson(item.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (lesson.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.lesson_number, item.dayNumber),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    LevelChip(level = item.level)
                    if (lesson.isCompleted) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.completed),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.titleRu,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.summaryRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.duration_minutes, item.estimatedMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GrammarTab(
    state: LessonsUiState,
    onOpenGrammarTopic: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.grammar_course_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        GrammarCategory.entries.forEach { category ->
            val topics = state.grammarTopics.filter { it.category == category }
            if (topics.isNotEmpty()) {
                item(key = category.key) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                    ) {
                        Icon(
                            Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = categoryLabel(category),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                items(topics, key = { it.id }) { topic ->
                    GrammarTopicCard(
                        topic = topic,
                        accuracy = state.topicAccuracy[topic.id],
                        onClick = { onOpenGrammarTopic(topic.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GrammarTopicCard(
    topic: GrammarTopic,
    accuracy: TopicAccuracy?,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = topic.titleRu,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                LevelChip(level = topic.level)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = topic.titleEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = topic.summaryRu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            if (accuracy != null && accuracy.total > 0) {
                AccuracyBar(
                    title = if (accuracy.accuracy >= 0.8) {
                        stringResource(R.string.topic_mastered)
                    } else {
                        stringResource(R.string.topic_learning)
                    },
                    correct = accuracy.correct,
                    total = accuracy.total,
                )
            } else {
                Text(
                    text = stringResource(R.string.not_started),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExpressionsTab(
    state: LessonsUiState,
    onOpenExpression: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.expressions_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(state.expressions, key = { it.id }) { expression ->
            ExpressionCardRow(expression, onOpenExpression)
        }
    }
}

@Composable
fun ExpressionCardRow(expression: Expression, onOpenExpression: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpenExpression(expression.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Style,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = expression.expression,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    LevelChip(level = expression.level)
                }
                Text(
                    text = expression.meaningRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.expression_learn_more),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AiLessonsTab(
    state: AiLessonsUiState,
    onOpenLesson: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSelectTopic: (String?) -> Unit,
    onGenerate: () -> Unit,
    onClearError: () -> Unit,
) {
    if (state.isLoading) {
        LoadingPanel()
        return
    }
    var topicMenuExpanded by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.SmartToy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.ai_lesson_studio_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.ai_lesson_studio_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (!state.aiReady) {
                        Text(
                            text = stringResource(R.string.ai_lesson_requires),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(Modifier.height(8.dp))
                        FilledTonalButton(onClick = onOpenAiSettings) {
                            Text(stringResource(R.string.configure_ai))
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.ai_lesson_topic),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box {
                            OutlinedButton(onClick = { topicMenuExpanded = true }) {
                                Text(
                                    text = state.effectiveTopic?.titleRu
                                        ?: stringResource(R.string.ai_lesson_topic_pick),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            DropdownMenu(
                                expanded = topicMenuExpanded,
                                onDismissRequest = { topicMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 420.dp),
                            ) {
                                state.grammarTopics.forEach { topic ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${topic.titleRu} · ${topic.level.label}")
                                        },
                                        onClick = {
                                            onSelectTopic(topic.id)
                                            topicMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                        if (state.usesWeakAreaFocus) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.ai_lesson_weak_focus),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.ai_lesson_generation_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onGenerate,
                            enabled = state.canGenerate,
                        ) {
                            if (state.generating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.ai_lesson_generating))
                            } else {
                                Icon(
                                    Icons.Rounded.SmartToy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.ai_lesson_generate))
                            }
                        }
                        if (state.error != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(
                                        text = stringResource(
                                            R.string.ai_lesson_error,
                                            state.error,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                    Text(
                                        text = stringResource(R.string.retry),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .clickable {
                                                onClearError()
                                                onGenerate()
                                            },
                                    )
                                }
                            }
                        }
                        if (state.generatedLessonId != null) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(
                                        text = stringResource(R.string.ai_lesson_generated),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        text = stringResource(R.string.ai_lesson_open),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .clickable {
                                                onOpenLesson(state.generatedLessonId)
                                            },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.ai_lessons_generated_title) +
                    " · " + stringResource(R.string.ai_lesson_count, state.lessons.size),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (state.lessons.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.ai_lesson_no_lessons),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.lessons, key = { it.lesson.id }) { lesson ->
                AiLessonCard(lesson = lesson, onOpenLesson = onOpenLesson)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun AiLessonCard(lesson: LessonWithProgress, onOpenLesson: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpenLesson(lesson.lesson.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.SmartToy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lesson.lesson.titleRu,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    TagChip(
                        text = stringResource(R.string.ai_lesson_badge),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    if (lesson.isCompleted) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.completed),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = lesson.lesson.summaryRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.duration_minutes,
                        lesson.lesson.estimatedMinutes,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun categoryLabel(category: GrammarCategory): String = when (category) {
    GrammarCategory.TENSES -> stringResource(R.string.category_tenses)
    GrammarCategory.FOUNDATIONS -> stringResource(R.string.category_foundations)
    GrammarCategory.MODALS_CONDITIONALS -> stringResource(R.string.category_modals)
    GrammarCategory.SENTENCE_SKILLS -> stringResource(R.string.category_sentence)
}
