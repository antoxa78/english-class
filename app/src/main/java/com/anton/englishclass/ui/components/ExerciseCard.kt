package com.anton.englishclass.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.anton.englishclass.R
import com.anton.englishclass.domain.Exercise
import com.anton.englishclass.domain.ExerciseType
import com.anton.englishclass.ui.viewmodels.ExerciseUiState

@Composable
fun ExerciseCard(
    state: ExerciseUiState,
    showAnswerKey: Boolean,
    onSelectOption: (Int) -> Unit,
    onTextChange: (String) -> Unit,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val exercise = state.exercise
    val result = state.result
    val keyboard = LocalSoftwareKeyboardController.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TagChip(
                    text = when (exercise.type) {
                        ExerciseType.MULTIPLE_CHOICE -> stringResource(R.string.choose_answer)
                        ExerciseType.FILL_BLANK -> stringResource(R.string.fill_blank_title)
                        ExerciseType.TRANSLATE -> stringResource(R.string.translate_title)
                        ExerciseType.COMPLETE_WORD -> stringResource(R.string.complete_word_title)
                        ExerciseType.TRANSLATE_TO_RU -> stringResource(R.string.translate_to_russian_title)
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                if (exercise.isReview) {
                    TagChip(
                        text = stringResource(R.string.exercise_review_badge),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exercise.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                if (exercise.type == ExerciseType.TRANSLATE) {
                    Icon(
                        Icons.Rounded.Translate,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            when (exercise.type) {
                ExerciseType.MULTIPLE_CHOICE -> {
                    exercise.options.forEachIndexed { index, option ->
                        val selected = state.selectedOption == index
                        val correctOption = result != null &&
                            option == exercise.correctAnswer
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
                                .padding(bottom = 8.dp)
                                .clickable(enabled = !state.isCorrect) { onSelectOption(index) },
                            colors = CardDefaults.outlinedCardColors(containerColor = container),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectOption(index) },
                                    enabled = !state.isCorrect,
                                )
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                        }
                    }
                }

                ExerciseType.FILL_BLANK, ExerciseType.TRANSLATE,
                ExerciseType.COMPLETE_WORD, ExerciseType.TRANSLATE_TO_RU -> {
                    OutlinedTextField(
                        value = state.textAnswer,
                        onValueChange = onTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isCorrect,
                        placeholder = {
                            Text(
                                when (exercise.type) {
                                    ExerciseType.TRANSLATE -> stringResource(R.string.translation_hint)
                                    ExerciseType.TRANSLATE_TO_RU -> stringResource(R.string.translation_to_russian_hint)
                                    ExerciseType.COMPLETE_WORD -> stringResource(R.string.complete_word_hint)
                                    else -> stringResource(R.string.your_answer_hint)
                                },
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboard?.hide()
                                onCheck()
                            },
                        ),
                        maxLines = if (exercise.type == ExerciseType.COMPLETE_WORD) 1 else 3,
                    )
                }
            }

            if (result == null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = {
                            keyboard?.hide()
                            onCheck()
                        },
                        enabled = state.answer.isNotBlank(),
                    ) {
                        Text(stringResource(R.string.check_answer))
                    }
                }
                if (showAnswerKey) {
                    AnswerKeyNote(correctAnswer = exercise.correctAnswer)
                }
            } else {
                Spacer(Modifier.height(10.dp))
                AnswerFeedback(result.isCorrect, result.correctAnswer, result.explanationRu)
                if (!result.isCorrect) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.retry),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun AnswerKeyNote(correctAnswer: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Text(
            text = "${stringResource(R.string.correct_answer)}: $correctAnswer",
            modifier = Modifier.padding(10.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

@Composable
fun AnswerFeedback(isCorrect: Boolean, correctAnswer: String, explanationRu: String) {
    val container = if (isCorrect) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.errorContainer
    val content = if (isCorrect) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onErrorContainer
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = container,
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = if (isCorrect) stringResource(R.string.correct)
                    else stringResource(R.string.incorrect),
                    style = MaterialTheme.typography.titleSmall,
                    color = content,
                )
            }
            Spacer(Modifier.height(4.dp))
            if (!isCorrect) {
                Text(
                    text = "${stringResource(R.string.correct_answer)}: $correctAnswer",
                    style = MaterialTheme.typography.bodyMedium,
                    color = content,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (explanationRu.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = explanationRu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = content,
                )
            }
        }
    }
}

@Composable
fun AnswerKeyList(exercises: List<ExerciseUiState>) {
    ContentCard(
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Text(
            text = stringResource(R.string.answer_key),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Spacer(Modifier.height(8.dp))
        exercises.forEachIndexed { index, state ->
            Text(
                text = "${index + 1}. ${state.exercise.correctAnswer}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }
    }
}
