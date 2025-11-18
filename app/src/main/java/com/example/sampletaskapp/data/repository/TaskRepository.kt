package com.example.sampletaskapp.data.repository

import android.content.Context
import com.example.sampletaskapp.data.model.TaskRecord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID

class TaskRepository(private val context: Context) {
    private val file = File(context.filesDir, "tasks.json")
    private val gson = Gson()
    private val type = object : TypeToken<MutableList<TaskRecord>>() {}.type

    @Synchronized
    fun getAll(): MutableList<TaskRecord> {
        if (!file.exists()) return mutableListOf()
        return try {
            val text = file.readText()
            if (text.isBlank()) mutableListOf() else gson.fromJson(text, type)
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    @Synchronized
    fun save(record: TaskRecord) {
        val list = getAll()
        list.add(0, record)
        file.writeText(gson.toJson(list))
    }

    fun createId(): String = UUID.randomUUID().toString()
}
