package com.example.smarthome.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.rule.GrantPermissionRule
import com.example.smarthome.R
import com.example.smarthome.model.DeviceType
import com.example.smarthome.ui.viewModels.DeviceViewModel
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AddDeviceScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val permissionRule = GrantPermissionRule.grant("android.permission.RECORD_AUDIO")

    @MockK(relaxed = true)
    private lateinit var mockViewModel: DeviceViewModel

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    private val addNewDeviceText = context.getString(R.string.add_new_device)
    private val customNameLabel = context.getString(R.string.custom_name)
    private val roomLabel = context.getString(R.string.room)
    private val deviceTypeLabel = context.getString(R.string.device_type)
    private val selectTypeText = context.getString(R.string.select_type)
    private val addDeviceButtonText = context.getString(R.string.add_device)

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        coEvery { mockViewModel.addDevice(any(), any(), any()) } returns Result.success(Unit)
    }

    @Test
    fun displaysHeader() {
        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }
        composeTestRule.onNodeWithText(addNewDeviceText).assertIsDisplayed()
    }

    @Test
    fun displaysCustomNameField() {
        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }
        composeTestRule.onNodeWithText(customNameLabel).assertIsDisplayed()
        composeTestRule.onNodeWithTag("custom_name_field").assertIsDisplayed()
    }

    @Test
    fun displaysRoomField() {
        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }
        composeTestRule.onNodeWithText(roomLabel).assertIsDisplayed()
        composeTestRule.onNodeWithTag("room_field").assertIsDisplayed()
    }

    @Test
    fun displaysDeviceTypeDropdown() {
        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }
        composeTestRule.onNodeWithText(deviceTypeLabel).assertIsDisplayed()
        composeTestRule.onNodeWithText(selectTypeText).assertIsDisplayed()
    }

    @Test
    fun displaysAddDeviceButton() {
        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }
        composeTestRule.onNodeWithText(addDeviceButtonText).assertIsDisplayed()
        composeTestRule.onNodeWithTag("add_device_button").assertIsDisplayed()
    }

    @Test
    fun canEnterCustomNameAndRoom() {
        val testName = "Bedside Lamp"
        val testRoom = "Bedroom"

        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }

        composeTestRule.onNodeWithTag("custom_name_field").performTextInput(testName)
        composeTestRule.onNodeWithTag("room_field").performTextInput(testRoom)

        composeTestRule.onNodeWithTag("custom_name_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("room_field").assertIsDisplayed()
    }

    @Test
    fun canSelectDeviceType() {
        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }

        composeTestRule.onNodeWithText(selectTypeText).performClick()

        val lightText = context.getString(DeviceType.LIGHT.getDisplayNameRes())
        composeTestRule.onNodeWithText(lightText).performClick()

        composeTestRule.onNodeWithText(lightText).assertIsDisplayed()
    }

    @Test
    fun clickAddDeviceButton_callsViewModel_addDevice() {
        val testName = "Kitchen Light"
        val testRoom = "Kitchen"

        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }

        composeTestRule.onNodeWithTag("custom_name_field").performTextInput(testName)
        composeTestRule.onNodeWithTag("room_field").performTextInput(testRoom)

        composeTestRule.onNodeWithText(selectTypeText).performClick()
        val lightText = context.getString(DeviceType.LIGHT.getDisplayNameRes())
        composeTestRule.onNodeWithText(lightText).performClick()

        composeTestRule.onNodeWithTag("add_device_button").performClick()

        coVerify(exactly = 1) {
            mockViewModel.addDevice(testName, testRoom, DeviceType.LIGHT)
        }
    }

    @Test
    fun doesNotCallAddDeviceWhenCustomNameFieldIsEmpty() {
        val testRoom = "Kitchen"

        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }

        composeTestRule.onNodeWithTag("room_field").performTextInput(testRoom)

        composeTestRule.onNodeWithText(selectTypeText).performClick()
        val lightText = context.getString(DeviceType.LIGHT.getDisplayNameRes())
        composeTestRule.onNodeWithText(lightText).performClick()

        composeTestRule.onNodeWithTag("add_device_button").performClick()

        coVerify(exactly = 0) {
            mockViewModel.addDevice(any(), testRoom, DeviceType.LIGHT)
        }
    }

    @Test
    fun doesNotCallAddDeviceWhenRoomFieldIsEmpty() {
        val testName = "Kitchen Light"

        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }

        composeTestRule.onNodeWithTag("custom_name_field").performTextInput(testName)

        composeTestRule.onNodeWithText(selectTypeText).performClick()
        val lightText = context.getString(DeviceType.LIGHT.getDisplayNameRes())
        composeTestRule.onNodeWithText(lightText).performClick()

        composeTestRule.onNodeWithTag("add_device_button").performClick()

        coVerify(exactly = 0) {
            mockViewModel.addDevice(testName, any(), DeviceType.LIGHT)
        }
    }

    @Test
    fun doesNotCallAddDeviceDeviceTypeFieldIsEmpty() {
        val testName = "Kitchen Light"
        val testRoom = "Kitchen"

        composeTestRule.setContent {
            AddDeviceScreen(viewModel = mockViewModel, onDeviceAdded = {})
        }

        composeTestRule.onNodeWithTag("custom_name_field").performTextInput(testName)
        composeTestRule.onNodeWithTag("room_field").performTextInput(testRoom)

        composeTestRule.onNodeWithTag("add_device_button").performClick()

        coVerify(exactly = 0) {
            mockViewModel.addDevice(testName, testRoom, any())
        }
    }
}