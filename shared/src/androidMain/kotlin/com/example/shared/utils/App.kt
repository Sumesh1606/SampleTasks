package com.example.shared.utils

import android.app.Application
import com.example.shared.repository.TaskRepository

class App : Application() {
    lateinit var repository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()

        repository = TaskRepository(this)
    }
}