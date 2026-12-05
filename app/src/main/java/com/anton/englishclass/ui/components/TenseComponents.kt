package com.anton.englishclass.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anton.englishclass.R
import com.anton.englishclass.domain.tense.TenseComparison
import com.anton.englishclass.domain.tense.TenseEvaluation
import com.anton.englishclass.domain.tense.TenseExerciseType
import com.anton.englishclass.domain.tense.TenseMastery
import com.anton.englishclass.domain.tense.TenseTimeline
import com.anton.englishclass.domain.tense.TimelineStyle
import com.anton.englishclass.ui.viewmodels.TenseExerciseUiState

@Composable
fun TenseTimelineView(
    timeline: TenseTimeline,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val actionColor = MaterialTheme.colorScheme.primary
    val nowColor = MaterialTheme.colorScheme.tertiary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(58.dp)) {
            Canvas(Modifier.fillMaxWidth().height(58.dp)) {
                val lineY = size.height * 0.48f
                drawLine(
                    color = lineColor,
                    start = Offset(0f, lineY),
                    end = Offset(size.width, lineY),
                    strokeWidth = 3.dp.toPx(),
                )
                val nowX = size.width * 0.5f
                drawLine(
                    color = nowColor,
                    start = Offset(nowX, lineY - 16.dp.toPx()),
                    end = Offset(nowX, lineY + 16.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                )
                val left = timeline.startFraction.coerceIn(0f, 1f) * size.width
                val right = timeline.endFraction.coerceIn(0f, 1f) * size.width
                val mid = ((left + right) / 2f).coerceIn(0f, size.width)
                when (timeline.style) {
                    TimelineStyle.POINT -> {
                        drawCircle(actionColor, radius = 8.dp.toPx(), center = Offset(mid, lineY))
                        drawCircle(
                            color = actionColor.copy(alpha = 0.28f),
                            radius = 16.dp.toPx(),
                            center = Offset(mid, lineY),
                        )
                        drawCircle(actionColor, radius = 8.dp.toPx(), center = Offset(mid, lineY))
                    }

                    TimelineStyle.RANGE, TimelineStyle.RESULT, TimelineStyle.ONGOING -> {
                        drawRoundRect(
                            color = actionColor.copy(alpha = 0.35f),
                            topLeft = Offset(left, lineY - 9.dp.toPx()),
                            size = Size((right - left).coerceAtLeast(10.dp.toPx()), 18.dp.toPx()),
                            cornerRadius = CornerRadius(9.dp.toPx()),
                        )
                        drawRoundRect(
                            color = actionColor,
                            topLeft = Offset(left, lineY - 4.dp.toPx()),
                            size = Size((right - left).coerceAtLeast(10.dp.toPx()), 8.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx()),
                        )
                        if (timeline.style == TimelineStyle.RESULT) {
                            drawCircle(actionColor, radius = 7.dp.toPx(), center = Offset(nowX, lineY))
                            drawLine(
                                color = actionColor,
                                start = Offset(right, lineY),
                                end = Offset(nowX - 8.dp.toPx(), lineY),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f)),
                            )
                        }
                    }

                    TimelineStyle.REPEATED -> {
                        listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                            val x = size.width * fraction
                            drawRoundRect(
                                color = actionColor.copy(alpha = 0.32f),
                                topLeft = Offset(x - 16.dp.toPx(), lineY - 8.dp.toPx()),
                                size = Size(32.dp.toPx(), 16.dp.toPx()),
                                cornerRadius = CornerRadius(8.dp.toPx()),
                            )
                            drawCircle(actionColor, radius = 4.dp.toPx(), center = Offset(x, lineY))
                        }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.timeline_past), style = MaterialTheme.typography.labelSmall, color = labelColor)
            Text(stringResource(R.string.timeline_now), style = MaterialTheme.typography.labelSmall, color = labelColor)
            Text(stringResource(R.string.timeline_future), style = MaterialTheme.typography.labelSmall, color = labelColor)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = timeline.labelRu,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun TenseMasteryChip(mastery: TenseMastery) {
    val label = when (mastery) {
        TenseMastery.NEW -> stringResource(R.string.tense_mastery_new)
        TenseMastery.LEARNING -> stringResource(R.string.tense_mastery_learning)
        TenseMastery.PRACTICING -> stringResource(R.string.tense_mastery_practicing)
        TenseMastery.ALMOST_MASTERED -> stringResource(R.string.tense_mastery_almost)
        TenseMastery.MASTERED -> stringResource(R.string.tense_mastery_mastered)
    }
    val container = when (mastery) {
        TenseMastery.NEW -> MaterialTheme.colorScheme.surfaceVariant
        TenseMastery.LEARNING -> MaterialTheme.colorScheme.tertiaryContainer
        TenseMastery.PRACTICING -> MaterialTheme.colorScheme.secondaryContainer
        TenseMastery.ALMOST_MASTERED -> MaterialTheme.colorScheme.primaryContainer
        TenseMastery.MASTERED -> MaterialTheme.colorScheme.primaryContainer
    }
    TagChip(
        text = label,
        containerColor = container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
fun TenseComparisonCard(comparison: TenseComparison, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.tense_comparison_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = comparison.introRu,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            comparison.entries.forEachIndexed { index, entry ->
                if (index > 0) {
                    androidx.compose.material3.HorizontalDivider()
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = entry.tenseEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = entry.sentenceEn, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = entry.sentenceRu,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    SpeakerButton(entry.sentenceEn)
                }
                TenseTimelineView(entry.timeline)
                Text(
                    text = entry.whyRu,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "${stringResource(R.string.tense_time_markers)}: ${entry.timeMarkersRu}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TenseExerciseCard(
    state: TenseExerciseUiState,
    onSelectOption: (Int) -> Unit,
    onTextChange: (String) -> Unit,
    onToggleWord: (Int) -> Unit,
    onCheck: () -> Unit,
    onPracticeSimilar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val exercise = state.exercise
    val result = state.result
    val checked = state.isChecked
    val keyboard = LocalSoftwareKeyboardController.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TagChip(
                    text = tenseExerciseTypeLabel(exercise.type),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                if (state.isSimilar) {
                    TagChip(
                        text = stringResource(R.string.tense_similar_badge),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            when (exercise.type) {
                TenseExerciseType.MULTIPLE_CHOICE, TenseExerciseType.CHOOSE_TENSE -> {
                    exercise.options.forEachIndexed { index, option ->
                        val selected = state.selectedOptionIndex == index
                        val correctOption = result != null &&
                            option.equals(exercise.correctAnswer, ignoreCase = true)
                        val wrongSelected = selected && result?.isCorrect == false
                        val container = when {
                            correctOption -> MaterialTheme.colorScheme.primaryContainer
                            wrongSelected -> MaterialTheme.colorScheme.errorContainer
                            selected -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clickable(enabled = !checked) { onSelectOption(index) },
                            colors = CardDefaults.outlinedCardColors(containerColor = container),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectOption(index) },
                                    enabled = !checked,
                                )
                                Text(text = option, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                TenseExerciseType.WORD_ORDER -> {
                    Text(
                        text = stringResource(R.string.tense_build_sentence),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    ) {
                        if (state.selectedWordIndices.isEmpty()) {
                            Text(
                                text = stringResource(R.string.tense_word_order_hint),
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            FlowRow(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                state.selectedWordIndices.forEach { index ->
                                    AssistChip(
                                        onClick = { onToggleWord(index) },
                                        label = { Text(exercise.options[index]) },
                                        enabled = !checked,
                                    )
                                }
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        exercise.options.forEachIndexed { index, word ->
                            if (index !in state.selectedWordIndices) {
                                AssistChip(
                                    onClick = { onToggleWord(index) },
                                    label = { Text(word) },
                                    enabled = !checked,
                                )
                            }
                        }
                    }
                }

                else -> {
                    OutlinedTextField(
                        value = state.textAnswer,
                        onValueChange = onTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !checked,
                        minLines = if (exercise.isOpenEnded) 3 else 1,
                        maxLines = 5,
                        placeholder = {
                            Text(
                                when (exercise.type) {
                                    TenseExerciseType.CORRECT_MISTAKE ->
                                        stringResource(R.string.tense_write_correction)
                                    TenseExerciseType.WRITE_ORIGINAL ->
                                        stringResource(R.string.tense_write_original)
                                    TenseExerciseType.TRANSLATE ->
                                        stringResource(R.string.translation_hint)
                                    else -> stringResource(R.string.tense_write_answer)
                                },
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    )
                }
            }

            if (!checked) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = {
                            keyboard?.hide()
                            onCheck()
                        },
                        enabled = if (exercise.isOpenEnded) {
                            state.textAnswer.isNotBlank()
                        } else {
                            state.answer.isNotBlank()
                        },
                    ) {
                        Text(
                            if (exercise.isOpenEnded) stringResource(R.string.tense_save_sentence)
                            else stringResource(R.string.check_answer),
                        )
                    }
                }
            } else if (result != null) {
                Spacer(Modifier.height(10.dp))
                TenseFeedback(
                    result = result,
                    isOpenEnded = exercise.isOpenEnded,
                    onPracticeSimilar = onPracticeSimilar,
                )
            }
        }
    }
}

@Composable
private fun TenseFeedback(
    result: TenseEvaluation,
    isOpenEnded: Boolean,
    onPracticeSimilar: () -> Unit,
) {
    val correct = result.isCorrect
    val container = when {
        isOpenEnded -> MaterialTheme.colorScheme.secondaryContainer
        correct == true -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val content = when {
        isOpenEnded -> MaterialTheme.colorScheme.onSecondaryContainer
        correct == true -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = container,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (correct) {
                        true -> Icons.Rounded.CheckCircle
                        false -> Icons.Rounded.Cancel
                        null -> Icons.Rounded.Lightbulb
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = content,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when (correct) {
                        true -> stringResource(R.string.tense_correct)
                        false -> stringResource(R.string.tense_incorrect)
                        null -> stringResource(R.string.tense_sentence_saved)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = content,
                )
            }
            if (!isOpenEnded && correct == false) {
                Text(
                    text = "${stringResource(R.string.your_answer)}: ${result.userAnswer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = content,
                )
                Text(
                    text = "${stringResource(R.string.correct_answer)}: ${result.correctAnswer}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = content,
                )
            }
            result.optionFeedback?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = content)
            }
            Text(text = result.explanationRu, style = MaterialTheme.typography.bodySmall, color = content)
            if (!result.extraExampleEn.isNullOrBlank()) {
                Text(
                    text = "${stringResource(R.string.tense_extra_example)}: ${result.extraExampleEn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = content,
                )
                if (!result.extraExampleRu.isNullOrBlank()) {
                    Text(
                        text = result.extraExampleRu,
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.8f),
                    )
                }
            }
            if (correct == false && result.similarExerciseId != null) {
                TextButton(onClick = onPracticeSimilar) {
                    Text(
                        text = stringResource(R.string.tense_practice_similar),
                        color = content,
                    )
                }
            }
        }
    }
}

@Composable
fun tenseExerciseTypeLabel(type: TenseExerciseType): String = when (type) {
    TenseExerciseType.MULTIPLE_CHOICE -> stringResource(R.string.tense_type_multiple_choice)
    TenseExerciseType.FILL_BLANK -> stringResource(R.string.tense_type_fill)
    TenseExerciseType.TRANSLATE -> stringResource(R.string.tense_type_translate)
    TenseExerciseType.CORRECT_MISTAKE -> stringResource(R.string.tense_type_correct)
    TenseExerciseType.WORD_ORDER -> stringResource(R.string.tense_type_word_order)
    TenseExerciseType.CHOOSE_TENSE -> stringResource(R.string.tense_type_choose)
    TenseExerciseType.WRITE_ORIGINAL -> stringResource(R.string.tense_type_write)
}
