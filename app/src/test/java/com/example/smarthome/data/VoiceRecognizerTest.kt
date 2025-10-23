package com.example.smarthome.data

import android.speech.SpeechRecognizer
import com.example.smarthome.R
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceRecognizerTest {

    @Test
    fun `maps ERROR_AUDIO to voice_error_network`() {
        assertEquals(R.string.voice_error_network, mapErrorToMessage(SpeechRecognizer.ERROR_AUDIO))
    }

    @Test
    fun `maps ERROR_CLIENT to voice_error_other`() {
        assertEquals(R.string.voice_error_other, mapErrorToMessage(SpeechRecognizer.ERROR_CLIENT))
    }

    @Test
    fun `maps ERROR_INSUFFICIENT_PERMISSIONS to voice_error_insufficient_permissions`() {
        assertEquals(R.string.voice_error_insufficient_permissions, mapErrorToMessage(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS))
    }

    @Test
    fun `maps ERROR_NETWORK to voice_error_network`() {
        assertEquals(R.string.voice_error_network, mapErrorToMessage(SpeechRecognizer.ERROR_NETWORK))
    }

    @Test
    fun `maps ERROR_NETWORK_TIMEOUT to voice_error_timeout`() {
        assertEquals(R.string.voice_error_timeout, mapErrorToMessage(SpeechRecognizer.ERROR_NETWORK_TIMEOUT))
    }

    @Test
    fun `maps ERROR_NO_MATCH to voice_error_no_match`() {
        assertEquals(R.string.voice_error_no_match, mapErrorToMessage(SpeechRecognizer.ERROR_NO_MATCH))
    }

    @Test
    fun `maps ERROR_RECOGNIZER_BUSY to voice_error_busy`() {
        assertEquals(R.string.voice_error_busy, mapErrorToMessage(SpeechRecognizer.ERROR_RECOGNIZER_BUSY))
    }

    @Test
    fun `maps ERROR_SERVER to voice_error_server`() {
        assertEquals(R.string.voice_error_server, mapErrorToMessage(SpeechRecognizer.ERROR_SERVER))
    }

    @Test
    fun `maps ERROR_SPEECH_TIMEOUT to voice_error_timeout`() {
        assertEquals(R.string.voice_error_timeout, mapErrorToMessage(SpeechRecognizer.ERROR_SPEECH_TIMEOUT))
    }

    @Test
    fun `maps unknown error to voice_error_other`() {
        assertEquals(R.string.voice_error_other, mapErrorToMessage(-1))
    }
}