package com.example.smarthome.model

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.smarthome.util.collectInBackground
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "devices")

@Singleton
class DeviceRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val devicesKey = stringPreferencesKey("devices_json")

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> get() = _devices

    init {
        loadDevices()
    }

    private fun loadDevices() {
        context.dataStore.data.map { preferences ->
            preferences[devicesKey]
        }.map { jsonString ->
            jsonString?.let { json.decodeFromString<List<Device>>(it) } ?: emptyList()
        }.collectInBackground { loaded ->
            _devices.value = loaded
        }
    }

    suspend fun addDevice(name: String, room: String, type: DeviceType): Boolean {
        if (_devices.value.any { it.name == name && it.room == room }) {
            return false
        }

        val newDevice = Device(name, room, type)
        val updatedList = _devices.value + newDevice
        _devices.value = updatedList
        saveDevices(updatedList)
        return true
    }

    private suspend fun saveDevices(devices: List<Device>) {
        val jsonString = json.encodeToString(devices)
        context.dataStore.edit { preferences ->
            preferences[devicesKey] = jsonString
        }
    }
}

