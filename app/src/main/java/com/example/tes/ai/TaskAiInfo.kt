package com.example.tes.ai

import com.example.tes.data.Priority

data class TaskAiInfo(
    val dueDate: String? = null,
    val dueTime: String? = null,
    val priority: Priority = Priority.LOW
)
