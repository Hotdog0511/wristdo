package com.Hottdog.wristdo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.Hottdog.wristdo.ui.components.TodoRow
import com.Hottdog.wristdo.ui.theme.*

@Composable
fun TodoListScreen(viewModel: TodoViewModel, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCompleted by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd, containerColor = AccentDone, contentColor = Color.White,
                shape = RoundedCornerShape(24.dp), modifier = Modifier.padding(bottom = 8.dp)
            ) { Icon(Icons.Filled.Add, "新建") }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 12.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("腕办", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                TextButton(onClick = { showCompleted = !showCompleted }) {
                    Text(if (showCompleted) "隐藏已完成" else "显示已完成", fontSize = 12.sp, color = AccentImportant)
                }
            }

            when (val state = uiState) {
                TodoUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                is TodoUiState.Error -> Text(state.message, color = SecondaryText)
                is TodoUiState.Content -> {
                    val filtered = if (showCompleted) state.todos else state.todos.filter { !it.isDone }
                    if (filtered.isEmpty()) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text("☑", fontSize = 48.sp, color = SecondaryText)
                            Spacer(Modifier.height(12.dp))
                            Text("暂无待办", fontSize = 14.sp, color = PrimaryText, fontWeight = FontWeight.Medium)
                            Text("点击右下角 + 添加", fontSize = 12.sp, color = SecondaryText)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(filtered, key = { it.id }) { todo ->
                                TodoRow(todo = todo, onToggle = viewModel::toggleDone, onDelete = viewModel::delete, onEdit = onEdit)
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }

                    state.snackbarMessage?.let { message ->
                        LaunchedEffect(message, state.pendingUndo?.id) {
                            val result = snackbarHostState.showSnackbar(message, actionLabel = "撤销")
                            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete() else { viewModel.consumeSnackbar(); viewModel.clearUndo() }
                        }
                    }
                }
            }
        }
    }
}
