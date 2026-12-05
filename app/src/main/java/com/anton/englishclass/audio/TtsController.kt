package com.anton.englishclass.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import java.util.UUID

/** Shared playback speed, supplied once at the top of the composition. */
val LocalTtsSpeed = compositionLocalOf { 0.9f }
val LocalTtsController = compositionLocalOf<TtsController?> { null }

class TtsController(context: Context) {
    private var engine: TextToSpeech? = null
    var isReady by mutableStateOf(false)
        private set
    var hasError by mutableStateOf(false)
        private set

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val languageResult = engine?.setLanguage(Locale.US)
                if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                    languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    hasError = true
                    isReady = false
                } else {
                    isReady = true
                }
            } else {
                hasError = true
            }
        }
    }

    fun speak(text: String, rateOverride: Float? = null, defaultRate: Float = 0.9f) {
        val tts = engine ?: return
        if (!isReady || text.isBlank()) return
        tts.setSpeechRate(rateOverride ?: defaultRate)
        tts.setPitch(1.0f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "english-class-${UUID.randomUUID()}")
    }

    fun stop() {
        engine?.stop()
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        isReady = false
    }
}

@Composable
fun rememberTtsController(): TtsController {
    val context = LocalContext.current
    val controller = remember { TtsController(context) }
    DisposableEffect(Unit) {
        onDispose { controller.shutdown() }
    }
    return controller
}
