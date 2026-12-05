package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.LearningRepository
import com.anton.englishclass.data.ProgressRepository
import com.anton.englishclass.domain.DashboardStats
import com.anton.englishclass.domain.LessonWithProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val nextLesson: LessonWithProgress? = null,
    val dashboard: DashboardStats? = null,
    val allLessonsCompleted: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    learningRepository: LearningRepository,
    progressRepository: ProgressRepository,
) : ViewModel() {
    val uiState = combine(
        learningRepository.observeLessons(),
        progressRepository.observeDashboard(),
    ) { lessons, dashboard ->
        val next = lessons.firstOrNull { !it.isCompleted }
        HomeUiState(
            isLoading = false,
            nextLesson = next,
            dashboard = dashboard,
            allLessonsCompleted = lessons.isNotEmpty() && next == null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
