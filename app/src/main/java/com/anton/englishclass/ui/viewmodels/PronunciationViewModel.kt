package com.anton.englishclass.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.englishclass.data.PracticeRepository
import com.anton.englishclass.learning.PronunciationPhrase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PronunciationViewModel @Inject constructor(
    private val practiceRepository: PracticeRepository,
) : ViewModel() {
    fun recordPractice(phrase: PronunciationPhrase, recognized: String, percent: Int) {
        viewModelScope.launch {
            practiceRepository.saveSpeakingPractice(
                title = phrase.phrase,
                target = phrase.phrase,
                recognized = recognized,
                matchPercent = percent,
            )
        }
    }
}
