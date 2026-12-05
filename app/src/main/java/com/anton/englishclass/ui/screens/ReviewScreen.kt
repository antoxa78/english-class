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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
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
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.EmptyState
import com.anton.englishclass.ui.components.ErrorPanel
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.ReviewUiState
import com.anton.englishclass.ui.viewmodels.ReviewViewModel

@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    onGoVocabulary: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.review_title),
                onBack = onBack,
                actions = {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.end_review)) }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingPanel(modifier = Modifier.padding(padding))
            state.error != null -> Column(Modifier.padding(padding).padding(16.dp)) {
                ErrorPanel(state.error ?: "", onRetry = viewModel::load)
            }
            state.finished -> ReviewSummary(
                state = state,
                modifier = Modifier.padding(padding),
                onClose = onBack,
                onGoVocabulary = onGoVocabulary,
            )
            !state.hasCards -> EmptyState(
                icon = Icons.Rounded.Style,
                title = stringResource(R.string.no_review_title),
                body = stringResource(R.string.no_review_body),
                modifier = Modifier.padding(padding),
                actionLabel = stringResource(R.string.go_to_vocabulary),
                onAction = onGoVocabulary,
            )
            else -> ActiveReview(
                state = state,
                modifier = Modifier.padding(padding),
                onSelect = viewModel::selectOption,
                onCheck = viewModel::checkAnswer,
                onNext = viewModel::next,
            )
        }
    }
}

@Composable
private fun ActiveReview(
    state: ReviewUiState,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
) {
    val question = state.current ?: return
    val word = question.card.word
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.review_progress, state.currentNumber, state.total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
            progress = { if (state.total == 0) 0f else state.index.toFloat() / state.total },
            modifier = Modifier.fillMaxWidth().height(6.dp),
        )
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = word.ipa,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                        )
                    }
                    SpeakerButton(word.word, iconSize = 28)
                }
                Spacer(Modifier.height(6.dp))
                TagChip(vocabularyCategoryLabel(word.category))
            }
        }
        Text(
            text = stringResource(R.string.choose_translation),
            style = MaterialTheme.typography.titleMedium,
        )
        question.options.forEach { option ->
            val selected = state.selectedOption == option
            val correct = option == word.translationRu
            val answered = state.answered
            val container = when {
                answered && correct -> MaterialTheme.colorScheme.primaryContainer
                answered && selected && correct.not() -> MaterialTheme.colorScheme.errorContainer
                selected -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !answered) { onSelect(option) },
                colors = CardDefaults.outlinedCardColors(containerColor = container),
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelect(option) },
                        enabled = !answered,
                    )
                    Text(text = option, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (state.answered) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (state.isCorrect == true) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                ),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.isCorrect == true) stringResource(R.string.review_correct)
                            else stringResource(R.string.review_incorrect),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(text = word.translationRu, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = word.exampleEn,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = word.exampleRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (state.index + 1 >= state.total) stringResource(R.string.review_finish_title)
                    else stringResource(R.string.review_next),
                )
            }
        } else {
            Button(
                onClick = onCheck,
                enabled = state.selectedOption != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.check_translation))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ReviewSummary(
    state: ReviewUiState,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onGoVocabulary: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Rounded.Style,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.review_finish_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.review_summary, state.total, state.correctCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(onClick = onGoVocabulary) {
                Text(stringResource(R.string.go_to_vocabulary))
            }
            Button(onClick = onClose) {
                Text(stringResource(R.string.done))
            }
        }
    }
}
