package com.example.shared.repository

import com.example.shared.models.TaskRecord

expect class TaskRepository {
    fun getAll(): List<TaskRecord>
    fun save(record: TaskRecord)
    fun createId(): String
}
