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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.anton.englishclass.domain.Expression
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.ExampleLine
import com.anton.englishclass.ui.components.LevelChip
import com.anton.englishclass.ui.components.LoadingPanel
import com.anton.englishclass.ui.components.SpeakerButton
import com.anton.englishclass.ui.viewmodels.ExpressionDetailViewModel
import com.anton.englishclass.ui.viewmodels.ExpressionsViewModel

@Composable
fun ExpressionsScreen(
    onBack: () -> Unit,
    onOpenExpression: (String) -> Unit,
    viewModel: ExpressionsViewModel = hiltViewModel(),
) {
    val expressions by viewModel.expressions.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.expressions_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.expressions_screen_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(expressions, key = { it.id }) { expression ->
                ExpressionCardRow(expression, onOpenExpression)
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
fun ExpressionDetailScreen(
    onBack: () -> Unit,
    viewModel: ExpressionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            AppTopBar(
                title = state.expression?.expression ?: stringResource(R.string.expressions_title),
                onBack = onBack,
            )
        },
    ) { padding ->
        val expression = state.expression
        when {
            state.isLoading -> LoadingPanel(modifier = Modifier.padding(padding))
            expression == null -> Text(
                text = state.error ?: stringResource(R.string.error_loading),
                modifier = Modifier.padding(padding).padding(24.dp),
            )
            else -> ExpressionDetailContent(
                expression = expression,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun ExpressionDetailContent(expression: Expression, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Style,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = expression.expression,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            LevelChip(expression.level)
        }
        ExpressionSection(
            title = stringResource(R.string.expression_literal_label),
            text = expression.literalRu,
        )
        ExpressionSection(
            title = stringResource(R.string.expression_meaning_label),
            text = expression.meaningRu,
            emphasize = true,
        )
        ExpressionSection(
            title = stringResource(R.string.expression_situations_label),
            text = expression.situationsRu,
        )
        Text(
            text = stringResource(R.string.examples_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                expression.examples.forEach { example ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            ExampleLine(example.en, example.ru)
                        }
                        SpeakerButton(example.en)
                    }
                }
            }
        }
        ExpressionSection(
            title = stringResource(R.string.expression_difference_label),
            text = expression.differenceRu,
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ExpressionSection(
    title: String,
    text: String,
    emphasize: Boolean = false,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}
