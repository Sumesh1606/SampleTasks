package com.example.sampletaskapp.data.model

data class TaskRecord(
    val id: String,
    val taskType: String,
    val text: String? = null,
    val imageUrl: String? = null,
    val imagePath: String? = null,
    val audioPath: String? = null,
    val durationSec: Int,
    val timestamp: String,
    val language: String? = null,
    val isSubmitted: Boolean = false,
    val taskTitle: String? = null
)
