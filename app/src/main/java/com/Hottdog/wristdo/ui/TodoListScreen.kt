package com.Hottdog.wristdo.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.Hottdog.wristdo.data.TodoEntity
import com.Hottdog.wristdo.ui.components.DeleteConfirmDialog
import com.Hottdog.wristdo.ui.components.TodoRow
import com.Hottdog.wristdo.ui.theme.*

@Composable
fun TodoListScreen(viewModel: TodoViewModel, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deletedTodos by viewModel.recentlyDeletedTodos.collectAsStateWithLifecycle()
    
    var showCompleted by remember { mutableStateOf(false) }
    var isTrashMode by remember { mutableStateOf(false) }
    var todoToDelete by remember { mutableStateOf<TodoEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Background,
        snackbarHost = { 
            SnackbarHost(snackbarHostState) { data ->
                Card(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Card),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(data.visuals.message, color = PrimaryText, fontSize = 14.sp)
                        Text(
                            "撤销", color = AccentDone, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { data.performAction() }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (!isTrashMode) {
                ExtendedFloatingActionButton(
                    onClick = onAdd, containerColor = AccentDone, contentColor = Color.Black,
                    shape = RoundedCornerShape(24.dp), modifier = Modifier.padding(bottom = 8.dp),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp)
                ) { Icon(Icons.Filled.Add, "新建") }
            }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 12.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isTrashMode) "最近删除" else "腕办", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isTrashMode) {
                        if (deletedTodos.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearBin() }) { Text("清空", fontSize = 13.sp, color = AppleRed) }
                        }
                        TextButton(onClick = { isTrashMode = false }) { Text("完成", fontSize = 14.sp, color = AccentDone) }
                    } else {
                        TextButton(onClick = { showCompleted = !showCompleted }) { 
                            Text(if (showCompleted) "隐藏已完成" else "已完成", fontSize = 13.sp, color = SecondaryText) 
                        }
                        IconButton(onClick = { isTrashMode = true }) { Icon(Icons.Filled.Delete, contentDescription = "回收站", tint = SecondaryText) }
                    }
                }
            }

            if (isTrashMode) {
                if (deletedTodos.isEmpty()) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.Delete, null, tint = SecondaryText, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("回收站为空", fontSize = 14.sp, color = SecondaryText)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(deletedTodos, key = { it.id }) { todo ->
                            Row(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(16.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(todo.title, color = SecondaryText, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                TextButton(onClick = { viewModel.restoreFromBin(todo) }) { Text("恢复", color = AccentDone, fontSize = 14.sp) }
                            }
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            } else {
                when (val state = uiState) {
                    TodoUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = AccentDone)
                    is TodoUiState.Error -> Text(state.message, color = SecondaryText)
                    is TodoUiState.Content -> {
                        val filtered = if (showCompleted) state.todos else state.todos.filter { !it.isDone }
                        if (filtered.isEmpty()) {
                            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text("☑", fontSize = 48.sp, color = SecondaryText)
                                Spacer(Modifier.height(12.dp))
                                Text("暂无待办", fontSize = 14.sp, color = PrimaryText, fontWeight = FontWeight.Medium)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(filtered, key = { it.id }) { todo ->
                                    Box(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = tween(200), placementSpec = spring(stiffness = Spring.StiffnessMediumLow))) {
                                        TodoRow(
                                            todo = todo,
                                            onToggle = viewModel::toggleDone,
                                            onDelete = { todoToDelete = it },
                                            onEdit = onEdit
                                        )
                                    }
                                }
                                item { Spacer(Modifier.height(80.dp)) }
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

    todoToDelete?.let { todo ->
        DeleteConfirmDialog(
            onDismiss = { todoToDelete = null },
            onConfirm = {
                viewModel.delete(todo)
                todoToDelete = null
            }
        )
    }
}
