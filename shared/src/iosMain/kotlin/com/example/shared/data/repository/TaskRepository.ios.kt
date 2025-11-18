package com.example.shared

import com.example.shared.models.TaskRecord
import platform.Foundation.NSUserDefaults
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

actual class TaskRepository {

    private val defaults = NSUserDefaults.standardUserDefaults
    private val KEY = "task_records"

    actual fun getAll(): List<TaskRecord> {
        val jsonString = defaults.stringForKey(KEY) ?: return emptyList()
        return try {
            Json.decodeFromString(jsonString)
        } catch (e: Throwable) {
            emptyList()
        }
    }

    actual fun save(record: TaskRecord) {
        val current = getAll().toMutableList()
        current.add(record)

        val jsonString = Json.encodeToString(current)
        defaults.setObject(jsonString, KEY)
    }

    actual fun createId(): String {
        return "ios-" + (getAll().size + 1)
    }
}
