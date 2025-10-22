package com.example.smarthome.model

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.smarthome.API.SmartHomeAPI
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceRepositoryTest {

    @MockK
    lateinit var deviceStateFactory: DeviceStateFactory

    @MockK
    lateinit var mockContext: Context

    @MockK
    lateinit var mockDataStore: DataStore<Preferences>

    @MockK
    lateinit var mockPreferences: Preferences

    private lateinit var repository: DeviceRepository

    @Before
    fun setup() {
        MockKAnnotations.init(this, relaxed = true)

        every { mockContext.getString(any()) } returns "mocked_string"
        every { mockContext.applicationContext } returns mockContext

        coEvery { mockDataStore.data } returns flowOf(mockPreferences)
        every { mockPreferences[stringPreferencesKey("devices_json")] } returns null
    }

    private fun createRepository(mockEngine: MockEngine): DeviceRepository {
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
        return DeviceRepository(
            context = mockContext,
            dataStore = mockDataStore,
            deviceStateFactory = deviceStateFactory,
            client = client
        )
    }

    @Test
    fun `loadDevices initializes empty list when no data is present`() = runTest {
        repository = createRepository(MockEngine { _ -> respond("{}", HttpStatusCode.OK) })
        val devices = repository.devices.first()
        assertTrue(devices.isEmpty())
    }

    @Test
    fun `addDevice adds device correctly`() = runTest {
        val type = DeviceType.LIGHT
        val fakeState = LightState()
        coEvery { deviceStateFactory.createState(type) } returns fakeState

        val mockEngine = MockEngine { request ->
            when (request.url.toString()) {
                "${SmartHomeAPI.BASE_URL}/addnewdevice" -> respond("{}", HttpStatusCode.OK)
                else -> error("Unexpected request: ${request.url}")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.addDevice("Lampka", "Salon", type)
        assertTrue(result.isSuccess)

        val devices = repository.devices.first()
        assertEquals(1, devices.size)
        with(devices.first()) {
            assertEquals("Lampka", name)
            assertEquals("Salon", room)
            assertEquals(type, this.type)
            assertEquals(fakeState, state)
        }
    }

    @Test
    fun `addDevice returns failure when network fails`() = runTest {
        val type = DeviceType.LIGHT
        coEvery { deviceStateFactory.createState(type) } returns LightState()

        val mockEngine = MockEngine { _ ->
            throw IOException("Network error")
        }

        repository = createRepository(mockEngine)

        val result = repository.addDevice("Lampka", "Salon", type)
        assertTrue(result.isFailure)
    }

    @Test
    fun `addDevice returns failure on 400 error`() = runTest {
        val type = DeviceType.LIGHT
        coEvery { deviceStateFactory.createState(type) } returns LightState()

        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/addnewdevice") {
                respond("Bad Request", HttpStatusCode.BadRequest)
            } else {
                error("Unexpected request")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.addDevice("Lampka", "Salon", type)
        assertTrue(result.isFailure)
    }

    @Test
    fun `addDevice returns failure on 409 error`() = runTest {
        val type = DeviceType.LIGHT
        coEvery { deviceStateFactory.createState(type) } returns LightState()

        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/addnewdevice") {
                respond("Conflict", HttpStatusCode.Conflict)
            } else {
                error("Unexpected request")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.addDevice("Lampka", "Salon", type)
        assertTrue(result.isFailure)
    }

    @Test
    fun `addDevice returns failure on server error`() = runTest {
        val type = DeviceType.LIGHT
        coEvery { deviceStateFactory.createState(type) } returns LightState()

        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/addnewdevice") {
                respond("Conflict", HttpStatusCode.InternalServerError)
            } else {
                error("Unexpected request")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.addDevice("Lampka", "Salon", type)
        assertTrue(result.isFailure)
    }

    @Test
    fun `addDevice returns failure on exception`() = runTest {
        val type = DeviceType.LIGHT
        coEvery { deviceStateFactory.createState(type) } returns LightState()

        val mockEngine = MockEngine { _ ->
            throw RuntimeException("Unexpected")
        }

        repository = createRepository(mockEngine)

        val result = repository.addDevice("Lampka", "Salon", type)
        assertTrue(result.isFailure)
    }

    @Test
    fun `refreshFromServer updates devices when server returns new data`() = runTest {
        val jsonString =
            """[{"name":"Fridge","room":"Kitchen","type":"fridge","state":{"stateType": "fridge", "isOn": false, "temperature": 4}}]"""

        val mockEngine = MockEngine { request ->
            when (request.url.toString()) {
                "${SmartHomeAPI.BASE_URL}/actualstates" -> {
                    respond(jsonString, HttpStatusCode.OK)
                }

                else -> error("Unexpected request: ${request.url}")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.refreshFromServer()
        assertTrue(result.isSuccess)

        advanceUntilIdle()

        val devices = repository.devices.first()
        assertEquals(1, devices.size)
        with(devices.first()) {
            assertEquals("Fridge", name)
            assertEquals("Kitchen", room)
            assertEquals(DeviceType.FRIDGE, type)
            assertTrue(state is FridgeState)
        }
    }

    @Test
    fun `refreshFromServer does not update when data is unchanged`() = runTest {
        val type = DeviceType.FRIDGE
        val state = FridgeState()
        coEvery { deviceStateFactory.createState(type) } returns state

        val addEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/addnewdevice") {
                respond("{}", HttpStatusCode.OK)
            } else {
                error("Unexpected request")
            }
        }
        repository = createRepository(addEngine)
        repository.addDevice("Fridge", "Kitchen", type)
        advanceUntilIdle()

        val jsonString =
            """[{"name":"Fridge","room":"Kitchen","type":"fridge","state":{"stateType": "fridge", "isOn": false, "temperature": 4}}]"""

        val refreshEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/actualstates") {
                respond(jsonString, HttpStatusCode.OK)
            } else {
                error("Unexpected request")
            }
        }

        repository = createRepository(refreshEngine)

        val result = repository.refreshFromServer()
        assertTrue(result.isSuccess)

        advanceUntilIdle()

        val devices = repository.devices.first()
        assertEquals(1, devices.size)
    }

    @Test
    fun `refreshFromServer returns failure on server error`() = runTest {
        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/actualstates") {
                respond("Conflict", HttpStatusCode.InternalServerError)
            } else {
                error("Unexpected request")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.refreshFromServer()
        assertTrue(result.isFailure)
    }

    @Test
    fun `refreshFromServer returns failure when network fails`() = runTest {
        val mockEngine = MockEngine { _ ->
            throw IOException("Network error")
        }

        repository = createRepository(mockEngine)

        val result = repository.refreshFromServer()
        assertTrue(result.isFailure)
    }

    @Test
    fun `refreshFromServer returns failure when JSON is invalid`() = runTest {
        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/actualstates") {
                respond("{invalid", HttpStatusCode.OK)
            } else {
                error("Unexpected request")
            }
        }

        repository = createRepository(mockEngine)

        val result = repository.refreshFromServer()
        assertTrue(result.isFailure)
    }

}