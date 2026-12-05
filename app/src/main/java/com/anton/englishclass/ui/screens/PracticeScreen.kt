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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.SettingsAction
import com.anton.englishclass.ui.viewmodels.PracticeViewModel

private data class PracticeItem(
    val titleRes: Int,
    val descriptionRes: Int,
    val icon: ImageVector,
    val route: String,
)

@Composable
fun PracticeScreen(
    onOpenConversation: () -> Unit,
    onOpenWriting: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenPronunciation: () -> Unit,
    onOpenExpressions: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenTenses: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiSettings: () -> Unit,
    viewModel: PracticeViewModel = hiltViewModel(),
) {
    val aiReady by viewModel.aiReady.collectAsStateWithLifecycle()
    val items = listOf(
        PracticeItem(
            R.string.tense_trainer_title,
            R.string.tense_trainer_desc,
            Icons.Rounded.Timeline,
            "tenses",
        ),
        PracticeItem(
            R.string.practice_conversation_title,
            R.string.practice_conversation_desc,
            Icons.Rounded.RecordVoiceOver,
            "conversation",
        ),
        PracticeItem(
            R.string.practice_writing_title,
            R.string.practice_writing_desc,
            Icons.Rounded.EditNote,
            "writing",
        ),
        PracticeItem(
            R.string.practice_listening_title,
            R.string.practice_listening_desc,
            Icons.Rounded.Headphones,
            "listening",
        ),
        PracticeItem(
            R.string.practice_pronunciation_title,
            R.string.practice_pronunciation_desc,
            Icons.Rounded.Mic,
            "pronunciation",
        ),
        PracticeItem(
            R.string.practice_expressions_title,
            R.string.practice_expressions_desc,
            Icons.Rounded.Style,
            "expressions",
        ),
        PracticeItem(
            R.string.practice_review_title,
            R.string.practice_review_desc,
            Icons.Rounded.Replay,
            "review",
        ),
    )
    val onClick: (String) -> Unit = { route ->
        when (route) {
            "conversation" -> onOpenConversation()
            "writing" -> onOpenWriting()
            "listening" -> onOpenListening()
            "pronunciation" -> onOpenPronunciation()
            "expressions" -> onOpenExpressions()
            "review" -> onOpenReview()
            "tenses" -> onOpenTenses()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.practice_title),
                subtitle = stringResource(R.string.practice_subtitle),
                actions = { SettingsAction(onClick = onOpenSettings) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (aiReady) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = if (aiReady) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (aiReady) stringResource(R.string.practice_ai_ready)
                                else stringResource(R.string.practice_ai_not_configured),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (aiReady) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            if (!aiReady) {
                                Text(
                                    text = stringResource(R.string.ai_offline_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                        if (!aiReady) {
                            FilledTonalButton(onClick = onOpenAiSettings) {
                                Text(stringResource(R.string.configure_ai))
                            }
                        }
                    }
                }
            }
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClick(item.route) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = null,
                                modifier = Modifier.padding(12.dp).size(24.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(item.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(item.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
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
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
