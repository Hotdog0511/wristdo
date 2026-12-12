package com.Hottdog.wristdo.data
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    // 只做基础过滤，排序交给 UI 层处理，方便实现复杂逻辑
    @Query("SELECT * FROM todos WHERE isDeleted = 0")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeRecentlyDeleted(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id AND isDeleted = 0 LIMIT 1")
    suspend fun getById(id: Long): TodoEntity?

    @Query("SELECT * FROM todos WHERE isDone = 0 AND dueAt IS NOT NULL AND isDeleted = 0")
    suspend fun getPendingWithReminder(): List<TodoEntity>

    @Upsert
    suspend fun upsert(todo: TodoEntity): Long

    @Query("UPDATE todos SET isDeleted = 1, deletedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteById(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE todos SET isDeleted = 0, deletedAt = null WHERE id = :id")
    suspend fun restoreById(id: Long)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun permanentlyDeleteById(id: Long)

    @Query("DELETE FROM todos WHERE isDeleted = 1")
    suspend fun clearRecycleBin()
}
