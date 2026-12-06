package com.Hottdog.wristdo.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("""
        SELECT * FROM todos
        ORDER BY isDone ASC, priority DESC,
        CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END ASC,
        dueAt ASC, createdAt DESC
    """)
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TodoEntity?

    @Query("SELECT * FROM todos WHERE isDone = 0 AND dueAt IS NOT NULL")
    suspend fun getPendingWithReminder(): List<TodoEntity>

    @Upsert
    suspend fun upsert(todo: TodoEntity): Long

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: Long)
}
