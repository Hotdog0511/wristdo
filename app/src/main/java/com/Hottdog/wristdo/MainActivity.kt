package com.Hottdog.wristdo

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Hottdog.wristdo.ui.TodoEditScreen
import com.Hottdog.wristdo.ui.TodoListScreen
import com.Hottdog.wristdo.ui.TodoViewModel
import com.Hottdog.wristdo.ui.theme.WristDoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WristDoTheme {
                // 这里把 application 传给 NavHost
                WristDoNavHost(application) 
            }
        }
    }
}

@Composable
private fun WristDoNavHost(application: Application) {
    val viewModel: TodoViewModel = viewModel(factory = TodoViewModel.factory(application))
    var editingId by remember { mutableStateOf<Long?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    if (isAdding || editingId != null) {
        TodoEditScreen(
            viewModel = viewModel,
            todoId = editingId,
            onBack = { isAdding = false; editingId = null }
        )
    } else {
        TodoListScreen(
            viewModel = viewModel,
            onAdd = { isAdding = true },
            onEdit = { id -> editingId = id }
        )
    }
}
