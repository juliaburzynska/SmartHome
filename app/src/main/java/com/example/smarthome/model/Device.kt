package com.example.smarthome.model

import androidx.compose.ui.graphics.vector.ImageVector

data class Device(
    val name: String,
    val room: String,
    val type: DeviceType,
    val icon: ImageVector
)