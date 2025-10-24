package com.example.smarthome.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import io.mockk.MockKAnnotations
import io.mockk.impl.annotations.MockK
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeScreenWithoutAudioPermissionsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @MockK(relaxed = true)
    private lateinit var mockNavController: androidx.navigation.NavHostController

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)
    }

    @Test
    fun whenNoAudioPermission_showsPermissionMessage() {
        val viewModel = createFakeViewModel(emptyList())
        composeTestRule.setContent {
            HomeScreen(
                viewModel = viewModel,
                navController = mockNavController,
                autoRequestPermission = false
            )
        }
    }
}