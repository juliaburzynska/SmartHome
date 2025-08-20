package com.example.smarthome.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.smarthome.R
import com.example.smarthome.model.DeviceType
import com.example.smarthome.ui.viewModels.DeviceViewModel
import kotlinx.coroutines.launch


// MK - jeśli Pani chce zrobić różnicowanie vertical/horizontal również tutaj to trzeba będzie
// zrobić podobny refactoring co na home screen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDeviceScreen(viewModel: DeviceViewModel, onDeviceAdded: () -> Unit) {
    var selectedType by remember { mutableStateOf<DeviceType?>(null) }
    var customName by remember { mutableStateOf(TextFieldValue("")) }
    var room by remember { mutableStateOf(TextFieldValue("")) }
    var errorMessage by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    var expanded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val deviceAddedText = stringResource(id = R.string.device_added)
    val deviceExistsText = stringResource(id = R.string.device_already_exists)
    val fillAllFieldsText = stringResource(id = R.string.fill_all_fields)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
        {
            Text(
                text = stringResource(id = R.string.add_new_device),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text(text = stringResource(id = R.string.custom_name)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = room,
                onValueChange = { room = it },
                label = { Text(text = stringResource(id = R.string.room)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    readOnly = true,
                    value = selectedType?.let { stringResource(it.getDisplayNameRes()) }
                        ?: stringResource(id = R.string.select_type),
                    onValueChange = {},
                    label = { Text(text = stringResource(id = R.string.device_type)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DeviceType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(text = stringResource(type.getDisplayNameRes())) },
                            onClick = {
                                selectedType = type
                                expanded = false
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        if (selectedType != null && customName.text.isNotBlank() && room.text.isNotBlank()) {
                            val success =
                                viewModel.addDevice(customName.text, room.text, selectedType!!)
                            if (success) {
                                Toast.makeText(context, deviceAddedText, Toast.LENGTH_SHORT).show()
                                onDeviceAdded()
                            } else {
                                errorMessage = deviceExistsText
                            }
                        } else {
                            errorMessage = fillAllFieldsText
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.add_device))
            }

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}