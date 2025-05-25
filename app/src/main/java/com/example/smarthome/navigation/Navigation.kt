package com.example.smarthome.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import com.example.smarthome.ui.screens.AddDeviceScreen
import com.example.smarthome.ui.screens.HomeScreen
import com.example.smarthome.ui.viewModels.DeviceViewModel

@Composable
fun Navigation(navController: NavHostController = rememberNavController()) {
    val navGraph = navController.createGraph(startDestination = "home") {
        composable("home") {
            HomeScreen(viewModel = hiltViewModel(), navController = navController)
        }
        composable("add_device") {
            AddDeviceScreen(viewModel = hiltViewModel<DeviceViewModel>()) {
                navController.popBackStack()
            }
        }
    }
    NavHost(navController = navController, graph = navGraph)
}

