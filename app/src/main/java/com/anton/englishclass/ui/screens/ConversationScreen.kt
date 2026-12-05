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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChangeCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.anton.englishclass.domain.WritingFeedback
import com.anton.englishclass.learning.ConversationScenario
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.ConversationMessage
import com.anton.englishclass.ui.viewmodels.ConversationUiState
import com.anton.englishclass.ui.viewmodels.ConversationViewModel

@Composable
fun ConversationScreen(
    onBack: () -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: ConversationViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = state.scenario?.titleRu ?: stringResource(R.string.conversation_title),
                subtitle = when {
                    state.scenario == null -> stringResource(R.string.conversation_subtitle)
                    state.aiReady -> stringResource(R.string.ai_mode)
                    else -> stringResource(R.string.offline_mode)
                },
                onBack = onBack,
                actions = {
                    if (state.scenario != null) {
                        IconButton(onClick = viewModel::changeScenario) {
                            Icon(
                                Icons.Rounded.ChangeCircle,
                                contentDescription = stringResource(R.string.change_topic),
                            )
                        }
                        if (state.canSummarize) {
                            IconButton(onClick = viewModel::summarize) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.summarize),
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (state.scenario == null) {
            ScenarioPicker(
                state = state,
                modifier = Modifier.padding(padding),
                onSelect = viewModel::selectScenario,
                onOpenAiSettings = onOpenAiSettings,
            )
        } else {
            ChatContent(
                state = state,
                modifier = Modifier.padding(padding),
                onInputChange = viewModel::updateInput,
                onSend = viewModel::send,
                onSummarize = viewModel::summarize,
                onChangeScenario = viewModel::changeScenario,
                onOpenAiSettings = onOpenAiSettings,
                onDismissError = viewModel::dismissError,
            )
        }
    }

    if (state.showSummary) {
        SummaryDialog(
            state = state,
            onDismiss = viewModel::dismissSummary,
            onChangeScenario = {
                viewModel.dismissSummary()
                viewModel.changeScenario()
            },
        )
    }
}

@Composable
private fun ScenarioPicker(
    state: ConversationUiState,
    modifier: Modifier = Modifier,
    onSelect: (ConversationScenario) -> Unit,
    onOpenAiSettings: () -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (state.aiReady) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = if (state.aiReady) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (state.aiReady) stringResource(R.string.ai_mode)
                            else stringResource(R.string.ai_not_configured_banner),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (state.aiReady) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        if (!state.aiReady) {
                            Text(
                                text = stringResource(R.string.conversation_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                    if (!state.aiReady) {
                        FilledTonalButton(onClick = onOpenAiSettings) {
                            Text(stringResource(R.string.configure_ai))
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.choose_scenario),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        items(state.scenarios, key = { it.id }) { scenario ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelect(scenario) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = scenario.titleRu,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        LevelChip(scenario.level)
                    }
                    Text(
                        text = scenario.titleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = scenario.descriptionRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatContent(
    state: ConversationUiState,
    modifier: Modifier = Modifier,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onSummarize: () -> Unit,
    onChangeScenario: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onDismissError: () -> Unit,
) {
    val listState = rememberLazyListState()
    var showNotes by remember { mutableStateOf(false) }
    val feedbackCount = state.messages.mapNotNull { it.feedback }.size
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Column(modifier.fillMaxSize().imePadding()) {
        if (!state.aiReady) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.offline_mode),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onOpenAiSettings) {
                        Text(stringResource(R.string.configure_ai))
                    }
                }
            }
        }
        if (state.error != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.ai_error, state.error.orEmpty()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismissError) {
                        Text(stringResource(R.string.close))
                    }
                }
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.messages, key = { it.id }) { message ->
                ConversationBubble(message)
            }
            if (state.isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.thinking),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (state.sessionEnded) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    text = stringResource(R.string.session_saved),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onChangeScenario) {
                        Text(stringResource(R.string.new_practice))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                if (feedbackCount > 0) {
                    TextButton(
                        onClick = { showNotes = true },
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Text(stringResource(R.string.language_notes_count, feedbackCount))
                    }
                }
                if (state.canSummarize) {
                    TextButton(onClick = onSummarize, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.summarize))
                    }
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    OutlinedTextField(
                        value = state.input,
                        onValueChange = onInputChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(stringResource(R.string.type_reply)) },
                        maxLines = 4,
                        shape = RoundedCornerShape(20.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = onSend,
                        enabled = state.input.isNotBlank() && !state.isSending,
                    ) {
                        Icon(
                            Icons.Rounded.Send,
                            contentDescription = stringResource(R.string.send),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }

    if (showNotes) {
        AlertDialog(
            onDismissRequest = { showNotes = false },
            title = { Text(stringResource(R.string.conversation_note_title)) },
            text = {
                Column(
                    Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.language_notes_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    state.messages.mapNotNull { it.feedback }.forEach { feedback ->
                        FeedbackNote(feedback)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotes = false }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}

@Composable
private fun ConversationBubble(message: ConversationMessage) {
    Row(Modifier.fillMaxWidth()) {
        if (!message.fromTutor) Spacer(Modifier.weight(1f))
        Surface(
            modifier = Modifier.weight(6f),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.fromTutor) 4.dp else 18.dp,
                bottomEnd = if (message.fromTutor) 18.dp else 4.dp,
            ),
            color = if (message.fromTutor) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (message.fromTutor) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    if (message.fromTutor) {
                        SpeakerButton(message.text, iconSize = 20)
                    }
                }
                if (message.hintRu != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = message.hintRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (message.fromTutor) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        },
                    )
                }
                if (message.offlineFallback) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.offline_fallback),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        if (message.fromTutor) Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun FeedbackNote(feedback: WritingFeedback) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = stringResource(R.string.conversation_note_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            if (feedback.corrected.trim() != feedback.original.trim()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = feedback.corrected,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            if (feedback.explanationRu.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = feedback.explanationRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            if (feedback.naturalVersion.isNotBlank() &&
                feedback.naturalVersion.trim() != feedback.corrected.trim()
            ) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${stringResource(R.string.natural_label)}: ${feedback.naturalVersion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun SummaryDialog(
    state: ConversationUiState,
    onDismiss: () -> Unit,
    onChangeScenario: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.summary_title)) },
        text = {
            Column(
                Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.summary.isEmpty()) {
                    Text(stringResource(R.string.summary_empty))
                } else {
                    state.summary.forEach { feedback ->
                        FeedbackNote(feedback)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onChangeScenario) {
                Text(stringResource(R.string.new_practice))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}
