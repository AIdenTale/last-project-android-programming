package com.example.lab_9

import android.app.Application
import com.example.lab_9.network.RetrofitClient

class HabitTrackerApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Инициализируем Retrofit
        RetrofitClient.initialize(this)
    }
}

