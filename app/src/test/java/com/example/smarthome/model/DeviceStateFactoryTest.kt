package com.example.smarthome.model

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InitialDeviceStateFactoryTest {

    private val factory = InitialDeviceStateFactory()

    @Test
    fun `createState returns LightState for LIGHT`() {
        val state = factory.createState(DeviceType.LIGHT)
        assertTrue(state is LightState)
    }

    @Test
    fun `createState returns WashingMachineState for WASHING_MACHINE`() {
        val state = factory.createState(DeviceType.WASHING_MACHINE)
        assertTrue(state is WashingMachineState)
    }

    @Test
    fun `createState returns FridgeState for FRIDGE`() {
        val state = factory.createState(DeviceType.FRIDGE)
        assertTrue(state is FridgeState)
    }

    @Test
    fun `createState returns HeaterState for HEATER`() {
        val state = factory.createState(DeviceType.HEATER)
        assertTrue(state is HeaterState)
    }

    @Test
    fun `createState returns AirConditionerState for AIR_CONDITIONER`() {
        val state = factory.createState(DeviceType.AIR_CONDITIONER)
        assertTrue(state is AirConditionerState)
    }

    @Test
    fun `createState returns TvState for TV`() {
        val state = factory.createState(DeviceType.TV)
        assertTrue(state is TvState)
    }

    @Test
    fun `createState returns SpeakerState for SPEAKER`() {
        val state = factory.createState(DeviceType.SPEAKER)
        assertTrue(state is SpeakerState)
    }

    @Test
    fun `createState returns LampState for LAMP`() {
        val state = factory.createState(DeviceType.LAMP)
        assertTrue(state is LampState)
    }

    @Test
    fun `createState returns DoorLockState for DOOR_LOCK`() {
        val state = factory.createState(DeviceType.DOOR_LOCK)
        assertTrue(state is DoorLockState)
    }

    @Test
    fun `createState returns CameraState for CAMERA`() {
        val state = factory.createState(DeviceType.CAMERA)
        assertTrue(state is CameraState)
    }

    @Test
    fun `createState returns MicrowaveState for MICROWAVE`() {
        val state = factory.createState(DeviceType.MICROWAVE)
        assertTrue(state is MicrowaveState)
    }

    @Test
    fun `createState returns SmartPlugState for SMART_PLUG`() {
        val state = factory.createState(DeviceType.SMART_PLUG)
        assertTrue(state is SmartPlugState)
    }

    @Test
    fun `createState returns ThermostatState for THERMOSTAT`() {
        val state = factory.createState(DeviceType.THERMOSTAT)
        assertTrue(state is ThermostatState)
    }

    @Test
    fun `createState handles all DeviceType values`() {
        for (type in DeviceType.entries) {
            val state = factory.createState(type)
            assertNotNull("No state created for $type", state)
        }
    }
}