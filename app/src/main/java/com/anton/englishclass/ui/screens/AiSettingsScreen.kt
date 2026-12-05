package com.anton.englishclass.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.ai.AiModel
import com.anton.englishclass.ai.AiModelCatalog
import com.anton.englishclass.ai.AiProviderCatalog
import com.anton.englishclass.ai.AiProviderCost
import com.anton.englishclass.ai.AiProviderPreset
import com.anton.englishclass.ai.ModelSort
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.AiSettingsUiState
import com.anton.englishclass.ui.viewmodels.AiSettingsViewModel
import kotlin.math.roundToInt

@Composable
fun AiSettingsScreen(
    onBack: () -> Unit,
    viewModel: AiSettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.savedEvent) {
        if (state.savedEvent) {
            snackbar.showSnackbar(context.getString(R.string.ai_saved))
            viewModel.consumeSavedEvent()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.ai_title),
                subtitle = stringResource(R.string.ai_subtitle),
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ai_enable_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.ai_enable_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Switch(
                        checked = state.enabled,
                        onCheckedChange = viewModel::setEnabled,
                    )
                }
            }

            Text(
                text = stringResource(R.string.ai_provider_label),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.ai_provider_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiProviderCatalog.presets, key = { it.type.name }) { preset ->
                    FilterChip(
                        selected = state.selectedProvider == preset.type,
                        onClick = {
                            viewModel.selectProvider(preset.type)
                            if (preset.type == com.anton.englishclass.ai.AiProviderType.OPENROUTER) {
                                viewModel.openModelBrowser()
                            }
                        },
                        label = { Text(preset.displayName) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.ai_provider_key_cleared),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AiProviderCatalog.byType(state.selectedProvider)?.let { preset ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = preset.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            ProviderCostChip(preset.cost)
                        }
                        Text(
                            text = providerNote(preset),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (preset.requiresKey) {
                                stringResource(R.string.ai_provider_key_required)
                            } else {
                                stringResource(R.string.ai_provider_no_key)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.endpoint,
                onValueChange = viewModel::setEndpoint,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.ai_endpoint_label)) },
                placeholder = { Text(stringResource(R.string.ai_endpoint_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            OutlinedTextField(
                value = state.model,
                onValueChange = viewModel::setModel,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.ai_model_label)) },
                placeholder = { Text(stringResource(R.string.ai_model_hint)) },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = viewModel::openModelBrowser) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.ai_model_browse),
                        )
                    }
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.ai_model_browse_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = viewModel::openModelBrowser) {
                    Text(stringResource(R.string.ai_model_browse))
                }
            }
            OutlinedTextField(
                value = state.apiKey,
                onValueChange = viewModel::setApiKey,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.ai_key_label)) },
                placeholder = { Text(stringResource(R.string.ai_key_hint)) },
                singleLine = true,
                visualTransformation = if (state.showKey) VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = viewModel::toggleShowKey) {
                        Icon(
                            if (state.showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (state.showKey) {
                                stringResource(R.string.ai_hide_key)
                            } else {
                                stringResource(R.string.ai_show_key)
                            },
                        )
                    }
                },
            )
            Text(
                text = stringResource(R.string.ai_key_optional),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(R.string.ai_timeout_label),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.ai_timeout_value, state.timeoutSeconds),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = state.timeoutSeconds.toFloat(),
                onValueChange = { viewModel.setTimeout(it.roundToInt()) },
                valueRange = 10f..180f,
                steps = 16,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = viewModel::save,
                    enabled = state.canSave,
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(stringResource(R.string.ai_save))
                    }
                }
                OutlinedButton(
                    onClick = viewModel::testConnection,
                    enabled = state.canSave,
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.ai_testing))
                    } else {
                        Text(stringResource(R.string.ai_test))
                    }
                }
            }

            state.testSuccess?.let { success ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (success) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = if (success) {
                            stringResource(R.string.ai_test_success, state.testMessage.orEmpty())
                        } else {
                            stringResource(R.string.ai_test_error, state.testMessage.orEmpty())
                        },
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (success) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.ai_privacy_note),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = stringResource(R.string.ai_cleartext_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.ai_offline_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (state.modelSheetOpen) {
        ModelBrowserSheet(
            state = state,
            onDismiss = viewModel::closeModelBrowser,
            onQueryChange = viewModel::setModelQuery,
            onToggleFreeOnly = viewModel::toggleFreeOnly,
            onSortChange = viewModel::setModelSort,
            onRefresh = viewModel::refreshModels,
            onSelect = viewModel::selectModel,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ModelBrowserSheet(
    state: AiSettingsUiState,
    onDismiss: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFreeOnly: () -> Unit,
    onSortChange: (ModelSort) -> Unit,
    onRefresh: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visibleModels = AiModelCatalog.filterAndSort(
        models = state.models,
        query = state.modelQuery,
        freeOnly = state.freeOnly,
        sort = state.modelSort,
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_model_browser_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.ai_model_browser_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.ai_model_refresh),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.modelQuery,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                placeholder = { Text(stringResource(R.string.ai_model_search)) },
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.ai_model_filter_label),
                    style = MaterialTheme.typography.labelLarge,
                )
                FilterChip(
                    selected = !state.freeOnly,
                    onClick = { if (state.freeOnly) onToggleFreeOnly() },
                    label = { Text(stringResource(R.string.ai_model_filter_all)) },
                )
                FilterChip(
                    selected = state.freeOnly,
                    onClick = { if (!state.freeOnly) onToggleFreeOnly() },
                    label = { Text(stringResource(R.string.ai_model_filter_free)) },
                )
            }
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.ai_model_sort_label),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 10.dp),
                )
                FilterChip(
                    selected = state.modelSort == ModelSort.POPULAR,
                    onClick = { onSortChange(ModelSort.POPULAR) },
                    label = { Text(stringResource(R.string.ai_model_sort_popular)) },
                )
                FilterChip(
                    selected = state.modelSort == ModelSort.NEWEST,
                    onClick = { onSortChange(ModelSort.NEWEST) },
                    label = { Text(stringResource(R.string.ai_model_sort_newest)) },
                )
                FilterChip(
                    selected = state.modelSort == ModelSort.NAME,
                    onClick = { onSortChange(ModelSort.NAME) },
                    label = { Text(stringResource(R.string.ai_model_sort_name)) },
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.ai_model_count, visibleModels.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))

            when {
                state.modelsLoading -> Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.loading))
                    }
                }

                state.modelsError != null -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.ai_model_load_error,
                                state.modelsError,
                            ),
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                    OutlinedButton(onClick = onRefresh) {
                        Text(stringResource(R.string.retry))
                    }
                    Text(
                        text = stringResource(R.string.ai_model_manual_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.ai_model_popular_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                visibleModels.isEmpty() -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.ai_model_empty),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(R.string.ai_model_popular_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleModels, key = { it.id }) { model ->
                        ModelRow(
                            model = model,
                            selected = model.id == state.model,
                            onSelect = { onSelect(model.id) },
                        )
                    }
                    item {
                        Text(
                            text = stringResource(R.string.ai_model_popular_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProviderCostChip(cost: AiProviderCost) {
    val label = when (cost) {
        AiProviderCost.PAID -> stringResource(R.string.ai_provider_paid)
        AiProviderCost.FREE_TIER -> stringResource(R.string.ai_provider_free_tier)
        AiProviderCost.FREE_MODELS -> stringResource(R.string.ai_provider_free_models)
        AiProviderCost.FREE_LOCAL -> stringResource(R.string.ai_provider_local_free)
        AiProviderCost.CUSTOM -> stringResource(R.string.ai_provider_custom)
    }
    TagChip(
        text = label,
        containerColor = if (cost == AiProviderCost.PAID) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        contentColor = if (cost == AiProviderCost.PAID) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
    )
}

@Composable
private fun providerNote(preset: AiProviderPreset): String = when (preset.noteKey) {
    "openai" -> stringResource(R.string.ai_provider_note_openai)
    "openrouter" -> stringResource(R.string.ai_provider_note_openrouter)
    "gemini" -> stringResource(R.string.ai_provider_note_gemini)
    "groq" -> stringResource(R.string.ai_provider_note_groq)
    "ollama" -> stringResource(R.string.ai_provider_note_ollama)
    "lmstudio" -> stringResource(R.string.ai_provider_note_lmstudio)
    else -> stringResource(R.string.ai_provider_note_custom)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelRow(
    model: AiModel,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = model.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.ai_model_selected),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (model.displayName != model.id) {
                Text(
                    text = model.id,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!model.ownedBy.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.ai_model_owner, model.ownedBy),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (model.contextLength > 0) {
                    Text(
                        text = stringResource(
                            R.string.ai_model_context,
                            (model.contextLength / 1000).coerceAtLeast(1),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                when {
                    model.isLocal -> TagChip(
                        text = stringResource(R.string.ai_model_local),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    model.isFree -> TagChip(
                        text = stringResource(R.string.ai_model_free),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    model.isFreeTier -> TagChip(
                        text = stringResource(R.string.ai_model_free_tier),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                if (model.popularityScore >= 85) {
                    TagChip(
                        text = stringResource(R.string.ai_model_popular),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }
    }
}
