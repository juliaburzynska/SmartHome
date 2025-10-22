package com.example.smarthome.ui.viewModels

import com.example.smarthome.API.SmartHomeAPI
import com.example.smarthome.data.VoiceRecognizer
import com.example.smarthome.model.Device
import com.example.smarthome.model.DeviceRepository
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
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @MockK
    private lateinit var mockVoiceRecognizer: VoiceRecognizer

    @MockK
    private lateinit var mockDeviceRepository: DeviceRepository

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        MockKAnnotations.init(this, relaxed = true)

        val devicesFlow = MutableStateFlow(emptyList<Device>())
        every { mockDeviceRepository.devices } returns devicesFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(mockEngine: MockEngine): HomeViewModel {
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
        return HomeViewModel(
            voiceRecognizer = mockVoiceRecognizer,
            deviceRepository = mockDeviceRepository,
            client = client
        )
    }

    @Test
    fun `refreshDevicesOnce emits RefreshFailed on repository failure`() = runTest {
        coEvery { mockDeviceRepository.refreshFromServer() } returns Result.failure(Exception("Test error"))
        viewModel = HomeViewModel(mockVoiceRecognizer, mockDeviceRepository)

        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.refreshDevicesOnce()

        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }
        job.cancel()

        assertEquals(1, events.size)
        assertTrue(events[0] is HomeUiEvent.RefreshFailed)
    }

    @Test
    fun `refreshDevicesOnce emits no event on repository success`() = runTest {
        coEvery { mockDeviceRepository.refreshFromServer() } returns Result.success(Unit)
        viewModel = HomeViewModel(mockVoiceRecognizer, mockDeviceRepository)

        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.refreshDevicesOnce()

        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }
        job.cancel()

        assertTrue(events.isEmpty())
    }

    @Test
    fun `onRecognizedTextChange sends command and emits CommandSentSuccess on 200`() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.toString()) {
                "${SmartHomeAPI.BASE_URL}/recognize" -> respond("{}", HttpStatusCode.OK)
                else -> error("Unexpected request: ${request.url}")
            }
        }
        viewModel = createViewModel(mockEngine)
        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onRecognizedTextChange("turn on light")

        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }

        job.cancel()

        assertEquals(1, events.size)
        assertTrue(events[0] is HomeUiEvent.CommandSentSuccess)
    }

    @Test
    fun `onRecognizedTextChange emits CommandSendFailedNetwork on 400`() = runTest {
        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/recognize") {
                respond("Bad Request", HttpStatusCode.BadRequest)
            } else {
                error("Unexpected request")
            }
        }
        viewModel = createViewModel(mockEngine)

        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onRecognizedTextChange("turn on light")
        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }
        job.cancel()

        assertEquals(1, events.size)
        assertTrue(events[0] is HomeUiEvent.CommandSendFailedNetwork)
    }

    @Test
    fun `onRecognizedTextChange emits CommandSendFailedServer on 500`() = runTest {
        val mockEngine = MockEngine { request ->
            if (request.url.toString() == "${SmartHomeAPI.BASE_URL}/recognize") {
                respond("Internal Error", HttpStatusCode.InternalServerError)
            } else {
                error("Unexpected request")
            }
        }
        viewModel = createViewModel(mockEngine)

        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onRecognizedTextChange("turn on light")
        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }
        job.cancel()

        assertEquals(1, events.size)
        assertTrue(events[0] is HomeUiEvent.CommandSendFailedServer)
    }

    @Test
    fun `onRecognizedTextChange emits CommandSendFailedNetwork on UnknownHostException`() =
        runTest {
            val mockEngine = MockEngine { _ ->
                throw java.net.UnknownHostException("No network")
            }
            viewModel = createViewModel(mockEngine)

            val events = mutableListOf<HomeUiEvent>()
            val job = launch {
                viewModel.uiEvent.collect { events.add(it) }
            }

            viewModel.onRecognizedTextChange("turn on light")

            val timeout = 100L
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < timeout) {
                if (events.isNotEmpty()) break
                delay(10)
            }
            job.cancel()

            assertEquals(1, events.size)
            assertTrue(events[0] is HomeUiEvent.CommandSendFailedNetwork)
        }

    @Test
    fun `onRecognizedTextChange emits CommandSendFailedNetwork on SocketTimeoutException`() =
        runTest {
            val mockEngine = MockEngine { _ ->
                throw java.net.SocketTimeoutException("Timeout")
            }

            viewModel = createViewModel(mockEngine)

            val events = mutableListOf<HomeUiEvent>()
            val job = launch {
                viewModel.uiEvent.collect { events.add(it) }
            }

            viewModel.onRecognizedTextChange("turn on light")

            val timeout = 100L
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < timeout) {
                if (events.isNotEmpty()) break
                delay(10)
            }

            job.cancel()

            assertEquals(1, events.size)
            assertTrue(events[0] is HomeUiEvent.CommandSendFailedNetwork)
        }


    @Test
    fun `onRecognizedTextChange emits CommandSendFailedUnknown on generic exception`() = runTest {
        val mockEngine = MockEngine { _ ->
            throw RuntimeException("Unexpected")
        }
        viewModel = createViewModel(mockEngine)

        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onRecognizedTextChange("turn on light")

        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }
        job.cancel()

        assertEquals(1, events.size)
        assertTrue(events[0] is HomeUiEvent.CommandSendFailedUnknown)
    }

    @Test
    fun `onRecognizedTextChange does nothing when text is blank`() = runTest {
        viewModel = HomeViewModel(mockVoiceRecognizer, mockDeviceRepository)

        val events = mutableListOf<HomeUiEvent>()
        val job = launch {
            viewModel.uiEvent.collect { events.add(it) }
        }

        viewModel.onRecognizedTextChange("")
        viewModel.onRecognizedTextChange("   ")

        val timeout = 100L
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeout) {
            if (events.isNotEmpty()) break
            delay(10)
        }
        job.cancel()

        assertTrue(events.isEmpty())
    }

    @Test
    fun `startVoiceRecognition calls voiceRecognizer with uiState flow`() {
        viewModel = HomeViewModel(mockVoiceRecognizer, mockDeviceRepository)
        viewModel.startVoiceRecognition()
        verify { mockVoiceRecognizer.startVoiceRecognition(any()) }
    }
}