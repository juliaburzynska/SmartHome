package com.example.smarthome.ui.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthome.API.SmartHomeAPI
import com.example.smarthome.data.VoiceRecognizer
import com.example.smarthome.model.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val voiceRecognizer: VoiceRecognizer,
    private val deviceRepository: DeviceRepository,
    private val client: HttpClient = SmartHomeAPI.client
) : ViewModel() {

    @Serializable
    data class Command(val command: String)

    val devices = deviceRepository.devices

    private val _uiState = MutableStateFlow(ListeningUiState())
    val uiState: StateFlow<ListeningUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<HomeUiEvent>()
    val uiEvent: SharedFlow<HomeUiEvent> = _uiEvent.asSharedFlow()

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

    fun refreshDevicesOnce() {
        viewModelScope.launch {
            val result = deviceRepository.refreshFromServer()
            if (result.isFailure) {
                _uiEvent.emit(HomeUiEvent.RefreshFailed)
            }
        }
    }

    private suspend fun sendRecognizedTextToServer(text: String) {
        try {
            val response = client.post("${SmartHomeAPI.BASE_URL}/recognize") {
                contentType(ContentType.Application.Json)
                setBody(Command(text))
            }

            when {
                response.status.isSuccess() -> {
                    _uiEvent.emit(HomeUiEvent.CommandSentSuccess)
                }

                response.status.value in 400..499 -> {
                    _uiEvent.emit(HomeUiEvent.CommandSendFailedNetwork)
                }

                response.status.value in 500..599 -> {
                    _uiEvent.emit(HomeUiEvent.CommandSendFailedServer)
                }

                else -> {
                    _uiEvent.emit(HomeUiEvent.CommandSendFailedUnknown)
                }
            }
        } catch (e: java.net.UnknownHostException) {
            _uiEvent.emit(HomeUiEvent.CommandSendFailedNetwork)
        } catch (e: java.net.SocketTimeoutException) {
            _uiEvent.emit(HomeUiEvent.CommandSendFailedNetwork)
        } catch (e: Exception) {
            _uiEvent.emit(HomeUiEvent.CommandSendFailedUnknown)
        }
    }
}

sealed interface HomeUiEvent {
    data object CommandSentSuccess : HomeUiEvent
    data object CommandSendFailedNetwork : HomeUiEvent
    data object CommandSendFailedServer : HomeUiEvent
    data object CommandSendFailedUnknown : HomeUiEvent
    data object RefreshFailed : HomeUiEvent
}

data class ListeningUiState(
    var isListening: Boolean = false,
    var recognizedText: String = ""
)

