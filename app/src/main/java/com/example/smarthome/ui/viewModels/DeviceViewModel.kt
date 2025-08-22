package com.example.smarthome.ui.viewModels

import androidx.lifecycle.ViewModel
import com.example.smarthome.model.DeviceRepository
import com.example.smarthome.model.DeviceType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DeviceViewModel @Inject constructor(
    private val repository: DeviceRepository
) : ViewModel() {

    suspend fun addDevice(name: String, room: String, type: DeviceType): Result<Unit> {
        return repository.addDevice(name, room, type)
    }
}
