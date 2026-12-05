package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.data.ProgressRepository
import com.anton.englishclass.domain.Expression
import com.anton.englishclass.domain.GrammarTopic
import com.anton.englishclass.domain.LessonWithProgress
import com.anton.englishclass.domain.TopicAccuracy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class LessonsUiState(
    val isLoading: Boolean = true,
    val lessons: List<LessonWithProgress> = emptyList(),
    val grammarTopics: List<GrammarTopic> = emptyList(),
    val expressions: List<Expression> = emptyList(),
    val topicAccuracy: Map<String, TopicAccuracy> = emptyMap(),
)

@HiltViewModel
class LessonsViewModel @Inject constructor(
    learningRepository: LearningRepository,
    progressRepository: ProgressRepository,
) : ViewModel() {
    val uiState = combine(
        learningRepository.observeLessons(),
        learningRepository.observeGrammarTopics(),
        learningRepository.observeExpressions(),
        progressRepository.observeTopicAccuracy(),
    ) { lessons, grammar, expressions, accuracy ->
        LessonsUiState(
            isLoading = false,
            lessons = lessons,
            grammarTopics = grammar,
            expressions = expressions,
            topicAccuracy = accuracy.associateBy { it.topicId },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LessonsUiState(),
    )
}
