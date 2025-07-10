package com.example.smarthome.model


// MK jak mówiłem zamknąć za abstrakcją np.

interface DeviceStateFactory{
    fun createState(type: DeviceType): DeviceState
}

class InitialDeviceStateFactory : DeviceStateFactory{
    override fun createState(type: DeviceType): DeviceState = when (type) {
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

// MK - dodałem plik Appmodule w nowej paczce di. Tam znajduje się funkcja provide..Factory, która
// mówi jaki typ factory ma zostać wstrzyknięty jak potrzeba DeviceStateFactory.
// Jeśli trzeba będzie zmienić to tam


