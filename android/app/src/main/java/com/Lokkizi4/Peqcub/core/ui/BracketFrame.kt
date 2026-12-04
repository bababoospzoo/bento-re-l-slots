package com.Lokkizi4.Peqcub.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun BracketFrame(
    accent: Color,
    modifier: Modifier = Modifier,
    armLength: Dp = 14.dp,
    strokeWidth: Dp = 2.dp,
    alpha: Float = 0.55f,
    inset: Dp = 0.dp
) {
    Canvas(modifier = modifier) {
        val arm = armLength.toPx()
        val width = strokeWidth.toPx()
        val pad = inset.toPx()
        val left = pad
        val top = pad
        val right = size.width - pad
        val bottom = size.height - pad
        val paint = accent.copy(alpha = alpha)
        val corners = listOf(
            Offset(left, top) to Offset(left + arm, top),
            Offset(left, top) to Offset(left, top + arm),
            Offset(right, top) to Offset(right - arm, top),
            Offset(right, top) to Offset(right, top + arm),
            Offset(left, bottom) to Offset(left + arm, bottom),
            Offset(left, bottom) to Offset(left, bottom - arm),
            Offset(right, bottom) to Offset(right - arm, bottom),
            Offset(right, bottom) to Offset(right, bottom - arm)
        )
        corners.forEach { segment ->
            drawLine(
                color = paint,
                start = segment.first,
                end = segment.second,
                strokeWidth = width,
                cap = StrokeCap.Round
            )
        }
    }
}
