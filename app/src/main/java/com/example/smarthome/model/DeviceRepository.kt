package com.example.smarthome.model

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.smarthome.API.NetworkModule
import com.example.smarthome.API.NetworkModule.client
import com.example.smarthome.R
import com.example.smarthome.util.collectInBackground
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "devices")

@Singleton
class DeviceRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val deviceStateFactory: DeviceStateFactory
) {
    private val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "stateType"
        serializersModule = SerializersModule {
            polymorphic(DeviceState::class) {
                subclass(LightState::class, LightState.serializer())
                subclass(WashingMachineState::class, WashingMachineState.serializer())
                subclass(FridgeState::class, FridgeState.serializer())
                subclass(HeaterState::class, HeaterState.serializer())
                subclass(AirConditionerState::class, AirConditionerState.serializer())
                subclass(TvState::class, TvState.serializer())
                subclass(SpeakerState::class, SpeakerState.serializer())
                subclass(LampState::class, LampState.serializer())
                subclass(DoorLockState::class, DoorLockState.serializer())
                subclass(CameraState::class, CameraState.serializer())
                subclass(MicrowaveState::class, MicrowaveState.serializer())
                subclass(SmartPlugState::class, SmartPlugState.serializer())
                subclass(ThermostatState::class, ThermostatState.serializer())
            }
        }
    }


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

    suspend fun addDevice(name: String, room: String, type: DeviceType): Result<Unit> {
        return try {
            client.post("${NetworkModule.BASE_URL}/addnewdevice") {
                contentType(ContentType.Application.Json)
                setBody(
                    mapOf(
                        "name" to name,
                        "room" to room,
                        "type" to type.name.lowercase()
                    )
                )
            }

            val initialState = deviceStateFactory.createState(type)
            val newDevice = Device(name, room, type, initialState)
            val updatedList = _devices.value + newDevice
            _devices.value = updatedList
            saveDevices(updatedList)

            Result.success(Unit)
        } catch (e: ClientRequestException) {
            val errorMessage = when (e.response.status.value) {
                400 -> context.getString(R.string.invalid_data)
                409 -> context.getString(R.string.device_already_exists)
                else -> context.getString(R.string.server_error)
            }
            Result.failure(Exception(errorMessage))
        } catch (e: ServerResponseException) {
            Result.failure(Exception(context.getString(R.string.server_error)))
        } catch (e: IOException) {
            Result.failure(Exception(context.getString(R.string.network_error)))
        } catch (e: Exception) {
            Result.failure(Exception(context.getString(R.string.unknown_error)))
        }
    }

    private suspend fun saveDevices(devices: List<Device>) {
        val jsonString = json.encodeToString(devices)
        context.dataStore.edit { preferences ->
            preferences[devicesKey] = jsonString
        }
    }

    suspend fun refreshFromServer(): Result<Unit> {
        return try {
            val response = client.get("${NetworkModule.BASE_URL}/actualstates")
            if (!response.status.isSuccess()) {
                return Result.failure(Exception(context.getString(R.string.server_error)))
            }

            val payload = response.bodyAsText()
            val remoteDevices: List<Device> = json.decodeFromString(payload)

            if (remoteDevices != _devices.value) {
                _devices.value = remoteDevices
                saveDevices(remoteDevices)
            }
            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(Exception(context.getString(R.string.network_error)))
        } catch (e: Exception) {
            Result.failure(Exception(context.getString(R.string.unknown_error)))
        }
    }
}

