package com.Hottdog.wristdo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Hottdog.wristdo.data.TodoEntity
import com.Hottdog.wristdo.ui.theme.*
import com.Hottdog.wristdo.util.TimeFormat

@Composable
fun TodoRow(
    todo: TodoEntity, onToggle: (TodoEntity) -> Unit,
    onDelete: (TodoEntity) -> Unit, onEdit: (Long) -> Unit, modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { if (it == SwipeToDismissBoxValue.EndToStart) { onDelete(todo); true } else false }
    )

    SwipeToDismissBox(
        state = dismissState, modifier = modifier,
        enableDismissFromStartToEnd = false, enableDismissFromEndToStart = true,
        backgroundContent = {
            val color by animateColorAsState(
                targetValue = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) Color(0xFFB00020) else Color.Transparent,
                animationSpec = tween(160, easing = FastOutSlowInEasing), label = "bg"
            )
            Box(Modifier.fillMaxSize().background(color).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterEnd) {
                Icon(Icons.Filled.Delete, "删除", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp, max = 64.dp)
                .background(Card)
                .clickable { onEdit(todo.id) }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CircleCheckbox(checked = todo.isDone, onCheckedChange = { onToggle(todo) })
            Column(Modifier.weight(1f).alpha(if (todo.isDone) 0.5f else 1f)) {
                Text(
                    text = todo.title, fontSize = 16.sp, color = PrimaryText,
                    fontWeight = if (todo.priority == TodoEntity.PRIORITY_IMPORTANT) FontWeight.SemiBold else FontWeight.Normal,
                    textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                val due = TimeFormat.formatDue(todo.dueAt)
                if (due != null || todo.priority == TodoEntity.PRIORITY_IMPORTANT) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (todo.priority == TodoEntity.PRIORITY_IMPORTANT) {
                            Box(Modifier.size(5.dp).background(AccentImportant, CircleShape))
                        }
                        if (due != null) {
                            Text(due, fontSize = 12.sp, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
