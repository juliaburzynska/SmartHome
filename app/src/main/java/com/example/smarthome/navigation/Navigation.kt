package com.example.smarthome.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.smarthome.ui.mymodel.RecordingScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph

@Composable
fun Navigation(navController: NavHostController = rememberNavController()) {
    val navGraph = navController.createGraph(startDestination = "recording") {
        composable("recording") {
            RecordingScreen(viewModel = hiltViewModel())
        }
    }
    NavHost(navController = navController, graph = navGraph)
}

