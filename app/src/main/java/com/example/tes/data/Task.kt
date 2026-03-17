package com.example.tes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Priority {
    LOW, MEDIUM, HIGH
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val dueDate: String? = null,
    val dueTime: String? = null,
    val priority: Priority = Priority.LOW,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
