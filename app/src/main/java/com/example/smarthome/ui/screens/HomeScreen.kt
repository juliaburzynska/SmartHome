package com.example.smarthome.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.example.smarthome.R
import com.example.smarthome.model.Device
import com.example.smarthome.model.formatDeviceState
import com.example.smarthome.ui.viewModels.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel, navController: NavHostController) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val devices by viewModel.devices.collectAsState()

    // MK: może da się zapakować sprawy związane z permission w osobną funkcję?

    val hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            ActivityCompat.requestPermissions(
                (context as Activity),
                arrayOf(Manifest.permission.RECORD_AUDIO),
                0
            )
        }
    }

    LaunchedEffect(uiState.recognizedText) {
        if (uiState.recognizedText.isNotBlank()) {
            viewModel.onRecognizedTextChange(uiState.recognizedText)
        }
    }

    // MK - rozne screeny w zalenosci od orientacji można zaimplementować tak:
    //    val configuration = LocalConfiguration.current
    //    when (configuration.orientation) {
    //        Configuration.ORIENTATION_LANDSCAPE -> {
    //            HorizontalHomeScreen()
    //        }
    //        else -> {
    //            VerticalHomeScreen(  )
    //        }
    //    }

    Surface(
        modifier = Modifier.fillMaxSize(),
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

                // MK - zrobić ekstrakcję zgrupowanych elementów (przycisk dodawania + lista /  przycisk do mówienia),
                // które będą rozłożone na kolumny
                // do osobnych funkcji żeby nie powtarzać ich w Horizontal i Vertical screen
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 64.dp, bottom = 16.dp)
                )

                Button(onClick = { navController.navigate("add_device") }) {
                    Text(text = stringResource(id = R.string.add_device))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp * 4)
                ) {
                    if (devices.isEmpty()) {
                        NoDevicesPlaceholder()
                    } else {
                        DeviceList(devices = devices)
                    }
                }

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
                            color = if (uiState.isListening) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .clickable(enabled = hasPermission) {
                            if (!uiState.isListening) {
                                viewModel.startVoiceRecognition()
                            }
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

                Spacer(modifier = Modifier.height(48.dp))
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


// MK - jeśli plik robi się przydługi to można wyrzucić takie elementy jak lista urządzeń czy
// device item do osbnego pliku np. założyć paczkę ui.components i tam dodać plik devices

@Composable
private fun DeviceList(devices: List<Device>) {
    val itemHeight = 88.dp

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight * 4)
    ) {
        items(devices.size) { index ->
            val device = devices[index]
            DeviceItem(device = device)
        }
    }
}

@Composable
private fun DeviceItem(device: Device) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = device.type.getIcon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = device.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${device.room} • ${device.type.name.lowercase().replace("_", " ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = formatDeviceState(device.state),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun NoDevicesPlaceholder() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.no_devices),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
