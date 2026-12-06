package com.Hottdog.wristdo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Hottdog.wristdo.ui.theme.AccentDone
import com.Hottdog.wristdo.ui.theme.SecondaryText

@Composable
fun CircleCheckbox(
    checked: Boolean, 
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, 
    diameter: Dp = 28.dp, 
    hitTarget: Dp = 56.dp // 放大热区防误触
) {
    val borderColor by animateColorAsState(
        targetValue = if (checked) AccentDone else SecondaryText,
        animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "border"
    )
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.85f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f), label = "scale"
    )
    val fillAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "fill"
    )
    
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(hitTarget) 
            .clickable(interactionSource = interaction, indication = null) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(diameter * scale)) {
            val stroke = 2.dp.toPx()
            val radius = (size.minDimension - stroke) / 2f
            drawCircle(color = borderColor, radius = radius, style = Stroke(width = stroke))
            if (fillAlpha > 0f) drawCircle(color = AccentDone.copy(alpha = fillAlpha), radius = radius)
        }
        if (fillAlpha > 0f) {
            Icon(Icons.Filled.Check, null, tint = Color.Black.copy(alpha = fillAlpha), modifier = Modifier.size(16.dp * scale))
        }
    }
}
