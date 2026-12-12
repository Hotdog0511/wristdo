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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
    val haptic = LocalHapticFeedback.current // 引入震动反馈
    
    // 垃圾桶露出的宽度
    val revealWidth = with(density) { 72.dp.toPx() }
    var offsetX by remember { mutableFloatStateOf(0f) }
    
    // 滑动动画状态
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "offset"
    )
    
    // 垃圾桶图标缩放动画
    val iconScale by animateFloatAsState(
        targetValue = if (animatedOffset < -10f) 1f else 0.5f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "icon_scale"
    )

    // 卡片的按压效果
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressAlpha = if (isPressed && offsetX == 0f) 0.7f else 1f

    // 需求6：判断是否逾期（未完成且有截止日期且已过期）
    val isOverdue = !todo.isDone && todo.dueAt != null && todo.dueAt < System.currentTimeMillis()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // 底层：红色删除背景
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(AppleRed)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null // 去掉水波纹
                ) { 
                    // 【核心逻辑】：只有点击了这个露出来的红色区域，才会触发删除！
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress) // 触发震动
                    onDelete(todo) 
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
            ) {
                Icon(Icons.Filled.Delete, "删除", tint = Color.White, modifier = Modifier.size(24.dp))
                Text("删除", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }

        // 顶层：卡片内容（滑动时跟随手指移动）
        Row(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .fillMaxWidth()
                .background(Card)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        // 限制滑动范围：只能向左滑，最多滑出垃圾桶宽度的 1.2 倍
                        offsetX = (offsetX + delta).coerceIn(-revealWidth * 1.2f, 0f)
                    },
                    onDragStopped = {
                        // 松手时：如果滑过了一半，就自动吸附停住（露出垃圾桶）；否则弹回去
                        offsetX = if (offsetX < -revealWidth / 2) -revealWidth else 0f
                    }
                )
                .clickable(interactionSource = interactionSource, indication = null) {
                    // 点击卡片本身：如果是滑开状态，就收回来；如果是正常状态，就进入编辑
                    if (offsetX < 0f) {
                        offsetX = 0f 
                    } else {
                        onEdit(todo.id)
                    }
                }
                .alpha(pressAlpha)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleCheckbox(checked = todo.isDone, onCheckedChange = { onToggle(todo) })
            
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp).alpha(if (todo.isDone) 0.5f else 1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 需求6：逾期标记红点
                if (isOverdue) {
                    Box(Modifier.size(6.dp).background(AppleRed, CircleShape))
                    Spacer(Modifier.width(6.dp))
                }
                
                Column {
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
                                Text(due, fontSize = 12.sp, color = if(isOverdue) AppleRed else SecondaryText, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
