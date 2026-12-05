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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.tense.TenseDashboard
import com.anton.englishclass.domain.tense.TenseKind
import com.anton.englishclass.domain.tense.TenseLevel
import com.anton.englishclass.domain.tense.TenseMastery
import com.anton.englishclass.domain.tense.TenseMistakeCount
import com.anton.englishclass.domain.tense.TenseMistakeType
import com.anton.englishclass.domain.tense.TenseModuleSummary
import com.anton.englishclass.learning.tense.TenseContent
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.TenseMasteryChip
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.TenseDashboardViewModel

@Composable
fun TenseDashboardScreen(
    onBack: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenModule: (String) -> Unit,
    viewModel: TenseDashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.tense_trainer_title),
                subtitle = stringResource(R.string.tense_trainer_subtitle),
                onBack = onBack,
            )
        },
    ) { padding ->
        val dashboard = state.dashboard
        when {
            state.isLoading || dashboard == null -> LoadingPanel(
                modifier = Modifier.padding(padding),
            )
            else -> TenseDashboardContent(
                dashboard = dashboard,
                modifier = Modifier.padding(padding),
                onOpenDaily = onOpenDaily,
                onOpenModule = onOpenModule,
            )
        }
    }
}

@Composable
private fun TenseDashboardContent(
    dashboard: TenseDashboard,
    modifier: Modifier = Modifier,
    onOpenDaily: () -> Unit,
    onOpenModule: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Timeline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.tense_trainer_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TenseMasteryChip(dashboard.overallMastery)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.tense_trainer_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TenseStatChip(
                            value = "${dashboard.learnedCount}",
                            label = stringResource(R.string.tense_learned),
                            modifier = Modifier.weight(1f),
                        )
                        TenseStatChip(
                            value = "${dashboard.masteredCount}",
                            label = stringResource(R.string.tense_mastered),
                            modifier = Modifier.weight(1f),
                        )
                        TenseStatChip(
                            value = "${(dashboard.accuracy * 100).toInt()}%",
                            label = stringResource(R.string.tense_overall_accuracy),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${stringResource(R.string.tense_streak)}: ${dashboard.streak}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "${stringResource(R.string.tense_exercises_completed)}: ${dashboard.totalAttempts}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.tense_daily_practice_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (dashboard.dueModules.isNotEmpty()) {
                            stringResource(R.string.tense_due_reviews, dashboard.dueModules.size)
                        } else {
                            stringResource(R.string.tense_no_due)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.tense_daily_card_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(onClick = onOpenDaily) {
                        Text(stringResource(R.string.tense_start_daily))
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.tense_modules_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        items(dashboard.modules, key = { it.module.id }) { summary ->
            TenseModuleCard(summary = summary, onOpenModule = onOpenModule)
        }

        if (dashboard.topMistakes.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.tense_mistakes_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        dashboard.topMistakes.forEach { mistake ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = tenseMistakeLabel(mistake.type),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "${mistake.count}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = stringResource(R.string.tense_no_mistakes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Text(
                text = stringResource(R.string.tense_roadmap_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                text = stringResource(R.string.tense_roadmap_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                ),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TenseContent.roadmap.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = item.titleRu,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = tenseLevelLabel(item.level),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.tense_mastery_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun TenseStatChip(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TenseModuleCard(
    summary: TenseModuleSummary,
    onOpenModule: (String) -> Unit,
) {
    val module = summary.module
    val unlocked = summary.isUnlocked
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = unlocked) { onOpenModule(module.id) },
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ),
        border = BorderStroke(
            1.dp,
            if (unlocked) MaterialTheme.colorScheme.outlineVariant
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = module.titleRu,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (module.kind == TenseKind.COMPARISON) {
                            Spacer(Modifier.width(6.dp))
                            TagChip(
                                text = stringResource(R.string.tense_kind_comparison),
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                    Text(
                        text = "${tenseLevelLabel(module.level)} · " +
                            stringResource(R.string.duration_minutes, module.estimatedMinutes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!unlocked) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = stringResource(R.string.tense_locked),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    TenseMasteryChip(summary.mastery)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = module.summaryRu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (unlocked && summary.attempts > 0) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { summary.accuracy.toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Text(
                    text = "${stringResource(R.string.tense_accuracy_label, (summary.accuracy * 100).toInt())} · " +
                        stringResource(R.string.tense_attempts_count, summary.attempts),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (unlocked) {
                // Mastery is already shown in the chip above.
            } else {
                Text(
                    text = summary.unlockAfterTitleRu?.let {
                        stringResource(R.string.tense_unlock_after, it)
                    } ?: stringResource(R.string.tense_locked),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (summary.isDue && unlocked) {
                Spacer(Modifier.height(4.dp))
                TagChip(
                    text = stringResource(R.string.tense_review_due_badge),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    }
}

@Composable
fun tenseLevelLabel(level: TenseLevel): String = when (level) {
    TenseLevel.BEGINNER -> stringResource(R.string.tense_level_beginner)
    TenseLevel.INTERMEDIATE -> stringResource(R.string.tense_level_intermediate)
    TenseLevel.ADVANCED -> stringResource(R.string.tense_level_advanced)
    TenseLevel.PRACTICAL -> stringResource(R.string.tense_level_practical)
}

@Composable
fun tenseMistakeLabel(type: TenseMistakeType): String = when (type) {
    TenseMistakeType.WRONG_TENSE -> stringResource(R.string.mistake_wrong_tense)
    TenseMistakeType.WRONG_AUXILIARY -> stringResource(R.string.mistake_wrong_auxiliary)
    TenseMistakeType.INCORRECT_VERB_FORM -> stringResource(R.string.mistake_incorrect_verb_form)
    TenseMistakeType.WORD_ORDER -> stringResource(R.string.mistake_word_order)
    TenseMistakeType.MISSING_PREPOSITION -> stringResource(R.string.mistake_missing_preposition)
    TenseMistakeType.INCORRECT_TIME_EXPRESSION -> stringResource(R.string.mistake_incorrect_time_expression)
    TenseMistakeType.TENSE_CONFUSION -> stringResource(R.string.mistake_tense_confusion)
    TenseMistakeType.OTHER -> stringResource(R.string.mistake_other)
}
