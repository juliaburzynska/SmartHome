package com.example.smarthome.model

import kotlinx.serialization.Serializable

@Serializable
data class Device(
    val name: String,
    val room: String,
    val type: DeviceType,
    val state: DeviceState
)