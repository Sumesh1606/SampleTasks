package com.example.sampletaskapp.utils

import android.app.Application
import com.example.sampletaskapp.data.repository.TaskRepository

class App : Application() {
    lateinit var repository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = TaskRepository(this)
    }
}