package com.example.smarthome.ui.viewModels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthome.API.NetworkModule
import com.example.smarthome.R
import com.example.smarthome.data.VoiceRecognizer
import com.example.smarthome.model.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val voiceRecognizer: VoiceRecognizer,
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    @Serializable
    data class Command(val command: String)

    val devices = deviceRepository.devices

    private val _uiState = MutableStateFlow(ListeningUiState())
    val uiState: StateFlow<ListeningUiState> = _uiState


    fun startVoiceRecognition() {
        voiceRecognizer.startVoiceRecognition(_uiState)
    }

    fun onRecognizedTextChange(text: String, context: Context) {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                sendRecognizedTextToServer(text, context)
            }
        }
    }

    fun refreshDevicesOnce(context: Context) {
        viewModelScope.launch {
            val result = deviceRepository.refreshFromServer()
            if (result.isFailure) {
                val message = result.exceptionOrNull()?.message
                    ?: context.getString(R.string.unknown_error)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun sendRecognizedTextToServer(text: String, context: Context) {
        try {
            val response = NetworkModule.client.post("${NetworkModule.BASE_URL}/recognize") {
                contentType(ContentType.Application.Json)
                setBody(Command(text))
            }

            when {
                response.status.isSuccess() -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.command_sent_successfully),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                response.status.value in 400..499 -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.command_send_failed_network),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                response.status.value in 500..599 -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.command_send_failed_server),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                else -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.command_send_failed_unknown),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } catch (e: java.net.UnknownHostException) {
            Toast.makeText(
                context,
                context.getString(R.string.command_send_failed_network),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: java.net.SocketTimeoutException) {
            Toast.makeText(
                context,
                context.getString(R.string.command_send_failed_network),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.command_send_failed_unknown),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

data class ListeningUiState(
    var isListening: Boolean = false,
    var recognizedText: String = ""
)

//dodać get na serwer z aktualnymi stanami urządzeń
