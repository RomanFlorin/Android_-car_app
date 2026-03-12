package com.example.exam26a

import android.app.Application
import com.example.exam26a.di.AppContainer
import com.example.exam26a.di.DefaultAppContainer

class RentalApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        container.webSocketManager.connect()
    }
    
    override fun onTerminate() {
        super.onTerminate()
        container.webSocketManager.disconnect()
    }
}
