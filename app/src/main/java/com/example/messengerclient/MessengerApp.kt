package com.example.messengerclient

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import com.example.messengerclient.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MessengerApp : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MessengerApp)
            modules(appModule)
        }

        applicationScope.launch {
            get<com.example.messengerclient.data.local.TokenManager>().preload()
        }
    }
}
