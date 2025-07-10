package com.example.smarthome.ui.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthome.API.NetworkModule
import com.example.smarthome.data.VoiceRecognizer
import com.example.smarthome.model.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val voiceRecognizer: VoiceRecognizer,
    // MK - zmieniłbym nazwę repository na deviceRepository
    repository: DeviceRepository
) : ViewModel() {

    @Serializable
    data class Command(val command: String)

    val devices = repository.devices

    private val _uiState = MutableStateFlow(ListeningUiState())
    val uiState: StateFlow<ListeningUiState> = _uiState


    fun startVoiceRecognition() {
        voiceRecognizer.startVoiceRecognition(_uiState)
    }

    fun onRecognizedTextChange(text: String) {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                sendRecognizedTextToServer(text)
            }
        }
    }

    suspend fun sendRecognizedTextToServer(text: String) {
        try {
            NetworkModule.client.post("${NetworkModule.BASE_URL}/recognize") {
                contentType(ContentType.Application.Json)
                setBody(Command(text))
            }
            Log.d("HomeViewModel", "Command sent: $text")
        } catch (e: Exception) {
            Log.e("HomeViewModel", "Failed to send command", e)
        }
    }
}

data class ListeningUiState(
    var isListening: Boolean = false,
    var recognizedText: String = ""
)