package com.example.smarthome.ui.mymodel

import android.os.Environment
import androidx.lifecycle.ViewModel
import com.example.smarthome.data.AudioRecorder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MyModelViewModel @Inject constructor(
    private val audioRecorder: AudioRecorder
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = _uiState

    fun startRecording() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filePath =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath +
                    "/recording_$timeStamp.mp3"

        audioRecorder.startRecording(filePath)
        _uiState.value = _uiState.value.copy(isRecording = true)
    }

    fun stopRecording() {
        audioRecorder.stopRecording()
        _uiState.value = _uiState.value.copy(isRecording = false)
    }
}

data class RecordingUiState(
    val isRecording: Boolean = false
)