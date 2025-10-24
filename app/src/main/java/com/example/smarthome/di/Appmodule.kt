package com.example.smarthome.di

import android.content.Context
import com.example.smarthome.API.SmartHomeAPI
import com.example.smarthome.MyApplication
import com.example.smarthome.model.DeviceStateFactory
import com.example.smarthome.model.InitialDeviceStateFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provider for the application
     */
    @Singleton
    @Provides
    fun provideApplication(@ApplicationContext app: Context): MyApplication {
        return app as MyApplication
    }

    @Provides
    fun provideRDeviceStateFactory(): DeviceStateFactory {
        return InitialDeviceStateFactory()
    }

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = SmartHomeAPI.client

}