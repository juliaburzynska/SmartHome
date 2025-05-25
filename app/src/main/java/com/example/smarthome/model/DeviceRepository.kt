package com.example.smarthome.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor() {
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> get() = _devices


    fun addDevice(name: String, room: String, type: DeviceType): Boolean {
        if (_devices.value.any { it.name == name && it.room == room }) {
            return false
        }

        val newDevice = Device(
            name = name,
            room = room,
            type = type,
            icon = type.icon
        )

        _devices.value += newDevice
        return true
    }
}