package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.VocabularyRepository
import com.anton.englishclass.domain.VocabularyCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VocabularyUiState(
    val isLoading: Boolean = true,
    val words: List<VocabularyCard> = emptyList(),
    val query: String = "",
    val category: String? = null,
    val savedOnly: Boolean = false,
    val dueCount: Int = 0,
    val savedCount: Int = 0,
)

private data class VocabularyFilter(
    val query: String,
    val category: String?,
    val savedOnly: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class VocabularyViewModel @Inject constructor(
    private val repository: VocabularyRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<String?>(null)
    private val savedOnly = MutableStateFlow(false)

    private val filters = combine(query, category, savedOnly) { q, c, s ->
        VocabularyFilter(q, c, s)
    }

    private val words = filters
        .debounce(200)
        .flatMapLatest { filter ->
            repository.observeCatalog(filter.category, filter.query, filter.savedOnly)
        }

    private val counts = combine(
        repository.observeDueCount(),
        repository.observeSavedCount(),
    ) { due, saved -> due to saved }

    val uiState = combine(
        query,
        category,
        savedOnly,
        words,
        counts,
    ) { currentQuery, currentCategory, currentSavedOnly, wordList, countPair ->
        VocabularyUiState(
            isLoading = false,
            words = wordList,
            query = currentQuery,
            category = currentCategory,
            savedOnly = currentSavedOnly,
            dueCount = countPair.first,
            savedCount = countPair.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VocabularyUiState(),
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: String?) {
        category.value = value
    }

    fun setSavedOnly(value: Boolean) {
        savedOnly.value = value
    }

    fun toggleSaved(wordId: String) {
        viewModelScope.launch {
            repository.toggleSaved(wordId)
        }
    }
}
