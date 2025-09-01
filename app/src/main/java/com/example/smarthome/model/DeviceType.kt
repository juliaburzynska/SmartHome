package com.example.smarthome.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Light
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Microwave
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.smarthome.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class DeviceType {
    @SerialName("light")
    LIGHT,

    @SerialName("washing_machine")
    WASHING_MACHINE,

    @SerialName("fridge")
    FRIDGE,

    @SerialName("heater")
    HEATER,

    @SerialName("air_conditioner")
    AIR_CONDITIONER,

    @SerialName("tv")
    TV,

    @SerialName("speaker")
    SPEAKER,

    @SerialName("lamp")
    LAMP,

    @SerialName("door_lock")
    DOOR_LOCK,

    @SerialName("camera")
    CAMERA,

    @SerialName("microwave")
    MICROWAVE,

    @SerialName("smart_plug")
    SMART_PLUG,

    @SerialName("thermostat")
    THERMOSTAT;

    fun getIcon(): ImageVector {
        return when (this) {
            LIGHT -> Icons.Default.Lightbulb
            WASHING_MACHINE -> Icons.Default.LocalLaundryService
            FRIDGE -> Icons.Default.Kitchen
            HEATER -> Icons.Default.Fireplace
            AIR_CONDITIONER -> Icons.Default.Air
            TV -> Icons.Default.Tv
            SPEAKER -> Icons.Default.Speaker
            LAMP -> Icons.Default.Light
            DOOR_LOCK -> Icons.Default.Lock
            CAMERA -> Icons.Default.Camera
            MICROWAVE -> Icons.Default.Microwave
            SMART_PLUG -> Icons.Default.Power
            THERMOSTAT -> Icons.Default.Thermostat
        }
    }

    @StringRes
    fun getDisplayNameRes(): Int = when (this) {
        LIGHT -> R.string.device_type_light
        WASHING_MACHINE -> R.string.device_type_washing_machine
        FRIDGE -> R.string.device_type_fridge
        HEATER -> R.string.device_type_heater
        AIR_CONDITIONER -> R.string.device_type_air_conditioner
        TV -> R.string.device_type_tv
        SPEAKER -> R.string.device_type_speaker
        LAMP -> R.string.device_type_lamp
        DOOR_LOCK -> R.string.device_type_door_lock
        CAMERA -> R.string.device_type_camera
        MICROWAVE -> R.string.device_type_microwave
        SMART_PLUG -> R.string.device_type_smart_plug
        THERMOSTAT -> R.string.device_type_thermostat
    }
}