package com.example.testapplication

import android.app.Application

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this

        // Perform initialization tasks here
    }

    companion object {
        var instance: MyApplication? = null
            private set
    }
}
