package com.example.todoapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val priority: Priority,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class Priority(val value: Int, val color: Int) {
    LOW(1, android.graphics.Color.parseColor("#4CAF50")),
    MEDIUM(2, android.graphics.Color.parseColor("#FF9800")),
    HIGH(3, android.graphics.Color.parseColor("#F44336"))
}