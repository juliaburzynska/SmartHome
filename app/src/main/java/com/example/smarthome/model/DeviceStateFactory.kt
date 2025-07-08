package com.example.smarthome.model

object DeviceStateFactory {
    fun createInitialState(type: DeviceType): DeviceState = when (type) {
        DeviceType.LIGHT -> LightState()
        DeviceType.WASHING_MACHINE -> WashingMachineState()
        DeviceType.FRIDGE -> FridgeState()
        DeviceType.HEATER -> HeaterState()
        DeviceType.AIR_CONDITIONER -> AirConditionerState()
        DeviceType.TV -> TvState()
        DeviceType.SPEAKER -> SpeakerState()
        DeviceType.LAMP -> LampState()
        DeviceType.DOOR_LOCK -> DoorLockState()
        DeviceType.CAMERA -> CameraState()
        DeviceType.MICROWAVE -> MicrowaveState()
        DeviceType.SMART_PLUG -> SmartPlugState()
        DeviceType.THERMOSTAT -> ThermostatState()
    }
}

