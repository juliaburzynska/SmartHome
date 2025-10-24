package com.example.smarthome.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.pressBack
import androidx.test.rule.GrantPermissionRule
import com.example.smarthome.MainActivity
import com.example.smarthome.R
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class NavigationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val permissionRule = GrantPermissionRule.grant("android.permission.RECORD_AUDIO")

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    private val appName = context.getString(R.string.app_name)
    private val addDeviceText = context.getString(R.string.add_device)
    private val addNewDeviceText = context.getString(R.string.add_new_device)

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun homeScreen_isDisplayedOnLaunch() {
        composeTestRule.onNodeWithText(appName).assertIsDisplayed()
    }

    @Test
    fun navigateToAddDeviceScreen() {
        composeTestRule.onNodeWithText(addDeviceText).assertIsDisplayed()

        composeTestRule.onNodeWithText(addDeviceText).performClick()

        composeTestRule.onNodeWithText(addNewDeviceText).assertIsDisplayed()
    }

    @Test
    fun addDeviceScreen_navigatesBackToHome_onBackPressed() {
        composeTestRule.onNodeWithText(addDeviceText).performClick()
        composeTestRule.onNodeWithText(addNewDeviceText).assertIsDisplayed()
        pressBack()
        composeTestRule.onNodeWithText(appName).assertIsDisplayed()
    }
}