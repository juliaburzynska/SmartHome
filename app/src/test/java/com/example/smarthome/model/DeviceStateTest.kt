package com.example.smarthome.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceStateTest {

    private val json = Json { encodeDefaults = true }

    @Test
    fun `LightState - default values`() {
        val state = LightState()
        assertEquals(false, state.isOn)
        roundTrip(state)
    }

    @Test
    fun `LightState - isOn=true`() {
        val state = LightState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `WashingMachineState - default values`() {
        val state = WashingMachineState()
        assertEquals(false, state.isRunning)
        assertEquals(0, state.remainingMinutes)
        roundTrip(state)
    }

    @Test
    fun `WashingMachineState - isRunning=true`() {
        val state = WashingMachineState(isRunning = true)
        roundTrip(state)
    }

    @Test
    fun `WashingMachineState - remainingMinutes=30`() {
        val state = WashingMachineState(remainingMinutes = 30)
        roundTrip(state)
    }

    @Test
    fun `WashingMachineState - both params`() {
        val state = WashingMachineState(isRunning = true, remainingMinutes = 25)
        roundTrip(state)
    }

    @Test
    fun `FridgeState - default values`() {
        val state = FridgeState()
        assertEquals(false, state.isOn)
        assertEquals(4, state.temperature)
        roundTrip(state)
    }

    @Test
    fun `FridgeState - isOn=true`() {
        val state = FridgeState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `FridgeState - temperature=5`() {
        val state = FridgeState(temperature = 5)
        roundTrip(state)
    }

    @Test
    fun `FridgeState - both params`() {
        val state = FridgeState(isOn = true, temperature = 3)
        roundTrip(state)
    }

    @Test
    fun `HeaterState - default values`() {
        val state = HeaterState()
        assertEquals(false, state.isOn)
        assertEquals(22, state.temperature)
        roundTrip(state)
    }

    @Test
    fun `HeaterState - isOn=true`() {
        val state = HeaterState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `HeaterState - temperature=25`() {
        val state = HeaterState(temperature = 25)
        roundTrip(state)
    }

    @Test
    fun `HeaterState - both params`() {
        val state = HeaterState(isOn = true, temperature = 20)
        roundTrip(state)
    }

    @Test
    fun `AirConditionerState - default values`() {
        val state = AirConditionerState()
        assertEquals(false, state.isOn)
        assertEquals(24, state.temperature)
        assertEquals(2, state.powerLevel)
        roundTrip(state)
    }

    @Test
    fun `AirConditionerState - isOn=true`() {
        val state = AirConditionerState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `AirConditionerState - temperature=20`() {
        val state = AirConditionerState(temperature = 20)
        roundTrip(state)
    }

    @Test
    fun `AirConditionerState - powerLevel=3`() {
        val state = AirConditionerState(powerLevel = 3)
        roundTrip(state)
    }

    @Test
    fun `AirConditionerState - two params`() {
        val state = AirConditionerState(isOn = true, temperature = 20)
        roundTrip(state)
    }

    @Test
    fun `AirConditionerState - all params`() {
        val state = AirConditionerState(isOn = true, temperature = 22, powerLevel = 3)
        roundTrip(state)
    }

    @Test
    fun `TvState - default values`() {
        val state = TvState()
        assertEquals(false, state.isOn)
        assertEquals(10, state.volume)
        assertEquals(1, state.channel)
        roundTrip(state)
    }

    @Test
    fun `TvState - isOn=true`() {
        val state = TvState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `TvState - volume=20`() {
        val state = TvState(volume = 20)
        roundTrip(state)
    }

    @Test
    fun `TvState - channel=5`() {
        val state = TvState(channel = 5)
        roundTrip(state)
    }

    @Test
    fun `TvState - all params`() {
        val state = TvState(isOn = true, channel = 5, volume = 15)
        roundTrip(state)
    }

    @Test
    fun `SpeakerState - default values`() {
        val state = SpeakerState()
        assertEquals(false, state.isOn)
        assertEquals(50, state.volume)
        roundTrip(state)
    }

    @Test
    fun `SpeakerState - isOn=true`() {
        val state = SpeakerState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `SpeakerState - volume=80`() {
        val state = SpeakerState(volume = 80)
        roundTrip(state)
    }

    @Test
    fun `SpeakerState - both params`() {
        val state = SpeakerState(isOn = true, volume = 80)
        roundTrip(state)
    }

    @Test
    fun `LampState - default values`() {
        val state = LampState()
        assertEquals(false, state.isOn)
        assertEquals(100, state.brightness)
        roundTrip(state)
    }

    @Test
    fun `LampState - isOn=true`() {
        val state = LampState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `LampState - brightness=50`() {
        val state = LampState(brightness = 50)
        roundTrip(state)
    }

    @Test
    fun `LampState - both params`() {
        val state = LampState(isOn = false, brightness = 50)
        roundTrip(state)
    }

    @Test
    fun `DoorLockState - default values`() {
        val state = DoorLockState()
        assertEquals(true, state.isLocked)
        roundTrip(state)
    }

    @Test
    fun `DoorLockState - isLocked=false`() {
        val state = DoorLockState(isLocked = false)
        roundTrip(state)
    }

    @Test
    fun `CameraState - default values`() {
        val state = CameraState()
        assertEquals(false, state.isRecording)
        roundTrip(state)
    }

    @Test
    fun `CameraState - isRecording=true`() {
        val state = CameraState(isRecording = true)
        roundTrip(state)
    }

    @Test
    fun `MicrowaveState - default values`() {
        val state = MicrowaveState()
        assertEquals(false, state.isRunning)
        assertEquals(0, state.timeLeft)
        roundTrip(state)
    }

    @Test
    fun `MicrowaveState - isRunning=true`() {
        val state = MicrowaveState(isRunning = true)
        roundTrip(state)
    }

    @Test
    fun `MicrowaveState - timeLeft=60`() {
        val state = MicrowaveState(timeLeft = 60)
        roundTrip(state)
    }

    @Test
    fun `MicrowaveState - both params`() {
        val state = MicrowaveState(isRunning = true, timeLeft = 60)
        roundTrip(state)
    }

    @Test
    fun `SmartPlugState - default values`() {
        val state = SmartPlugState()
        assertEquals(false, state.isOn)
        roundTrip(state)
    }

    @Test
    fun `SmartPlugState - isOn=true`() {
        val state = SmartPlugState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `ThermostatState - default values`() {
        val state = ThermostatState()
        assertEquals(false, state.isOn)
        assertEquals(21, state.targetTemperature)
        assertEquals(false, state.isHeating)
        roundTrip(state)
    }

    @Test
    fun `ThermostatState - isOn=true`() {
        val state = ThermostatState(isOn = true)
        roundTrip(state)
    }

    @Test
    fun `ThermostatState - targetTemperature=23`() {
        val state = ThermostatState(targetTemperature = 23)
        roundTrip(state)
    }

    @Test
    fun `ThermostatState - isHeating=true`() {
        val state = ThermostatState(isHeating = true)
        roundTrip(state)
    }

    @Test
    fun `ThermostatState - two params`() {
        val state = ThermostatState(isOn = true, targetTemperature = 23)
        roundTrip(state)
    }

    @Test
    fun `ThermostatState - all params`() {
        val state = ThermostatState(isOn = true, targetTemperature = 23, isHeating = true)
        roundTrip(state)
    }

    private fun roundTrip(original: DeviceState) {
        val serialized = json.encodeToString(DeviceState.serializer(), original)
        val deserialized = json.decodeFromString(DeviceState.serializer(), serialized)
        assertEquals(original, deserialized)
    }
}