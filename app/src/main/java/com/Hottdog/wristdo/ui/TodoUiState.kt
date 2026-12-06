package com.Hottdog.wristdo.ui

import com.Hottdog.wristdo.data.TodoEntity

sealed interface TodoUiState {
    data object Loading : TodoUiState
    data class Error(val message: String) : TodoUiState
    data class Content(
        val todos: List<TodoEntity>,
        val snackbarMessage: String? = null,
        val pendingUndo: TodoEntity? = null
    ) : TodoUiState
}
