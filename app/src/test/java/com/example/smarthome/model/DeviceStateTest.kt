package com.example.smarthome.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceStateTest {

    private val json = Json { encodeDefaults = true }

    @Test
    fun testLightState_serialization() {
        val original = LightState(isOn = true)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testWashingMachineState_serialization() {
        val original = WashingMachineState(isRunning = true, remainingMinutes = 25)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testFridgeState_serialization() {
        val original = FridgeState(isOn = true, temperature = 3)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testHeaterState_serialization() {
        val original = HeaterState(isOn = false, temperature = 20)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testAirConditionerState_serialization() {
        val original = AirConditionerState(isOn = true, temperature = 22, powerLevel = 3)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testTvState_serialization() {
        val original = TvState(isOn = true, channel = 5, volume = 15)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testSpeakerState_serialization() {
        val original = SpeakerState(isOn = true, volume = 80)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testLampState_serialization() {
        val original = LampState(isOn = false, brightness = 50)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testDoorLockState_serialization() {
        val original = DoorLockState(isLocked = false)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testCameraState_serialization() {
        val original = CameraState(isRecording = true)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testMicrowaveState_serialization() {
        val original = MicrowaveState(isRunning = true, timeLeft = 60)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testSmartPlugState_serialization() {
        val original = SmartPlugState(isOn = true)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }

    @Test
    fun testThermostatState_serialization() {
        val original = ThermostatState(isOn = true, targetTemperature = 23, isHeating = true)
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }
}