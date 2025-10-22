package com.example.smarthome.ui.screens

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import com.example.smarthome.R
import com.example.smarthome.ui.components.AddDeviceSection
import com.example.smarthome.ui.components.DeviceListSection
import com.example.smarthome.ui.permissions.RememberAudioPermissionState
import com.example.smarthome.ui.viewModels.HomeUiEvent
import com.example.smarthome.ui.viewModels.HomeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun HomeScreen(viewModel: HomeViewModel, navController: NavHostController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            val message = when (event) {
                HomeUiEvent.CommandSentSuccess -> R.string.command_sent_successfully
                HomeUiEvent.CommandSendFailedNetwork -> R.string.command_send_failed_network
                HomeUiEvent.CommandSendFailedServer -> R.string.command_send_failed_server
                HomeUiEvent.CommandSendFailedUnknown -> R.string.command_send_failed_unknown
                HomeUiEvent.RefreshFailed -> R.string.network_error
            }
            Toast.makeText(context, context.getString(message), Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                viewModel.refreshDevicesOnce()
                delay(30_000)
            }
        }
    }

    when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> {
            HorizontalHomeScreen(viewModel = viewModel, navController = navController)
        }

        else -> {
            VerticalHomeScreen(viewModel = viewModel, navController = navController)
        }
    }
}

@Composable
private fun VerticalHomeScreen(viewModel: HomeViewModel, navController: NavHostController) {
    val uiState by viewModel.uiState.collectAsState()
    val devices by viewModel.devices.collectAsState()
    var hasPermission by remember { mutableStateOf(false) }

    RememberAudioPermissionState(
        onPermissionGranted = { hasPermission = true },
        onPermissionDenied = { hasPermission = false }
    )

    LaunchedEffect(uiState.recognizedText) {
        if (uiState.recognizedText.isNotBlank()) {
            viewModel.onRecognizedTextChange(uiState.recognizedText)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.navigationBars)
                    .union(WindowInsets.displayCutout)
            ),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppHeader(topPadding = 64.dp)
                AddDeviceSection { navController.navigate("add_device") }
                IconButton(onClick = { viewModel.refreshDevicesOnce() }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
                }
                DeviceListSection(devices = devices)
                VoiceInputSection(
                    isListening = uiState.isListening,
                    hasPermission = hasPermission,
                    onMicClick = { viewModel.startVoiceRecognition() }
                )
            }

            if (uiState.isListening || uiState.recognizedText.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp)
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.recognizedText.ifEmpty { stringResource(id = R.string.listening) },
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalHomeScreen(viewModel: HomeViewModel, navController: NavHostController) {
    val uiState by viewModel.uiState.collectAsState()
    val devices by viewModel.devices.collectAsState()
    var hasPermission by remember { mutableStateOf(false) }

    RememberAudioPermissionState(
        onPermissionGranted = { hasPermission = true },
        onPermissionDenied = { hasPermission = false }
    )

    LaunchedEffect(uiState.recognizedText) {
        if (uiState.recognizedText.isNotBlank()) {
            viewModel.onRecognizedTextChange(uiState.recognizedText)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.navigationBars)
                    .union(WindowInsets.displayCutout)
            ),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppHeader()
                AddDeviceSection { navController.navigate("add_device") }
                IconButton(onClick = { viewModel.refreshDevicesOnce() }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
                }
                DeviceListSection(devices = devices)
            }

            Spacer(modifier = Modifier.width(32.dp))

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.press_and_speak),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .background(
                            color = if (uiState.isListening) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .clickable(enabled = hasPermission) {
                            viewModel.startVoiceRecognition()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (uiState.isListening) Icons.Filled.Mic else Icons.Filled.MicOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(72.dp)
                    )
                }

                if (uiState.isListening || uiState.recognizedText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.recognizedText.ifEmpty { stringResource(id = R.string.listening) },
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun AppHeader(topPadding: Dp = 16.dp) {
    Text(
        text = stringResource(id = R.string.app_name),
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = topPadding, bottom = 8.dp)
    )
}

@Composable
private fun VoiceInputSection(
    isListening: Boolean,
    hasPermission: Boolean,
    onMicClick: () -> Unit
) {
    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = stringResource(id = R.string.press_and_speak),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    Box(
        modifier = Modifier
            .size(160.dp)
            .background(
                color = if (isListening) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
                shape = CircleShape
            )
            .clickable(enabled = hasPermission) {
                onMicClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isListening) Icons.Filled.Mic else Icons.Filled.MicOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(72.dp)
        )
        if (!hasPermission) {
            Text(
                text = stringResource(id = R.string.mic_permissions),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(48.dp))
}
