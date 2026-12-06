package com.Hottdog.wristdo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val note: String? = null,
    val priority: Int = PRIORITY_NORMAL,
    val dueAt: Long? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val PRIORITY_NORMAL = 0
        const val PRIORITY_IMPORTANT = 1
    }
}
