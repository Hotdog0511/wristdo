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
import com.Hottdog.wristdo.ui.components.TodoRow
import com.Hottdog.wristdo.ui.components.isSameDay
import com.Hottdog.wristdo.ui.theme.*

@Composable
fun TodoListScreen(viewModel: TodoViewModel, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deletedTodos by viewModel.recentlyDeletedTodos.collectAsStateWithLifecycle()
    
    var isTrashMode by remember { mutableStateOf(false) }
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
            // 顶部栏
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isTrashMode) "最近删除" else "腕办", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isTrashMode) {
                        if (deletedTodos.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearBin() }) { Text("清空", fontSize = 13.sp, color = AppleRed) }
                        }
                        TextButton(onClick = { isTrashMode = false }) { Text("完成", fontSize = 14.sp, color = AccentDone) }
                    } else {
                        IconButton(onClick = { isTrashMode = true }) { Icon(Icons.Filled.Delete, contentDescription = "回收站", tint = SecondaryText) }
                    }
                }
            }

            if (isTrashMode) {
                // 回收站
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
                        val now = System.currentTimeMillis()
                        
                        // =========== 核心：将数据分组并计算状态 ===========
                        val activeTodos = mutableListOf<TodoEntity>()
                        val todayDoneTodos = mutableListOf<TodoEntity>()
                        val historyCompletedTodos = mutableListOf<TodoEntity>()

                        state.todos.forEach { todo ->
                            if (todo.isDone) {
                                // 已完成
                                if (isSameDay(todo.updatedAt, now)) {
                                    todayDoneTodos.add(todo) // 今天完成的
                                } else {
                                    historyCompletedTodos.add(todo) // 历史完成的
                                }
                            } else {
                                activeTodos.add(todo) // 未完成
                            }
                        }

                        // 1. 未完成（逾期、重要、截止时间）
                        val sortedActive = activeTodos.sortedWith(
                            compareByDescending<TodoEntity> { it.dueAt != null && it.dueAt < now }
                                .thenByDescending { it.priority == TodoEntity.PRIORITY_IMPORTANT }
                                .thenBy { it.dueAt == null }
                                .thenBy { it.dueAt ?: Long.MAX_VALUE }
                                .thenBy { it.createdAt }
                        )
                        
                        // 2. 今天完成（按截止时间或完成时间排）
                        val sortedTodayDone = todayDoneTodos.sortedByDescending { it.dueAt ?: it.updatedAt }

                        // 3. 历史完成（按 stop_time 倒序）
                        val sortedHistoryCompleted = historyCompletedTodos.sortedByDescending { it.dueAt ?: it.updatedAt }

                        // 合并成一个最终展示的列表，用类型区分
                        // 这样 LazyColumn 就绝对不会出现重复 Key 导致的崩溃
                        val finalDisplayList = buildList {
                            addAll(sortedActive)
                            addAll(sortedTodayDone)
                            addAll(sortedHistoryCompleted)
                        }

                        if (finalDisplayList.isEmpty()) {
                            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text("☑", fontSize = 48.sp, color = SecondaryText)
                                Spacer(Modifier.height(12.dp))
                                Text("暂无待办", fontSize = 14.sp, color = PrimaryText, fontWeight = FontWeight.Medium)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(finalDisplayList, key = { it.id }) { todo ->
                                    Box(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = tween(200), placementSpec = spring(stiffness = Spring.StiffnessMediumLow))) {
                                        TodoRow(
                                            todo = todo,
                                            onToggle = viewModel::toggleDone,
                                            onDelete = { viewModel.delete(it) },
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
}
