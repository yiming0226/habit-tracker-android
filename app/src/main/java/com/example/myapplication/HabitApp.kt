package com.example.myapplication

import android.app.Application

class HabitApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
