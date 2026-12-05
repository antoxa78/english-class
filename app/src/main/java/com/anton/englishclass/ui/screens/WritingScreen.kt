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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.PracticeSession
import com.anton.englishclass.domain.WritingFeedback
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.WritingUiState
import com.anton.englishclass.ui.viewmodels.WritingViewModel

private val promptResources = listOf(
    R.string.prompt_workday,
    R.string.prompt_problem,
    R.string.prompt_colleague,
    R.string.prompt_travel,
    R.string.prompt_hobby,
)

@Composable
fun WritingScreen(
    onBack: () -> Unit,
    viewModel: WritingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var selectedPrompt by rememberSaveable { mutableIntStateOf(-1) }

    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.writing_title),
                subtitle = stringResource(R.string.writing_subtitle),
                onBack = onBack,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                color = if (state.aiReady) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.medium,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.SmartToy,
                        contentDescription = null,
                        tint = if (state.aiReady) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (state.aiReady) stringResource(R.string.ai_check)
                        else stringResource(R.string.offline_check),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.aiReady) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }

            Text(
                text = stringResource(R.string.choose_prompt),
                style = MaterialTheme.typography.titleSmall,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(promptResources.indices.toList()) { index ->
                    FilterChip(
                        selected = selectedPrompt == index,
                        onClick = {
                            selectedPrompt = if (selectedPrompt == index) -1 else index
                        },
                        label = { Text(stringResource(promptResources[index])) },
                    )
                }
            }
            if (selectedPrompt in promptResources.indices) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = stringResource(promptResources[selectedPrompt]),
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            OutlinedTextField(
                value = state.text,
                onValueChange = viewModel::updateText,
                modifier = Modifier.fillMaxWidth(),
                minLines = 6,
                maxLines = 12,
                placeholder = { Text(stringResource(R.string.writing_placeholder)) },
                label = { Text(stringResource(R.string.writing_prompt_label)) },
            )
            if (state.text.isNotBlank() && state.text.trim().length < 10) {
                Text(
                    text = stringResource(R.string.writing_min_length),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = viewModel::clear) {
                    Text(stringResource(R.string.clear_text))
                }
                Button(
                    onClick = viewModel::check,
                    enabled = state.canCheck,
                ) {
                    if (state.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.checking))
                    } else {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.check_writing))
                    }
                }
            }

            state.feedback?.let { feedback ->
                WritingFeedbackCard(feedback)
            }

            Text(
                text = stringResource(R.string.recent_writing),
                style = MaterialTheme.typography.titleMedium,
            )
            if (recent.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_writing_yet),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                recent.forEach { session ->
                    RecentWritingCard(session)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WritingFeedbackCard(feedback: WritingFeedback) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.feedback_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                TagChip(
                    text = if (feedback.aiUsed) stringResource(R.string.ai_check)
                    else stringResource(R.string.offline_check),
                    containerColor = if (feedback.aiUsed) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = if (feedback.aiUsed) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            FeedbackSection(stringResource(R.string.original_label), feedback.original)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    FeedbackSection(
                        label = stringResource(R.string.corrected_label),
                        text = feedback.corrected,
                        emphasize = true,
                    )
                }
                SpeakerButton(feedback.corrected)
            }
            FeedbackSection(stringResource(R.string.explanation_label), feedback.explanationRu)
            if (feedback.naturalVersion.isNotBlank() &&
                feedback.naturalVersion.trim() != feedback.corrected.trim()
            ) {
                FeedbackSection(stringResource(R.string.natural_label), feedback.naturalVersion)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.grammar_topic_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                TagChip(feedback.grammarTopic)
            }
        }
    }
}

@Composable
private fun FeedbackSection(label: String, text: String, emphasize: Boolean = false) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun RecentWritingCard(session: PracticeSession) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = session.userText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
            Text(
                text = session.correctedText.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (!session.explanationRu.isNullOrBlank()) {
                Text(
                    text = session.explanationRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}
