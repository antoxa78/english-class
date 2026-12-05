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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anton.englishclass.R
import com.anton.englishclass.domain.VocabularyCard
import com.anton.englishclass.learning.VocabularyCategories
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.EmptyState
import com.anton.englishclass.ui.components.ExampleLine
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SettingsAction
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.VocabularyUiState
import com.anton.englishclass.ui.viewmodels.VocabularyViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyScreen(
    onOpenReview: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: VocabularyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedWordId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedWord = state.words.firstOrNull { it.word.id == selectedWordId }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.vocabulary_title),
                subtitle = stringResource(R.string.vocabulary_subtitle),
                actions = { SettingsAction(onClick = onOpenSettings) },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setQuery("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.clear_text))
                            }
                        }
                    },
                    placeholder = { Text(stringResource(R.string.search_words)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !state.savedOnly,
                        onClick = { viewModel.setSavedOnly(false) },
                        label = { Text(stringResource(R.string.all_words)) },
                    )
                    FilterChip(
                        selected = state.savedOnly,
                        onClick = { viewModel.setSavedOnly(true) },
                        label = { Text(stringResource(R.string.my_words)) },
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.category == null,
                            onClick = { viewModel.setCategory(null) },
                            label = { Text(stringResource(R.string.all)) },
                        )
                    }
                    items(VocabularyCategories.all, key = { it.key }) { category ->
                        FilterChip(
                            selected = state.category == category.key,
                            onClick = {
                                viewModel.setCategory(
                                    if (state.category == category.key) null else category.key,
                                )
                            },
                            label = { Text(vocabularyCategoryLabel(category.key)) },
                        )
                    }
                }
            }
            if (state.dueCount > 0) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Style,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.due_review_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Text(
                                    text = stringResource(R.string.due_review_body, state.dueCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                            FilledTonalButton(onClick = onOpenReview) {
                                Text(stringResource(R.string.review_now))
                            }
                        }
                    }
                }
            }
            if (state.isLoading && state.words.isEmpty()) {
                item { LoadingPanel() }
            } else if (state.words.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.Style,
                        title = if (state.savedOnly) stringResource(R.string.no_saved_words)
                        else stringResource(R.string.no_words_found),
                        body = if (state.savedOnly) stringResource(R.string.no_saved_words)
                        else stringResource(R.string.no_words_found),
                        actionLabel = if (state.savedOnly) stringResource(R.string.all_words) else null,
                        onAction = if (state.savedOnly) {
                            { viewModel.setSavedOnly(false) }
                        } else null,
                    )
                }
            } else {
                items(state.words, key = { it.word.id }) { card ->
                    VocabularyWordCard(
                        card = card,
                        onClick = { selectedWordId = card.word.id },
                        onToggleSaved = {
                            val wasSaved = card.isSaved
                            viewModel.toggleSaved(card.word.id)
                            scope.launch {
                                snackbar.showSnackbar(
                                    context.getString(
                                        if (wasSaved) R.string.removed_snackbar
                                        else R.string.saved_snackbar,
                                    ),
                                )
                            }
                        },
                    )
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (selectedWord != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedWordId = null },
        ) {
            VocabularyWordSheet(
                card = selectedWord,
                onToggleSaved = {
                    val wasSaved = selectedWord.isSaved
                    viewModel.toggleSaved(selectedWord.word.id)
                    scope.launch {
                        snackbar.showSnackbar(
                            context.getString(
                                if (wasSaved) R.string.removed_snackbar
                                else R.string.saved_snackbar,
                            ),
                        )
                    }
                },
                modifier = Modifier.navigationBarsPadding(),
            )
        }
    }
}

// A small helper so the code above stays focused on the layout.
@Composable
private fun snackbarContextString(resId: Int): String = stringResource(resId)

@Composable
private fun VocabularyWordCard(
    card: VocabularyCard,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = card.word.word,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.width(8.dp))
                    LevelChip(card.word.level)
                }
                Text(
                    text = card.word.ipa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = card.word.translationRu,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = vocabularyCategoryLabel(card.word.category),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SpeakerButton(card.word.word)
            IconButton(onClick = onToggleSaved) {
                Icon(
                    if (card.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (card.isSaved) stringResource(R.string.saved_word)
                    else stringResource(R.string.save_word),
                    tint = if (card.isSaved) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun VocabularyWordSheet(
    card: VocabularyCard,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(text = card.word.word, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = card.word.ipa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            SpeakerButton(card.word.word, iconSize = 28)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LevelChip(card.word.level)
            TagChip(vocabularyCategoryLabel(card.word.category))
        }
        Text(text = card.word.translationRu, style = MaterialTheme.typography.titleMedium)

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.example),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExampleLine(card.word.exampleEn, card.word.exampleRu)
                    SpeakerButton(card.word.exampleEn)
                }
            }
        }

        Column {
            Text(
                text = stringResource(R.string.context_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = card.word.contextRu, style = MaterialTheme.typography.bodyMedium)
        }
        if (card.word.related.isNotBlank()) {
            Column {
                Text(
                    text = stringResource(R.string.related_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = card.word.related,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Button(
            onClick = onToggleSaved,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (card.isSaved) stringResource(R.string.remove_saved)
                else stringResource(R.string.save_to_vocabulary),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun vocabularyCategoryLabel(key: String): String = when (key) {
    "everyday" -> stringResource(R.string.category_everyday)
    "work" -> stringResource(R.string.category_work)
    "technology" -> stringResource(R.string.category_technology)
    "music" -> stringResource(R.string.category_music)
    "travel" -> stringResource(R.string.category_travel)
    "family" -> stringResource(R.string.category_family)
    "food" -> stringResource(R.string.category_food)
    "communication" -> stringResource(R.string.category_communication)
    else -> key
}
