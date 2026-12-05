package com.anton.englishclass.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.anton.englishclass.domain.tense.TenseDailySession
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.ExampleLine
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SectionTitle
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TenseExerciseCard
import com.anton.englishclass.ui.components.TenseTimelineView
import com.anton.englishclass.ui.viewmodels.DailyTenseUiState
import com.anton.englishclass.ui.viewmodels.DailyTenseViewModel

@Composable
fun DailyTenseScreen(
    onBack: () -> Unit,
    viewModel: DailyTenseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.tense_daily_practice_title),
                subtitle = stringResource(R.string.tense_daily_intro),
                onBack = onBack,
            )
        },
    ) { padding ->
        val session = state.session
        when {
            state.isLoading -> LoadingPanel(modifier = Modifier.padding(padding))
            session == null -> Text(
                text = state.error ?: stringResource(R.string.tense_loading_error),
                modifier = Modifier.padding(padding).padding(24.dp),
                color = MaterialTheme.colorScheme.error,
            )
            else -> DailyTenseContent(
                state = state,
                session = session,
                modifier = Modifier.padding(padding),
                onSelectOption = viewModel::selectOption,
                onTextChange = viewModel::updateText,
                onToggleWord = viewModel::toggleWord,
                onCheck = viewModel::checkExercise,
                onFinish = viewModel::finishSession,
                onAgain = viewModel::load,
                onBack = onBack,
            )
        }
    }
}

@Composable
private fun DailyTenseContent(
    state: DailyTenseUiState,
    session: TenseDailySession,
    modifier: Modifier = Modifier,
    onSelectOption: (String, Int) -> Unit,
    onTextChange: (String, String) -> Unit,
    onToggleWord: (String, Int) -> Unit,
    onCheck: (String) -> Unit,
    onFinish: () -> Unit,
    onAgain: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.tense_daily_revision),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = session.focusModule.titleRu,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = session.focusModule.summaryRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = session.focusModule.formulaRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(8.dp))
                TenseTimelineView(session.focusModule.timeline)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.tense_daily_examples),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                session.revisionExamples.forEach { example ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            ExampleLine(example.en, example.ru)
                        }
                        SpeakerButton(example.en)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${state.exercises.count { it.isChecked }} / ${state.exercises.size}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.tense_daily_intro),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SectionTitle(stringResource(R.string.tense_exercises_heading))
        state.exercises.forEach { exercise ->
            TenseExerciseCard(
                state = exercise,
                onSelectOption = { onSelectOption(exercise.exercise.id, it) },
                onTextChange = { onTextChange(exercise.exercise.id, it) },
                onToggleWord = { onToggleWord(exercise.exercise.id, it) },
                onCheck = { onCheck(exercise.exercise.id) },
                onPracticeSimilar = {},
            )
        }

        if (state.finished) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.tense_daily_summary_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(
                            R.string.tense_daily_summary_body,
                            (state.accuracy * 100).toInt(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onBack) {
                            Text(stringResource(R.string.done))
                        }
                        TextButton(onClick = onAgain) {
                            Text(stringResource(R.string.tense_daily_again))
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
                Text(stringResource(R.string.tense_daily_finish))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
