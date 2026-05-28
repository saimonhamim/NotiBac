package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.NotificationRepository

class MyApplication : Application() {

    lateinit var database: AppDatabase
    lateinit var repository: NotificationRepository

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getDatabase(this)
        repository = NotificationRepository(database.notificationDao())
    }

    companion object {
        lateinit var instance: MyApplication
            private set
    }
}
