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
import kotlinx.serialization.Serializable

@Serializable
enum class DeviceType(val serialName: String) {
    LIGHT("light"),
    WASHING_MACHINE("washing_machine"),
    FRIDGE("fridge"),
    HEATER("heater"),
    AIR_CONDITIONER("air_conditioner"),
    TV("tv"),
    SPEAKER("speaker"),
    LAMP("lamp"),
    DOOR_LOCK("door_lock"),
    CAMERA("camera"),
    MICROWAVE("microwave"),
    SMART_PLUG("smart_plug"),
    THERMOSTAT("thermostat");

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