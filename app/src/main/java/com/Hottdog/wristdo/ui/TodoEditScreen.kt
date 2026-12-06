package com.Hottdog.wristdo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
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
        Column(Modifier.fillMaxSize().background(Background).imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Text("取消", fontSize = 15.sp, color = SecondaryText) }
                Text(if (todoId == null) "新建待办" else "编辑待办", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Spacer(Modifier.width(32.dp))
            }

            Box(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(16.dp)).padding(16.dp)) {
                if (title.isEmpty()) Text("标题", color = SecondaryText, fontSize = 16.sp)
                BasicTextField(
                    value = title, onValueChange = { title = it },
                    textStyle = TextStyle(fontSize = 16.sp, color = PrimaryText, fontWeight = FontWeight.Medium),
                    cursorBrush = SolidColor(AccentImportant), modifier = Modifier.fillMaxWidth()
                )
            }

            Box(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(16.dp)).padding(16.dp)) {
                if (note.isEmpty()) Text("备注（可选）", color = SecondaryText, fontSize = 14.sp)
                BasicTextField(
                    value = note, onValueChange = { note = it },
                    textStyle = TextStyle(fontSize = 14.sp, color = PrimaryText),
                    cursorBrush = SolidColor(AccentImportant), modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
                )
            }

            Text("优先级", fontSize = 13.sp, color = SecondaryText, modifier = Modifier.padding(start = 4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PriorityChip("普通", priority == TodoEntity.PRIORITY_NORMAL, AccentDone) { priority = TodoEntity.PRIORITY_NORMAL }
                PriorityChip("重要", priority == TodoEntity.PRIORITY_IMPORTANT, AccentImportant) { priority = TodoEntity.PRIORITY_IMPORTANT }
            }

            Text("截止日期", fontSize = 13.sp, color = SecondaryText, modifier = Modifier.padding(start = 4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.weight(1f).height(48.dp).background(Card, RoundedCornerShape(16.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { showDatePicker = true }
                        .padding(horizontal = 16.dp), 
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(dueAt?.let { TimeFormat.formatDue(it) } ?: "选择日期", fontSize = 15.sp, color = if (dueAt != null) PrimaryText else SecondaryText)
                }
                if (dueAt != null) { 
                    TextButton(onClick = { dueAt = null }) { Text("清除", fontSize = 14.sp, color = SecondaryText) } 
                }
            }

            Spacer(Modifier.height(16.dp))
            
            Button(
                onClick = { viewModel.save(todoId, title, note.ifBlank { null }, priority, dueAt); onBack() },
                modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentDone, contentColor = Color.Black),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) { Text("保存", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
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
        Box(Modifier.fillMaxWidth().height(48.dp).background(Card, RoundedCornerShape(16.dp)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClear), contentAlignment = Alignment.Center) {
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
    val bg = if (selected) selectedColor.copy(alpha = 0.15f) else Card
    val textColor = if (selected) selectedColor else SecondaryText
    
    Box(
        Modifier.height(44.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .background(bg, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp), 
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 15.sp, color = textColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
