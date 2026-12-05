package com.anton.englishclass.audio

import android.content.Intent
import android.speech.RecognizerIntent

object SpeechInput {
    fun createIntent(promptRu: String): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
        putExtra(RecognizerIntent.EXTRA_PROMPT, promptRu)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
    }

    fun extractResults(data: Intent?): List<String> =
        data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
}
