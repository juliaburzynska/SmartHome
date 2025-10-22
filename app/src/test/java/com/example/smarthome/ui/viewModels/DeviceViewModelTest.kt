package com.example.smarthome.ui.viewModels

import com.example.smarthome.model.DeviceRepository
import com.example.smarthome.model.DeviceType
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DeviceViewModelTest {

    private lateinit var repository: DeviceRepository
    private lateinit var viewModel: DeviceViewModel

    @Before
    fun setUp() {
        repository = mockk()
        viewModel = DeviceViewModel(repository)
    }

    @Test
    fun `addDevice calls repository with correct parameters and returns success`() = runTest {
        val name = "Lampka nocna"
        val room = "Sypialnia"
        val type = DeviceType.LAMP
        val expected = Result.success(Unit)

        coEvery { repository.addDevice(name, room, type) } returns expected

        val result = viewModel.addDevice(name, room, type)

        assertEquals(expected, result)
    }
}