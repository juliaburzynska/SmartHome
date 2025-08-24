package com.example.smarthome.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.SpeechRecognizer.ERROR_AUDIO
import android.speech.SpeechRecognizer.ERROR_CLIENT
import android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
import android.speech.SpeechRecognizer.ERROR_NETWORK
import android.speech.SpeechRecognizer.ERROR_NETWORK_TIMEOUT
import android.speech.SpeechRecognizer.ERROR_NO_MATCH
import android.speech.SpeechRecognizer.ERROR_RECOGNIZER_BUSY
import android.speech.SpeechRecognizer.ERROR_SERVER
import android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT
import android.widget.Toast
import com.example.smarthome.R
import com.example.smarthome.ui.viewModels.ListeningUiState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

class VoiceRecognizer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var speechRecognizer: SpeechRecognizer? =
        SpeechRecognizer.createSpeechRecognizer(context)

    private val coroutineScope = CoroutineScope(Dispatchers.Main)


    fun startVoiceRecognition(uiState: MutableStateFlow<ListeningUiState>) {
        uiState.value = uiState.value.copy(isListening = true, recognizedText = "")
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val errorMessageRes: Int = when (error) {
                    ERROR_AUDIO -> R.string.voice_error_network
                    ERROR_CLIENT -> R.string.voice_error_other
                    ERROR_INSUFFICIENT_PERMISSIONS -> R.string.voice_error_insufficient_permissions
                    ERROR_NETWORK -> R.string.voice_error_network
                    ERROR_NETWORK_TIMEOUT -> R.string.voice_error_timeout
                    ERROR_NO_MATCH -> R.string.voice_error_no_match
                    ERROR_RECOGNIZER_BUSY -> R.string.voice_error_busy
                    ERROR_SERVER -> R.string.voice_error_server
                    ERROR_SPEECH_TIMEOUT -> R.string.voice_error_timeout
                    else -> R.string.voice_error_other
                }
                Toast.makeText(context, context.getString(errorMessageRes), Toast.LENGTH_SHORT)
                    .show()
                uiState.value = uiState.value.copy(isListening = false)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.get(0) ?: context.getString(R.string.voice_error_no_match)
                uiState.value = uiState.value.copy(
                    isListening = false,
                    recognizedText = text
                )
                coroutineScope.launch {
                    delay(3000)
                    uiState.value = uiState.value.copy(recognizedText = "")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
        }

        speechRecognizer?.startListening(intent)
    }
}