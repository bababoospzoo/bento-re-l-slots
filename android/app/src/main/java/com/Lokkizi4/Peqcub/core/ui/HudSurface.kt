package com.Lokkizi4.Peqcub.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface

@Composable
fun HudSurface(
    modifier: Modifier = Modifier,
    accent: Color = NeonSecondary,
    containerColor: Color = NeonSurface.copy(alpha = 0.72f),
    corner: Dp = 16.dp,
    borderAlpha: Float = 0.18f,
    bracketAlpha: Float = 0.55f,
    bracketArm: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = containerColor,
        border = BorderStroke(1.dp, accent.copy(alpha = borderAlpha))
    ) {
        Box {
            BracketFrame(
                accent = accent,
                modifier = Modifier.matchParentSize(),
                armLength = bracketArm,
                alpha = bracketAlpha,
                inset = 6.dp
            )
            content()
        }
    }
}
