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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.anton.englishclass.ui.components.AnswerKeyList
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.ExerciseCard
import com.anton.englishclass.ui.components.ExampleLine
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SectionTitle
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.viewmodels.GrammarDetailUiState
import com.anton.englishclass.ui.viewmodels.GrammarDetailViewModel

@Composable
fun GrammarDetailScreen(
    onBack: () -> Unit,
    viewModel: GrammarDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = state.topic?.titleRu ?: stringResource(R.string.grammar_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingPanel(modifier = Modifier.padding(padding))
            state.topic == null -> Text(
                text = state.error ?: stringResource(R.string.error_loading),
                modifier = Modifier.padding(padding).padding(24.dp),
                color = MaterialTheme.colorScheme.error,
            )
            else -> GrammarContent(
                state = state,
                modifier = Modifier.padding(padding),
                onSelectOption = viewModel::selectOption,
                onTextChange = viewModel::updateTextAnswer,
                onCheck = viewModel::checkExercise,
                onToggleAnswerKey = viewModel::toggleAnswerKey,
            )
        }
    }
}

@Composable
private fun GrammarContent(
    state: GrammarDetailUiState,
    modifier: Modifier = Modifier,
    onSelectOption: (String, Int) -> Unit,
    onTextChange: (String, String) -> Unit,
    onCheck: (String) -> Unit,
    onToggleAnswerKey: () -> Unit,
) {
    val topic = state.topic ?: return
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LevelChip(topic.level)
            Spacer(Modifier.width(8.dp))
            Text(
                text = categoryLabel(topic.category),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(text = topic.titleRu, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = topic.titleEn,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = topic.summaryRu,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            Text(
                text = topic.explanationRu,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        SectionTitle(stringResource(R.string.structure_title))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                topic.structures.forEach { point ->
                    Column {
                        Text(
                            text = point.form,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = point.example,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.usage_title))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                topic.usage.forEach { line ->
                    Row {
                        Text("•", color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(line, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.examples_title))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                topic.examples.forEach { example ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            ExampleLine(example.en, example.ru, example.labelRu)
                        }
                        SpeakerButton(example.en)
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.common_mistakes_title))
        topic.commonMistakes.forEach { mistake ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                ),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(mistake.wrong, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            mistake.right,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = mistake.whyRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (state.exercises.isNotEmpty()) {
            SectionTitle(stringResource(R.string.practice_grammar))
            state.exercises.forEach { exercise ->
                ExerciseCard(
                    state = exercise,
                    showAnswerKey = state.showAnswerKey,
                    onSelectOption = { onSelectOption(exercise.exercise.id, it) },
                    onTextChange = { onTextChange(exercise.exercise.id, it) },
                    onCheck = { onCheck(exercise.exercise.id) },
                )
            }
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

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = stringResource(R.string.explanations_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
