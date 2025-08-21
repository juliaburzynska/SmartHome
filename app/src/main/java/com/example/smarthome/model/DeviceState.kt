package com.example.smarthome.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.smarthome.R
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
    val isOn: Boolean = false,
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
    val isOn: Boolean = false,
    val targetTemperature: Int = 21,
    val isHeating: Boolean = false
) : DeviceState

@Composable
fun formatDeviceState(state: DeviceState): String {
    val context = LocalContext.current

    return when (state) {
        is LightState -> {
            if (state.isOn) {
                context.getString(R.string.state_on)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is WashingMachineState -> {
            if (state.isRunning) {
                context.getString(R.string.state_running, state.remainingMinutes)
            } else {
                context.getString(R.string.state_idle)
            }
        }

        is FridgeState -> {
            if (state.isOn) {
                context.getString(R.string.temperature_c, state.temperature)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is HeaterState -> {
            if (state.isOn) {
                context.getString(R.string.heating_to_c, state.temperature)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is AirConditionerState -> {
            if (state.isOn) {
                context.getString(R.string.ac_status_power, state.temperature, state.powerLevel)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is TvState -> {
            if (state.isOn) {
                context.getString(R.string.tv_channel_volume, state.channel, state.volume)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is SpeakerState -> {
            if (state.isOn) {
                context.getString(R.string.speaker_volume, state.volume)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is LampState -> {
            if (state.isOn) {
                context.getString(R.string.brightness_percent, state.brightness)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is DoorLockState -> {
            if (state.isLocked) {
                context.getString(R.string.lock_locked)
            } else {
                context.getString(R.string.lock_unlocked)
            }
        }

        is CameraState -> {
            if (state.isRecording) {
                context.getString(R.string.camera_recording)
            } else {
                context.getString(R.string.camera_idle)
            }
        }

        is MicrowaveState -> {
            if (state.isRunning) {
                context.getString(R.string.microwave_running, state.timeLeft)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is SmartPlugState -> {
            if (state.isOn) {
                context.getString(R.string.state_on)
            } else {
                context.getString(R.string.state_off)
            }
        }

        is ThermostatState -> {
            if (state.isOn) {
                context.getString(R.string.thermostat_status, state.targetTemperature)
            } else {
                context.getString(R.string.state_off)
            }
        }
    }
}