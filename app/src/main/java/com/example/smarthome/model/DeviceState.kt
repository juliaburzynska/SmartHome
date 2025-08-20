package com.example.smarthome.model

import androidx.compose.runtime.Composable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface DeviceState

@Serializable
@SerialName("light")
data class LightState(val isOn: Boolean = false) : DeviceState

@Serializable
@SerialName("washing_machine")
data class WashingMachineState(
    val isRunning: Boolean = false,
    val remainingMinutes: Int = 0
) : DeviceState

@Serializable
@SerialName("fridge")
data class FridgeState(
    val temperature: Int = 4
) : DeviceState

@Serializable
@SerialName("heater")
data class HeaterState(
    val isOn: Boolean = false,
    val temperature: Int = 22
) : DeviceState

@Serializable
@SerialName("air_conditioner")
data class AirConditionerState(
    val isOn: Boolean = false,
    val temperature: Int = 24,
    val powerLevel: Int = 2
) : DeviceState

@Serializable
@SerialName("tv")
data class TvState(
    val isOn: Boolean = false,
    val volume: Int = 10,
    val channel: Int = 1
) : DeviceState

@Serializable
@SerialName("speaker")
data class SpeakerState(
    val isOn: Boolean = false,
    val volume: Int = 50
) : DeviceState

@Serializable
@SerialName("lamp")
data class LampState(
    val isOn: Boolean = false,
    val brightness: Int = 100
) : DeviceState

@Serializable
@SerialName("door_lock")
data class DoorLockState(
    val isLocked: Boolean = true
) : DeviceState

@Serializable
@SerialName("camera")
data class CameraState(
    val isRecording: Boolean = false
) : DeviceState

@Serializable
@SerialName("microwave")
data class MicrowaveState(
    val isRunning: Boolean = false,
    val timeLeft: Int = 0
) : DeviceState

@Serializable
@SerialName("smart_plug")
data class SmartPlugState(
    val isOn: Boolean = false
) : DeviceState

@Serializable
@SerialName("thermostat")
data class ThermostatState(
    val targetTemperature: Int = 21,
    val isHeating: Boolean = false
) : DeviceState

//dodać polski
@Composable
fun formatDeviceState(state: DeviceState): String = when (state) {
    is LightState -> "Status: ${if (state.isOn) "On" else "Off"}"
    is WashingMachineState -> "Status: ${if (state.isRunning) "Running (${state.remainingMinutes} min)" else "Idle"}"
    is FridgeState -> "Temperature: ${state.temperature}°C"
    is HeaterState -> "Heating: ${if (state.isOn) "${state.temperature}°C" else "Off"}"
    is AirConditionerState -> "AC: ${if (state.isOn) "${state.temperature}°C, Power ${state.powerLevel}" else "Off"}"
    is TvState -> "TV: ${if (state.isOn) "Ch ${state.channel}, Vol ${state.volume}" else "Off"}"
    is SpeakerState -> "Speaker: ${if (state.isOn) "On, Vol ${state.volume}" else "Off"}"
    is LampState -> "Brightness: ${state.brightness}%"
    is DoorLockState -> "Lock: ${if (state.isLocked) "Locked" else "Unlocked"}"
    is CameraState -> "Camera: ${if (state.isRecording) "Recording" else "Idle"}"
    is MicrowaveState -> "Microwave: ${if (state.isRunning) "${state.timeLeft}s" else "Off"}"
    is SmartPlugState -> "Smart Plug: ${if (state.isOn) "On" else "Off"}"
    is ThermostatState -> "Thermostat: ${state.targetTemperature}°C"
}
