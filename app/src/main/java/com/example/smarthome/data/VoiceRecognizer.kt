package com.example.smarthome.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import com.example.smarthome.ui.viewModels.ListeningUiState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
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
                Toast.makeText(
                    context,
                    "Error while speech recognition: $error",
                    Toast.LENGTH_SHORT
                )
                    .show()
                uiState.value = uiState.value.copy(isListening = false)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.get(0) ?: "No speech recognized"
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
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pl-PL")
        }

        speechRecognizer?.startListening(intent)
    }
}