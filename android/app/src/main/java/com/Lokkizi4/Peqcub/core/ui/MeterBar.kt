package com.Lokkizi4.Peqcub.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface

@Composable
fun MeterBar(
    progress: Float,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    start: Color = NeonSecondary,
    end: Color = NeonPrimary,
    animated: Boolean = true
) {
    val clamped = progress.coerceIn(0f, 1f)
    val value by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = if (animated) 320 else 1)
    )
    Canvas(modifier = modifier) {
        val radius = CornerRadius(size.minDimension / 2f, size.minDimension / 2f)
        drawRoundRect(
            color = NeonSurface,
            size = size,
            cornerRadius = radius
        )
        if (value <= 0f) return@Canvas
        val brush = if (vertical) {
            Brush.verticalGradient(listOf(start, end))
        } else {
            Brush.horizontalGradient(listOf(start, end))
        }
        if (vertical) {
            val height = size.height * value
            drawRoundRect(
                brush = brush,
                topLeft = Offset(0f, size.height - height),
                size = Size(size.width, height),
                cornerRadius = radius
            )
        } else {
            drawRoundRect(
                brush = brush,
                topLeft = Offset.Zero,
                size = Size(size.width * value, size.height),
                cornerRadius = radius
            )
        }
    }
}
