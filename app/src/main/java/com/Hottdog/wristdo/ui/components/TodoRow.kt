package com.Hottdog.wristdo.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Hottdog.wristdo.data.TodoEntity
import com.Hottdog.wristdo.ui.theme.*
import com.Hottdog.wristdo.util.TimeFormat
import kotlin.math.roundToInt

@Composable
fun TodoRow(
    todo: TodoEntity, onToggle: (TodoEntity) -> Unit,
    onDelete: (TodoEntity) -> Unit, onEdit: (Long) -> Unit, modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val revealWidth = with(density) { 80.dp.toPx() }
    var offsetX by remember { mutableFloatStateOf(0f) }
    
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "offset"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (animatedOffset < -10f) 1f else 0.5f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "icon_scale"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressAlpha = if (isPressed && offsetX == 0f) 0.7f else 1f

    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp).clip(RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier.matchParentSize().background(AppleRed).padding(end = 16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDelete(todo) }
            ) {
                Icon(Icons.Filled.Delete, "删除", tint = Color.White, modifier = Modifier.size(20.dp))
                Text("删除", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }

        Row(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .fillMaxWidth().background(Card)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        offsetX = (offsetX + delta).coerceIn(-revealWidth * 1.5f, 0f)
                    },
                    onDragStopped = {
                        offsetX = if (offsetX < -revealWidth / 2) -revealWidth else 0f
                    }
                )
                .clickable(interactionSource = interactionSource, indication = null) {
                    if (offsetX < 0f) offsetX = 0f else onEdit(todo.id)
                }
                .alpha(pressAlpha)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleCheckbox(checked = todo.isDone, onCheckedChange = { onToggle(todo) })
            Column(Modifier.weight(1f).padding(end = 8.dp).alpha(if (todo.isDone) 0.5f else 1f)) {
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
                            Text(due, fontSize = 12.sp, color = SecondaryText, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
