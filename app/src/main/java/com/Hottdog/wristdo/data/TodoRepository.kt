package com.Hottdog.wristdo.data
import android.content.Context
import com.Hottdog.wristdo.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class TodoRepository(private val dao: TodoDao, private val scheduler: ReminderScheduler) {
    val todos: Flow<List<TodoEntity>> = dao.observeAll()
    val recentlyDeleted: Flow<List<TodoEntity>> = dao.observeRecentlyDeleted()

    suspend fun getById(id: Long): TodoEntity? = dao.getById(id)

    suspend fun upsert(todo: TodoEntity): Long {
        val id = dao.upsert(todo.copy(updatedAt = System.currentTimeMillis()))
        scheduleReminder(todo.copy(id = if (todo.id == 0L) id else todo.id))
        return id
    }

    suspend fun delete(todo: TodoEntity) {
        dao.softDeleteById(todo.id)
        scheduler.cancel(todo.id)
    }

    suspend fun restoreFromBin(todo: TodoEntity) {
        dao.restoreById(todo.id)
        val restored = todo.copy(isDeleted = false, deletedAt = null)
        if (!restored.isDone) scheduleReminder(restored)
    }

    suspend fun permanentlyDelete(todo: TodoEntity) = dao.permanentlyDeleteById(todo.id)
    suspend fun clearBin() = dao.clearRecycleBin()

    suspend fun setDone(todo: TodoEntity, done: Boolean) {
        val updated = todo.copy(isDone = done, updatedAt = System.currentTimeMillis())
        dao.upsert(updated)
        if (done) scheduler.cancel(updated.id) else scheduleReminder(updated)
    }

    suspend fun rescheduleAllPending() {
        dao.getPendingWithReminder().forEach { scheduleReminder(it) }
    }

    private fun scheduleReminder(todo: TodoEntity) {
        scheduler.cancel(todo.id)
        val due = todo.dueAt ?: return
        if (todo.isDone || due <= System.currentTimeMillis()) return
        scheduler.schedule(todo.id, todo.title, due)
    }

    companion object {
        fun create(context: Context): TodoRepository {
            return TodoRepository(TodoDatabase.get(context).todoDao(), ReminderScheduler(context.applicationContext))
        }
    }
}
