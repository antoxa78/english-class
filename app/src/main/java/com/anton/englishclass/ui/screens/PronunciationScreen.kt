package com.anton.englishclass.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.anton.englishclass.R
import com.anton.englishclass.audio.LocalTtsController
import com.anton.englishclass.audio.LocalTtsSpeed
import com.anton.englishclass.audio.PronunciationScore
import com.anton.englishclass.audio.PronunciationScorer
import com.anton.englishclass.audio.SpeechInput
import com.anton.englishclass.learning.PronunciationContent
import com.anton.englishclass.learning.PronunciationPhrase
import com.anton.englishclass.ui.components.AppTopBar
import com.anton.englishclass.ui.components.TagChip
import com.anton.englishclass.ui.viewmodels.PronunciationViewModel
import kotlinx.coroutines.launch

@Composable
fun PronunciationScreen(
    onBack: () -> Unit,
    viewModel: PronunciationViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val tts = LocalTtsController.current
    val speed = LocalTtsSpeed.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scores = remember { mutableStateMapOf<String, PronunciationScore>() }
    var activePhrase by remember { mutableStateOf<PronunciationPhrase?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val phrase = activePhrase ?: return@rememberLauncherForActivityResult
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val recognized = SpeechInput.extractResults(result.data).firstOrNull()
        if (recognized.isNullOrBlank()) {
            scope.launch { snackbar.showSnackbar(context.getString(R.string.pron_no_result)) }
            return@rememberLauncherForActivityResult
        }
        val score = PronunciationScorer.score(phrase.phrase, recognized)
        scores[phrase.id] = score
        viewModel.recordPractice(phrase, recognized, score.percent)
    }

    fun launchSpeech(phrase: PronunciationPhrase) {
        activePhrase = phrase
        try {
            speechLauncher.launch(
                SpeechInput.createIntent(context.getString(R.string.speak_button)),
            )
        } catch (_: ActivityNotFoundException) {
            scope.launch {
                snackbar.showSnackbar(context.getString(R.string.speech_not_available))
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            activePhrase?.let { launchSpeech(it) }
        } else {
            scope.launch {
                snackbar.showSnackbar(context.getString(R.string.permission_denied))
            }
        }
    }

    fun startRecognition(phrase: PronunciationPhrase) {
        activePhrase = phrase
        val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        if (permission == PackageManager.PERMISSION_GRANTED) {
            launchSpeech(phrase)
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.pronunciation_title),
                subtitle = stringResource(R.string.pronunciation_subtitle),
                onBack = onBack,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = stringResource(R.string.speech_disclaimer),
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
            items(PronunciationContent.phrases, key = { it.id }) { phrase ->
                PronunciationCard(
                    phrase = phrase,
                    score = scores[phrase.id],
                    onListen = {
                        tts?.speak(phrase.phrase, defaultRate = speed)
                    },
                    onSpeak = { startRecognition(phrase) },
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PronunciationCard(
    phrase: PronunciationPhrase,
    score: PronunciationScore?,
    onListen: () -> Unit,
    onSpeak: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagChip(phrase.focus, modifier = Modifier.weight(1f, fill = false))
            }
            Text(
                text = phrase.phrase,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = phrase.translationRu,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.padding(top = 2.dp).size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = phrase.tipRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onListen) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.listen))
                }
                Button(onClick = onSpeak) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.speak_button))
                }
            }
            if (score != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(
                            text = stringResource(R.string.recognition_title),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = "${stringResource(R.string.recognized_text)}: ${score.recognized}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.similarity_value, score.percent),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { score.percent / 100f },
                            modifier = Modifier.fillMaxWidth().height(5.dp),
                        )
                    }
                }
            }
        }
    }
}
