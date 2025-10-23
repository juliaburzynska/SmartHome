package com.example.smarthome.ui.screens

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.smarthome.R
import com.example.smarthome.model.DeviceType
import com.example.smarthome.ui.viewModels.DeviceViewModel
import kotlinx.coroutines.launch

@Composable
fun AddDeviceScreen(viewModel: DeviceViewModel, onDeviceAdded: () -> Unit) {

    val deviceTypeSaver: Saver<DeviceType?, String> = Saver(
        save = { it?.name ?: "" },
        restore = { saved -> saved.takeIf { it.isNotEmpty() }?.let { DeviceType.valueOf(it) } }
    )

    var selectedType by rememberSaveable(stateSaver = deviceTypeSaver) {
        mutableStateOf<DeviceType?>(null)
    }
    var customName by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }
    var room by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }

    val onAddClick = rememberHandleAddClick(
        selectedType = selectedType,
        customName = customName,
        room = room,
        viewModel = viewModel,
        onDeviceAdded = onDeviceAdded
    )

    val configuration = LocalConfiguration.current

    when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> {
            HorizontalAddDeviceScreen(
                selectedType = selectedType,
                onTypeSelected = { selectedType = it },
                customName = customName,
                onCustomNameChange = { customName = it },
                room = room,
                onRoomChange = { room = it },
                onAddClick = onAddClick
            )
        }

        else -> {
            VerticalAddDeviceScreen(
                selectedType = selectedType,
                onTypeSelected = { selectedType = it },
                customName = customName,
                onCustomNameChange = { customName = it },
                room = room,
                onRoomChange = { room = it },
                onAddClick = onAddClick
            )
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerticalAddDeviceScreen(
    selectedType: DeviceType?,
    onTypeSelected: (DeviceType) -> Unit,
    customName: TextFieldValue,
    onCustomNameChange: (TextFieldValue) -> Unit,
    room: TextFieldValue,
    onRoomChange: (TextFieldValue) -> Unit,
    onAddClick: () -> Unit
) {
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AddDeviceHeader()

            Spacer(modifier = Modifier.height(16.dp))

            CustomNameField(value = customName, onValueChange = onCustomNameChange)

            Spacer(modifier = Modifier.height(16.dp))

            RoomField(value = room, onValueChange = onRoomChange)

            Spacer(modifier = Modifier.height(16.dp))

            DeviceTypeDropdown(selectedType = selectedType, onTypeSelected = onTypeSelected)

            Spacer(modifier = Modifier.height(16.dp))

            AddDeviceButton(onClick = onAddClick)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HorizontalAddDeviceScreen(
    selectedType: DeviceType?,
    onTypeSelected: (DeviceType) -> Unit,
    customName: TextFieldValue,
    onCustomNameChange: (TextFieldValue) -> Unit,
    room: TextFieldValue,
    onRoomChange: (TextFieldValue) -> Unit,
    onAddClick: () -> Unit
) {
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
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(3f)
                    .padding(end = 16.dp)
            ) {
                AddDeviceHeader()

                Spacer(modifier = Modifier.height(16.dp))

                CustomNameField(value = customName, onValueChange = onCustomNameChange)

                Spacer(modifier = Modifier.height(16.dp))

                RoomField(value = room, onValueChange = onRoomChange)

                Spacer(modifier = Modifier.height(16.dp))

                DeviceTypeDropdown(selectedType = selectedType, onTypeSelected = onTypeSelected)

                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
                modifier = Modifier.weight(2f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AddDeviceButton(onClick = onAddClick)
            }
        }
    }
}


@Composable
private fun AddDeviceHeader() {
    Text(
        text = stringResource(id = R.string.add_new_device),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
    )
}

@Composable
private fun CustomNameField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = stringResource(id = R.string.custom_name)) },
        modifier = Modifier.testTag("custom_name_field").fillMaxWidth()
    )
}

@Composable
private fun RoomField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = stringResource(id = R.string.room)) },
        modifier = Modifier.testTag("room_field").fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceTypeDropdown(
    selectedType: DeviceType?,
    onTypeSelected: (DeviceType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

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
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DeviceType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(type.getDisplayNameRes())) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                )
            }
        }
    }
}

@Composable
private fun AddDeviceButton(
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = true,
        modifier = Modifier
            .height(56.dp)
            .fillMaxWidth(0.7f)
            .testTag("add_device_button"),
        shape = RoundedCornerShape(50),
    ) {
        Text(text = stringResource(id = R.string.add_device))
    }
}

@Composable
private fun rememberHandleAddClick(
    selectedType: DeviceType?,
    customName: TextFieldValue,
    room: TextFieldValue,
    viewModel: DeviceViewModel,
    onDeviceAdded: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val deviceAddedText = stringResource(id = R.string.device_added)
    val fillAllFieldsText = stringResource(id = R.string.fill_all_fields)
    val unknownErrorText = stringResource(id = R.string.unknown_error)

    return remember(selectedType, customName, room, viewModel, onDeviceAdded) {
        {
            scope.launch {
                if (selectedType != null &&
                    customName.text.isNotBlank() &&
                    room.text.isNotBlank()
                ) {
                    val result = viewModel.addDevice(customName.text, room.text, selectedType)
                    result
                        .onSuccess {
                            Toast.makeText(context, deviceAddedText, Toast.LENGTH_SHORT).show()
                            onDeviceAdded()
                        }
                        .onFailure { error ->
                            Toast.makeText(
                                context,
                                error.message ?: unknownErrorText,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                } else {
                    Toast.makeText(context, fillAllFieldsText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
