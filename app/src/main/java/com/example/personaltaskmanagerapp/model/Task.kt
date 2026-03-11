package com.example.personaltaskmanagerapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Priority {
    LOW, MEDIUM, HIGH
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val taskId: Int = 0,
    val title: String,
    val description: String,
    val dueDate: String,
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false
)