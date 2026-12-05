package com.anton.englishclass.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import com.anton.englishclass.audio.LocalTtsController
import com.anton.englishclass.audio.LocalTtsSpeed
import com.anton.englishclass.learning.ListeningExercise
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.viewmodels.ListeningUiState
import com.anton.englishclass.ui.viewmodels.ListeningViewModel

@Composable
fun ListeningDetailScreen(
    onBack: () -> Unit,
    viewModel: ListeningViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tts = LocalTtsController.current
    val speed = LocalTtsSpeed.current

    Scaffold(
        topBar = {
            AppTopBar(
                title = state.exercise?.titleRu ?: stringResource(R.string.listening_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        val exercise = state.exercise
        if (state.isLoading) {
            LoadingPanel(modifier = Modifier.padding(padding))
        } else if (exercise == null) {
            Text(
                text = state.error ?: stringResource(R.string.error_loading),
                modifier = Modifier.padding(padding).padding(24.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LevelChip(exercise.level)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.question_count, exercise.questions.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = exercise.contextRu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.listening_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    tts?.speak(
                                        exercise.spokenText(),
                                        rateOverride = 1.0f,
                                        defaultRate = speed,
                                    )
                                },
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.listen_normal))
                            }
                            OutlinedButton(
                                onClick = {
                                    tts?.speak(
                                        exercise.spokenText(),
                                        rateOverride = 0.65f,
                                        defaultRate = speed,
                                    )
                                },
                            ) {
                                Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.listen_slow))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.tts_voice_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = viewModel::toggleTranscript) {
                        Text(
                            if (state.showTranscript) stringResource(R.string.hide_transcript)
                            else stringResource(R.string.show_transcript),
                        )
                    }
                    TextButton(onClick = viewModel::toggleTranslation) {
                        Text(
                            if (state.showTranslation) stringResource(R.string.hide_translation)
                            else stringResource(R.string.show_translation),
                        )
                    }
                }
                if (state.showTranscript) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.transcript_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            exercise.lines.forEach { line ->
                                Column {
                                    Text(
                                        text = line.speaker,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(text = line.en, style = MaterialTheme.typography.bodyMedium)
                                    if (state.showTranslation) {
                                        Text(
                                            text = line.ru,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.comprehension_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.listening_progress,
                        state.answeredCount,
                        state.totalQuestions,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                exercise.questions.forEachIndexed { index, question ->
                    val selected = state.selectedAnswers[index]
                    val result = state.results[index]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = "${stringResource(R.string.listening_question, index + 1)}. ${question.prompt}",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Spacer(Modifier.height(8.dp))
                            question.options.forEach { option ->
                                val isSelected = selected == option
                                val isCorrect = option == question.correctAnswer
                                val container = when {
                                    result != null && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                    result != null && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                    isSelected -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                OutlinedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                        .clickable(enabled = result == null) {
                                            viewModel.answerQuestion(index, option)
                                        },
                                    colors = CardDefaults.outlinedCardColors(containerColor = container),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { viewModel.answerQuestion(index, option) },
                                            enabled = result == null,
                                        )
                                        Text(text = option, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            if (result != null) {
                                Surface(
                                    color = if (result) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Text(
                                        text = if (result) {
                                            stringResource(R.string.listening_correct, question.explanationRu)
                                        } else {
                                            stringResource(R.string.listening_incorrect, question.explanationRu)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.vocabulary_from_audio),
                    style = MaterialTheme.typography.titleMedium,
                )
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exercise.vocabulary.forEach { word ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = word.word,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${word.ipa} · ${word.translationRu}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                SpeakerButton(word.word)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
