package com.anton.englishclass.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.ChallengeType
import com.anton.englishclass.domain.LessonSource
import com.anton.englishclass.ui.components.AnswerKeyList
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.ExampleLine
import com.anton.englishclass.ui.components.ExerciseCard
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SectionTitle
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.LessonDetailUiState
import com.anton.englishclass.ui.viewmodels.LessonDetailViewModel

@Composable
fun LessonDetailScreen(
    onBack: () -> Unit,
    onOpenGrammarTopic: (String) -> Unit,
    onBackToLessons: () -> Unit,
    viewModel: LessonDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.actionError) {
        state.actionError?.let {
            snackbar.showSnackbar(it)
            viewModel.dismissActionError()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = state.lesson?.titleRu ?: stringResource(R.string.lessons_title),
                onBack = onBack,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.isLoading -> LoadingPanel(modifier = Modifier.padding(padding))
            state.lesson == null -> Text(
                text = state.error ?: stringResource(R.string.error_loading),
                modifier = Modifier.padding(padding).padding(24.dp),
                color = MaterialTheme.colorScheme.error,
            )
            else -> LessonContent(
                state = state,
                modifier = Modifier.padding(padding),
                onSelectOption = viewModel::selectOption,
                onTextChange = viewModel::updateTextAnswer,
                onCheck = viewModel::checkExercise,
                onOpenGrammarTopic = onOpenGrammarTopic,
                onToggleAnswerKey = viewModel::toggleAnswerKey,
                onChallengeTextChange = viewModel::updateChallengeText,
                onToggleSpoken = viewModel::toggleSpokenChallenge,
                onThinkingChange = viewModel::updateThinkingResponse,
                onFinish = viewModel::finishLesson,
                onBackToLessons = onBackToLessons,
            )
        }
    }
}

@Composable
private fun LessonContent(
    state: LessonDetailUiState,
    modifier: Modifier = Modifier,
    onSelectOption: (String, Int) -> Unit,
    onTextChange: (String, String) -> Unit,
    onCheck: (String) -> Unit,
    onOpenGrammarTopic: (String) -> Unit,
    onToggleAnswerKey: () -> Unit,
    onChallengeTextChange: (String) -> Unit,
    onToggleSpoken: () -> Unit,
    onThinkingChange: (String, String) -> Unit,
    onFinish: () -> Unit,
    onBackToLessons: () -> Unit,
) {
    val lesson = state.lesson ?: return
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (lesson.source == LessonSource.AI) {
                    stringResource(R.string.ai_lesson_label)
                } else {
                    stringResource(R.string.lesson_number, lesson.dayNumber)
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(8.dp))
            LevelChip(lesson.level)
            if (lesson.source == LessonSource.AI) {
                Spacer(Modifier.width(6.dp))
                TagChip(
                    text = stringResource(R.string.ai_lesson_badge),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.duration_minutes, lesson.estimatedMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(text = lesson.titleRu, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = lesson.titleEn,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = lesson.summaryRu,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (state.completed) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.completed),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        if (state.exercises.isNotEmpty()) {
                            Text(
                                text = stringResource(
                                    R.string.score_value,
                                    state.correctCount,
                                    state.exercises.size,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Book,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.lesson_grammar_focus),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.grammarTopic?.titleRu.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lesson.explanationRu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                if (state.grammarTopic != null) {
                    TextButton(onClick = { onOpenGrammarTopic(state.grammarTopic.id) }) {
                        Text(
                            text = stringResource(R.string.open_grammar_topic),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.key_expressions))
        lesson.expressions.forEach { expression ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(text = expression.en, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = expression.ru,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    SpeakerButton(expression.en)
                }
            }
        }

        SectionTitle(stringResource(R.string.examples_title))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                lesson.examples.forEach { example ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            ExampleLine(example.en, example.ru, example.labelRu)
                        }
                        SpeakerButton(example.en)
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.guided_practice_title))
        val baseCount = (state.exercises.size - state.extraExerciseCount).coerceAtLeast(0)
        val baseExercises = if (state.extraExerciseCount > 0) {
            state.exercises.take(baseCount)
        } else {
            state.exercises
        }
        baseExercises.forEach { exercise ->
            ExerciseCard(
                state = exercise,
                showAnswerKey = state.showAnswerKey,
                onSelectOption = { onSelectOption(exercise.exercise.id, it) },
                onTextChange = { onTextChange(exercise.exercise.id, it) },
                onCheck = { onCheck(exercise.exercise.id) },
            )
        }
        if (state.extraExerciseCount > 0) {
            SectionTitle(stringResource(R.string.extra_practice_title))
            Text(
                text = stringResource(R.string.extra_practice_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.exercises.drop(baseCount).forEach { exercise ->
                ExerciseCard(
                    state = exercise,
                    showAnswerKey = state.showAnswerKey,
                    onSelectOption = { onSelectOption(exercise.exercise.id, it) },
                    onTextChange = { onTextChange(exercise.exercise.id, it) },
                    onCheck = { onCheck(exercise.exercise.id) },
                )
            }
        }
        if (state.exercises.isNotEmpty()) {
            TextButton(onClick = onToggleAnswerKey) {
                Text(
                    if (state.showAnswerKey) stringResource(R.string.hide_answers)
                    else stringResource(R.string.show_answers),
                )
            }
            if (state.showAnswerKey) {
                AnswerKeyList(state.exercises)
            }
        }

        SelfThinkingSection(
            state = state,
            lessonTitleEn = lesson.titleEn,
            onResponseChange = onThinkingChange,
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            ),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (lesson.challengeType == ChallengeType.SPEAKING) Icons.Rounded.RecordVoiceOver
                        else Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (lesson.challengeType == ChallengeType.SPEAKING) {
                            stringResource(R.string.challenge_speaking)
                        } else {
                            stringResource(R.string.challenge_writing)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lesson.challengePromptEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    SpeakerButton(lesson.challengePromptEn)
                }
                Text(
                    text = lesson.challengePromptRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = lesson.challengeHintRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (lesson.challengeType == ChallengeType.WRITING) {
                    OutlinedTextField(
                        value = state.challengeText,
                        onValueChange = onChallengeTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        enabled = !state.completed,
                        placeholder = { Text(stringResource(R.string.writing_placeholder)) },
                    )
                } else {
                    FilledTonalButton(onClick = onToggleSpoken) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (state.challengeDone) stringResource(R.string.spoken_done)
                            else stringResource(R.string.mark_spoken),
                        )
                    }
                }
            }
        }

        if (!state.completed) {
            if (!state.canFinish) {
                Text(
                    text = when {
                        !state.allExercisesChecked -> stringResource(R.string.finish_requires)
                        !state.thinkingComplete -> stringResource(R.string.self_thinking_required)
                        else -> stringResource(R.string.finish_requires_challenge)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onFinish,
                enabled = state.canFinish,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.finish_lesson))
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.lesson_complete),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.lesson_complete_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = onBackToLessons) {
                        Text(stringResource(R.string.back_to_lessons))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SelfThinkingSection(
    state: LessonDetailUiState,
    lessonTitleEn: String,
    onResponseChange: (String, String) -> Unit,
) {
    val grammarTitle = state.grammarTopic?.titleEn ?: lessonTitleEn
    val prompts = listOf(
        Triple(
            "think_1",
            stringResource(R.string.self_thinking_prompt_1, grammarTitle),
            stringResource(R.string.self_thinking_hint_1),
        ),
        Triple(
            "think_2",
            stringResource(R.string.self_thinking_prompt_2, grammarTitle),
            stringResource(R.string.self_thinking_hint_2),
        ),
    )
    SectionTitle(stringResource(R.string.self_thinking_title))
    Text(
        text = stringResource(R.string.self_thinking_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    prompts.forEach { (promptId, prompt, hint) ->
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(text = prompt, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.thinkingResponses[promptId].orEmpty(),
                    onValueChange = { onResponseChange(promptId, it) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.completed,
                    minLines = 3,
                    maxLines = 5,
                    placeholder = { Text(stringResource(R.string.self_thinking_placeholder)) },
                )
            }
        }
    }
}
