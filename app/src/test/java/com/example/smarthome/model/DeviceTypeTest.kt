package com.example.smarthome.model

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
import com.example.smarthome.R
import junit.framework.TestCase.assertEquals
import org.junit.Test

class DeviceTypeTest {

    @Test
    fun `getIcon returns correct icon for each DeviceType`() {
        assertEquals(Icons.Default.Lightbulb, DeviceType.LIGHT.getIcon())
        assertEquals(Icons.Default.LocalLaundryService, DeviceType.WASHING_MACHINE.getIcon())
        assertEquals(Icons.Default.Kitchen, DeviceType.FRIDGE.getIcon())
        assertEquals(Icons.Default.Fireplace, DeviceType.HEATER.getIcon())
        assertEquals(Icons.Default.Air, DeviceType.AIR_CONDITIONER.getIcon())
        assertEquals(Icons.Default.Tv, DeviceType.TV.getIcon())
        assertEquals(Icons.Default.Speaker, DeviceType.SPEAKER.getIcon())
        assertEquals(Icons.Default.Light, DeviceType.LAMP.getIcon())
        assertEquals(Icons.Default.Lock, DeviceType.DOOR_LOCK.getIcon())
        assertEquals(Icons.Default.Camera, DeviceType.CAMERA.getIcon())
        assertEquals(Icons.Default.Microwave, DeviceType.MICROWAVE.getIcon())
        assertEquals(Icons.Default.Power, DeviceType.SMART_PLUG.getIcon())
        assertEquals(Icons.Default.Thermostat, DeviceType.THERMOSTAT.getIcon())
    }

    @Test
    fun `getDisplayNameRes returns correct string resource ID for each DeviceType`() {
        assertEquals(R.string.device_type_light, DeviceType.LIGHT.getDisplayNameRes())
        assertEquals(
            R.string.device_type_washing_machine,
            DeviceType.WASHING_MACHINE.getDisplayNameRes()
        )
        assertEquals(R.string.device_type_fridge, DeviceType.FRIDGE.getDisplayNameRes())
        assertEquals(R.string.device_type_heater, DeviceType.HEATER.getDisplayNameRes())
        assertEquals(
            R.string.device_type_air_conditioner,
            DeviceType.AIR_CONDITIONER.getDisplayNameRes()
        )
        assertEquals(R.string.device_type_tv, DeviceType.TV.getDisplayNameRes())
        assertEquals(R.string.device_type_speaker, DeviceType.SPEAKER.getDisplayNameRes())
        assertEquals(R.string.device_type_lamp, DeviceType.LAMP.getDisplayNameRes())
        assertEquals(R.string.device_type_door_lock, DeviceType.DOOR_LOCK.getDisplayNameRes())
        assertEquals(R.string.device_type_camera, DeviceType.CAMERA.getDisplayNameRes())
        assertEquals(R.string.device_type_microwave, DeviceType.MICROWAVE.getDisplayNameRes())
        assertEquals(R.string.device_type_smart_plug, DeviceType.SMART_PLUG.getDisplayNameRes())
        assertEquals(R.string.device_type_thermostat, DeviceType.THERMOSTAT.getDisplayNameRes())
    }
}