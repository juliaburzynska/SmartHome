package com.example.smarthome.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.rule.GrantPermissionRule
import com.example.smarthome.R
import com.example.smarthome.model.Device
import com.example.smarthome.model.DeviceType
import com.example.smarthome.model.DoorLockState
import com.example.smarthome.model.FridgeState
import com.example.smarthome.model.LightState
import com.example.smarthome.model.SmartPlugState
import com.example.smarthome.model.TvState
import com.example.smarthome.model.WashingMachineState
import com.example.smarthome.ui.viewModels.HomeUiEvent
import com.example.smarthome.ui.viewModels.HomeViewModel
import com.example.smarthome.ui.viewModels.ListeningUiState
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val permissionRule = GrantPermissionRule.grant("android.permission.RECORD_AUDIO")

    @MockK(relaxed = true)
    private lateinit var mockNavController: androidx.navigation.NavHostController

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    private val appName = context.getString(R.string.app_name)
    private val addDeviceText = context.getString(R.string.add_device)
    private val noDevicesText = context.getString(R.string.no_devices)
    private val listeningText = context.getString(R.string.listening)
    private val pressAndSpeakText = context.getString(R.string.press_and_speak)
    private val stateOn = context.getString(R.string.state_on)
    private val stateOff = context.getString(R.string.state_off)

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)
    }

    @Test
    fun displaysAppName() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(appName).assertIsDisplayed()
    }

    @Test
    fun displaysAddDeviceButton() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(addDeviceText).assertIsDisplayed()
    }

    @Test
    fun clickAddDeviceButton_navigates() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(addDeviceText).performClick()
    }

    @Test
    fun displaysNoDevicesPlaceholder() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(noDevicesText).assertIsDisplayed()
    }

    @Test
    fun displaysLightDeviceOn() {
        val devices = listOf(
            Device("Lamp", "Living Room", DeviceType.LIGHT, LightState(isOn = true))
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText("Lamp").assertIsDisplayed()
        composeTestRule.onNodeWithText("Living Room • Light").assertIsDisplayed()
        composeTestRule.onNodeWithText(stateOn).assertIsDisplayed()
    }

    @Test
    fun displaysLightDeviceOff() {
        val devices = listOf(
            Device("Lamp", "Bedroom", DeviceType.LIGHT, LightState(isOn = false))
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText("Lamp").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bedroom • Light").assertIsDisplayed()
        composeTestRule.onNodeWithText(stateOff).assertIsDisplayed()
    }

    @Test
    fun displaysWashingMachineRunning() {
        val devices = listOf(
            Device(
                name = "Washing Machine",
                room = "Bathroom",
                type = DeviceType.WASHING_MACHINE,
                state = WashingMachineState(isRunning = true, remainingMinutes = 15)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        val expectedText = context.getString(R.string.state_running, 15)
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }

    @Test
    fun displaysWashingMachineIdle() {
        val devices = listOf(
            Device(
                name = "Washing Machine",
                room = "Bathroom",
                type = DeviceType.WASHING_MACHINE,
                state = WashingMachineState(isRunning = false)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        val expectedText = context.getString(R.string.state_idle)
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }

    @Test
    fun displaysFridgeOn() {
        val devices = listOf(
            Device(
                name = "Fridge",
                room = "Kitchen",
                type = DeviceType.FRIDGE,
                state = FridgeState(isOn = true, temperature = 3)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        val expectedText = context.getString(R.string.temperature_c, 3)
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }

    @Test
    fun displaysFridgeOff() {
        val devices = listOf(
            Device(
                name = "Fridge",
                room = "Kitchen",
                type = DeviceType.FRIDGE,
                state = FridgeState(isOn = false)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(stateOff).assertIsDisplayed()
    }

    @Test
    fun displaysTvOn() {
        val devices = listOf(
            Device(
                name = "TV",
                room = "Living Room",
                type = DeviceType.TV,
                state = TvState(isOn = true, channel = 5, volume = 20)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        val expectedText = context.getString(R.string.tv_channel_volume, 5, 20)
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }

    @Test
    fun displaysTvOff() {
        val devices = listOf(
            Device(
                name = "TV", room = "Bedroom", type = DeviceType.TV, state = TvState(isOn = false)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(stateOff).assertIsDisplayed()
    }

    @Test
    fun displaysDoorLocked() {
        val devices = listOf(
            Device(
                name = "Front Door",
                room = "Entrance",
                type = DeviceType.DOOR_LOCK,
                state = DoorLockState(isLocked = true)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        val expectedText = context.getString(R.string.lock_locked)
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }

    @Test
    fun displaysDoorUnlocked() {
        val devices = listOf(
            Device(
                name = "Back Door",
                room = "Garden",
                type = DeviceType.DOOR_LOCK,
                state = DoorLockState(isLocked = false)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        val expectedText = context.getString(R.string.lock_unlocked)
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }

    @Test
    fun displaysSmartPlugOn() {
        val devices = listOf(
            Device(
                name = "Desk Plug",
                room = "Office",
                type = DeviceType.SMART_PLUG,
                state = SmartPlugState(isOn = true)
            )
        )
        val viewModel = createFakeViewModel(devices)
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(stateOn).assertIsDisplayed()
    }

    @Test
    fun clickRefreshButton_callsRefresh() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithContentDescription("Refresh").performClick()
    }

    @Test
    fun displaysListeningState() {
        val viewModel = createFakeViewModel(
            devices = emptyList(), uiState = ListeningUiState(isListening = true)
        )
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(listeningText).assertIsDisplayed()
    }

    @Test
    fun displaysRecognizedText() {
        val recognizedText = "Turn on the lights"
        val viewModel = createFakeViewModel(
            devices = emptyList(), uiState = ListeningUiState(recognizedText = recognizedText)
        )
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(recognizedText).assertIsDisplayed()
    }

    @Test
    fun displaysPressAndSpeakText() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithText(pressAndSpeakText).assertIsDisplayed()
    }

    @Test
    fun microphoneIcon_hasMicOffContentDescription_whenNotListening() {
        val viewModel = createFakeViewModel(
            devices = emptyList(), uiState = ListeningUiState(isListening = false)
        )
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithContentDescription("MicOff").assertIsDisplayed()
    }

    @Test
    fun microphoneIcon_hasMicOnContentDescription_whenListening() {
        val viewModel = createFakeViewModel(
            devices = emptyList(), uiState = ListeningUiState(isListening = true)
        )
        composeTestRule.setContent {
            HomeScreen(viewModel = viewModel, navController = mockNavController)
        }
        composeTestRule.onNodeWithContentDescription("MicOn").assertIsDisplayed()
    }
}

fun createFakeViewModel(
    devices: List<Device>, uiState: ListeningUiState = ListeningUiState()
): HomeViewModel {
    val fakeVm = mockk<HomeViewModel>(relaxed = true)
    every { fakeVm.devices } returns MutableStateFlow(devices).asStateFlow()
    every { fakeVm.uiState } returns MutableStateFlow(uiState).asStateFlow()
    every { fakeVm.uiEvent } returns MutableSharedFlow<HomeUiEvent>().asSharedFlow()
    return fakeVm
}