package com.anton.englishclass.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.tense.TenseKind
import com.anton.englishclass.domain.tense.TenseModule
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.ExampleLine
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SectionTitle
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TenseComparisonCard
import com.anton.englishclass.ui.components.TenseExerciseCard
import com.anton.englishclass.ui.components.TenseTimelineView
import com.anton.englishclass.ui.viewmodels.TenseExerciseUiState
import com.anton.englishclass.ui.viewmodels.TenseLessonUiState
import com.anton.englishclass.ui.viewmodels.TenseLessonViewModel

@Composable
fun TenseLessonScreen(
    onBack: () -> Unit,
    viewModel: TenseLessonViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = state.detail?.module?.titleRu ?: stringResource(R.string.tenses_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        val detail = state.detail
        when {
            state.isLoading -> LoadingPanel(modifier = Modifier.padding(padding))
            detail == null -> Text(
                text = state.error ?: stringResource(R.string.tense_loading_error),
                modifier = Modifier.padding(padding).padding(24.dp),
                color = MaterialTheme.colorScheme.error,
            )
            else -> TenseLessonContent(
                state = state,
                module = detail.module,
                modifier = Modifier.padding(padding),
                onSelectOption = viewModel::selectOption,
                onTextChange = viewModel::updateText,
                onToggleWord = viewModel::toggleWord,
                onCheck = viewModel::checkExercise,
                onPracticeSimilar = viewModel::practiceSimilar,
                onFinish = viewModel::finishLesson,
                onRepeat = viewModel::load,
                onBack = onBack,
            )
        }
    }

    state.similarExercise?.let { similar ->
        AlertDialog(
            onDismissRequest = viewModel::dismissSimilar,
            title = { Text(stringResource(R.string.tense_similar_exercise_title)) },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    TenseExerciseCard(
                        state = similar,
                        onSelectOption = viewModel::selectSimilarOption,
                        onTextChange = viewModel::updateSimilarText,
                        onToggleWord = viewModel::toggleSimilarWord,
                        onCheck = viewModel::checkSimilar,
                        onPracticeSimilar = {},
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissSimilar) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}

@Composable
private fun TenseLessonContent(
    state: TenseLessonUiState,
    module: TenseModule,
    modifier: Modifier = Modifier,
    onSelectOption: (String, Int) -> Unit,
    onTextChange: (String, String) -> Unit,
    onToggleWord: (String, Int) -> Unit,
    onCheck: (String) -> Unit,
    onPracticeSimilar: (String) -> Unit,
    onFinish: () -> Unit,
    onRepeat: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = tenseLevelLabel(module.level),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (module.kind == TenseKind.COMPARISON) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.tense_kind_comparison),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = stringResource(R.string.duration_minutes, module.estimatedMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(text = module.titleRu, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = module.titleEn,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = module.summaryRu,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.tense_visual_timeline),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(6.dp))
                TenseTimelineView(module.timeline)
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            Text(
                text = module.explanationRu,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = stringResource(R.string.tense_formula_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(text = module.formulaRu, style = MaterialTheme.typography.bodyMedium)
            }
        }

        SectionTitle(stringResource(R.string.tense_when_to_use))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                module.usage.forEach { line ->
                    Row {
                        Text("•", color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(line, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.tense_examples_heading))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                module.examples.forEach { example ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            ExampleLine(example.en, example.ru, example.labelRu)
                        }
                        SpeakerButton(example.en)
                    }
                }
            }
        }

        module.comparison?.let { comparison ->
            TenseComparisonCard(comparison)
        }

        SectionTitle(stringResource(R.string.tense_exercises_heading))
        state.exercises.forEach { exercise ->
            TenseExerciseCard(
                state = exercise,
                onSelectOption = { onSelectOption(exercise.exercise.id, it) },
                onTextChange = { onTextChange(exercise.exercise.id, it) },
                onToggleWord = { onToggleWord(exercise.exercise.id, it) },
                onCheck = { onCheck(exercise.exercise.id) },
                onPracticeSimilar = { onPracticeSimilar(exercise.exercise.id) },
            )
        }

        if (state.finished) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.tense_finished_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(
                            R.string.tense_finished_body,
                            (state.accuracy * 100).toInt(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.tense_review_scheduled),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onBack) {
                            Text(stringResource(R.string.back))
                        }
                        TextButton(onClick = onRepeat) {
                            Text(stringResource(R.string.tense_repeat_lesson))
                        }
                    }
                }
            }
        } else {
            if (!state.allChecked) {
                Text(
                    text = stringResource(R.string.tense_finish_requires),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onFinish,
                enabled = state.canFinish,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.tense_finish_lesson))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
