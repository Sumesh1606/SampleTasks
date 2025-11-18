package com.example.shared.repository

import android.content.Context
import com.example.shared.models.TaskRecord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID

actual class TaskRepository actual constructor(
    private val context: Context
) {

    private val file = File(context.filesDir, "tasks.json")
    private val gson = Gson()
    private val type = object : TypeToken<MutableList<TaskRecord>>() {}.type

    actual fun getAll(): List<TaskRecord> {
        if (!file.exists()) return emptyList()
        return try {
            val text = file.readText()
            if (text.isBlank()) emptyList() else gson.fromJson(text, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    actual fun save(record: TaskRecord) {
        val list = getAll().toMutableList()
        list.add(0, record)
        file.writeText(gson.toJson(list))
    }

    actual fun createId(): String = UUID.randomUUID().toString()
}
