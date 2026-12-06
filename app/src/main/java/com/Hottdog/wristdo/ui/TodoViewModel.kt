package com.Hottdog.wristdo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.Hottdog.wristdo.data.TodoEntity
import com.Hottdog.wristdo.data.TodoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TodoViewModel(application: Application, private val repository: TodoRepository) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow<TodoUiState>(TodoUiState.Loading)
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val pendingUndo = MutableStateFlow<TodoEntity?>(null)

    init {
        viewModelScope.launch {
            combine(repository.todos, snackbarMessage, pendingUndo) { todos, message, undo ->
                TodoUiState.Content(todos, message, undo)
            }.catch { e ->
                _uiState.value = TodoUiState.Error(e.message ?: "加载失败")
            }.collectLatest { state ->
                _uiState.value = state
            }
        }
    }

    fun save(id: Long?, title: String, note: String?, priority: Int, dueAt: Long?) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val existing = id?.let { repository.getById(it) }
            val now = System.currentTimeMillis()
            val entity = existing?.copy(title = trimmed, note = note, priority = priority, dueAt = dueAt, updatedAt = now)
                ?: TodoEntity(title = trimmed, note = note, priority = priority, dueAt = dueAt, isDone = false, createdAt = now, updatedAt = now)
            repository.upsert(entity)
        }
    }

    fun toggleDone(todo: TodoEntity) { viewModelScope.launch { repository.setDone(todo, !todo.isDone) } }

    fun delete(todo: TodoEntity) {
        viewModelScope.launch {
            repository.delete(todo)
            pendingUndo.value = todo
            snackbarMessage.value = "已删除"
        }
    }

    fun undoDelete() {
        val todo = pendingUndo.value ?: return
        viewModelScope.launch {
            repository.restore(todo)
            pendingUndo.value = null
            snackbarMessage.value = null
        }
    }

    fun consumeSnackbar() { snackbarMessage.value = null }
    fun clearUndo() { pendingUndo.value = null }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = TodoViewModel(application, TodoRepository.create(application)) as T
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = Factory(application)
    }
}
