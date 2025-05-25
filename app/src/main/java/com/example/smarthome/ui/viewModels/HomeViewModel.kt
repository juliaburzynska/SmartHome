package com.example.smarthome.ui.viewModels

import androidx.lifecycle.ViewModel
import com.example.smarthome.data.AudioRecorder
import com.example.smarthome.data.VoiceRecognizer
import com.example.smarthome.model.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val audioRecorder: AudioRecorder,
    private val voiceRecognizer: VoiceRecognizer,
    private val repository: DeviceRepository
) : ViewModel() {

    val devices = repository.devices

    private val _uiState = MutableStateFlow(ListeningUiState())
    val uiState: StateFlow<ListeningUiState> = _uiState

//    fun startRecording() {
//        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
//        val filePath =
//            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath +
//                    "/recording_$timeStamp.mp3"
//
//        audioRecorder.startRecording(filePath)
//        _uiState.value = _uiState.value.copy(isRecording = true)
//    }
//
//    fun stopRecording() {
//        audioRecorder.stopRecording()
//        _uiState.value = _uiState.value.copy(isRecording = false)
//    }

    fun startVoiceRecognition() {
        voiceRecognizer.startVoiceRecognition(_uiState)
    }
}

data class RecordingUiState(
    val isRecording: Boolean = false,
)

data class ListeningUiState(
    var isListening: Boolean = false,
    var recognizedText: String = ""
)