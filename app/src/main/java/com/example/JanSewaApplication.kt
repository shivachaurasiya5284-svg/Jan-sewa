package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.preferences.ShopPreferencesRepository
import com.example.data.repository.JanSewaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class JanSewaApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: JanSewaRepository by lazy { JanSewaRepository(database.janSewaDao()) }
    val preferencesRepository: ShopPreferencesRepository by lazy {
        ShopPreferencesRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
