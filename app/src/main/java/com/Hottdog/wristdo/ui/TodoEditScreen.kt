package com.Hottdog.wristdo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.Hottdog.wristdo.data.TodoEntity
import com.Hottdog.wristdo.ui.components.CalendarView
import com.Hottdog.wristdo.ui.components.startOfDay
import com.Hottdog.wristdo.ui.theme.*
import com.Hottdog.wristdo.util.TimeFormat
import java.util.Calendar

@Composable
fun TodoEditScreen(viewModel: TodoViewModel, todoId: Long?, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val existing = (uiState as? TodoUiState.Content)?.todos?.firstOrNull { it.id == todoId }

    var title by rememberSaveable(todoId) { mutableStateOf("") }
    var note by rememberSaveable(todoId) { mutableStateOf("") }
    var priority by rememberSaveable(todoId) { mutableStateOf(TodoEntity.PRIORITY_NORMAL) }
    var dueAt by remember(todoId) { mutableStateOf<Long?>(null) }
    var showDatePicker by remember(todoId) { mutableStateOf(false) }

    LaunchedEffect(existing?.id) {
        existing?.let { title = it.title; note = it.note.orEmpty(); priority = it.priority; dueAt = it.dueAt }
    }

    BackHandler { if (showDatePicker) showDatePicker = false else onBack() }

    if (showDatePicker) {
        DatePickerContent(
            initialDate = dueAt,
            onConfirm = { dueAt = resolveReminderTime(it); showDatePicker = false },
            onClear = { dueAt = null; showDatePicker = false },
            onCancel = { showDatePicker = false }
        )
    } else {
        Column(Modifier.fillMaxSize().background(Background).imePadding().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("取消", fontSize = 15.sp, color = SecondaryText) }
                Spacer(Modifier.weight(1f))
                Text(if (todoId == null) "新建待办" else "编辑待办", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
            }
            OutlinedTextField(
                value = title, onValueChange = { title = it }, label = { Text("标题", fontSize = 13.sp) },
                singleLine = true, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, color = PrimaryText),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentImportant, unfocusedBorderColor = SecondaryText.copy(alpha = 0.4f), cursorColor = AccentImportant, focusedLabelColor = AccentImportant, unfocusedLabelColor = SecondaryText)
            )
            OutlinedTextField(
                value = note, onValueChange = { note = it }, label = { Text("备注（可选）", fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), maxLines = 3,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = PrimaryText),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentImportant, unfocusedBorderColor = SecondaryText.copy(alpha = 0.4f), cursorColor = AccentImportant, focusedLabelColor = AccentImportant, unfocusedLabelColor = SecondaryText)
            )
            Text("优先级", fontSize = 13.sp, color = SecondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PriorityChip("普通", priority == TodoEntity.PRIORITY_NORMAL, AccentDone) { priority = TodoEntity.PRIORITY_NORMAL }
                PriorityChip("重要", priority == TodoEntity.PRIORITY_IMPORTANT, AccentImportant) { priority = TodoEntity.PRIORITY_IMPORTANT }
            }
            Text("截止日期", fontSize = 13.sp, color = SecondaryText)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).heightIn(min = 48.dp).background(Card, RoundedCornerShape(24.dp)).clickable { showDatePicker = true }.padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.CenterStart) {
                    Text(dueAt?.let { TimeFormat.formatDue(it) } ?: "选择日期", fontSize = 14.sp, color = if (dueAt != null) PrimaryText else SecondaryText, fontWeight = if (dueAt != null) FontWeight.Medium else FontWeight.Normal)
                }
                if (dueAt != null) { TextButton(onClick = { dueAt = null }) { Text("清除", fontSize = 13.sp, color = SecondaryText) } }
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { viewModel.save(todoId, title, note.ifBlank { null }, priority, dueAt); onBack() },
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentDone, contentColor = Color.White)
            ) { Text("保存", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun DatePickerContent(initialDate: Long?, onConfirm: (Long) -> Unit, onClear: () -> Unit, onCancel: () -> Unit) {
    val todayStart = remember { startOfDay(System.currentTimeMillis()) }
    var selectedDayStart by remember { mutableStateOf(initialDate?.let { startOfDay(it) } ?: todayStart) }

    Column(Modifier.fillMaxSize().background(Background).padding(12.dp)) {
        Row(Modifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onCancel, modifier = Modifier.height(32.dp)) { Text("取消", fontSize = 14.sp, color = SecondaryText) }
            Text("截止日期", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            TextButton(onClick = { onConfirm(selectedDayStart) }, modifier = Modifier.height(32.dp)) { Text("完成", fontSize = 14.sp, color = AccentDone, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.height(8.dp))
        CalendarView(selectedDate = selectedDayStart, onDateSelected = { selectedDayStart = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(48.dp).background(Card, RoundedCornerShape(24.dp)).clickable(onClick = onClear), contentAlignment = Alignment.Center) {
            Text("不设日期", fontSize = 14.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
        }
    }
}

private fun resolveReminderTime(dayStart: Long): Long {
    val now = System.currentTimeMillis()
    val todayStart = startOfDay(now)
    val nineAm = Calendar.getInstance().apply {
        timeInMillis = dayStart; set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    return when {
        nineAm > now -> nineAm
        dayStart == todayStart -> now + 60L * 60L * 1000L
        else -> nineAm
    }
}

@Composable
private fun PriorityChip(label: String, selected: Boolean, selectedColor: Color, onClick: () -> Unit) {
    Box(Modifier.heightIn(min = 48.dp).clickable(onClick = onClick).background(color = if (selected) selectedColor.copy(alpha = 0.18f) else Card, shape = RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(label, fontSize = 15.sp, color = if (selected) selectedColor else SecondaryText, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}
