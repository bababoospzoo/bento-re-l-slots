package com.Lokkizi4.Peqcub.presentation.game.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.colOf
import com.Lokkizi4.Peqcub.domain.model.rowOf

@Composable
fun ReelBoard(
    board: List<GameSymbol>,
    tileSize: Dp,
    frame: Dp,
    selected: Int?,
    clearing: Set<Int>,
    hinted: Set<Int>,
    swapFrom: Int?,
    swapTo: Int?,
    swapInvalid: Boolean,
    beamColumn: Int?,
    showMarks: Boolean,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardWidth = tileSize * GameConfig.COLS + frame * 2
    val boardHeight = tileSize * GameConfig.ROWS + frame * 2

    Box(
        modifier = modifier
            .size(width = boardWidth, height = boardHeight)
            .clip(RoundedCornerShape(16.dp))
            .background(NeonSurfaceLow.copy(alpha = 0.88f))
            .border(
                BorderStroke(2.dp, NeonSecondary.copy(alpha = 0.28f)),
                RoundedCornerShape(16.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = tileSize.toPx()
            val pad = frame.toPx()
            for (line in 1 until GameConfig.COLS) {
                val x = pad + step * line
                drawLine(
                    color = NeonSecondary.copy(alpha = 0.1f),
                    start = Offset(x, pad),
                    end = Offset(x, size.height - pad),
                    strokeWidth = 1.5f
                )
            }
        }

        board.forEachIndexed { index, symbol ->
            val row = rowOf(index)
            val column = colOf(index)
            val shiftX = when (index) {
                swapFrom -> tileSize * (colOf(swapTo ?: index) - column)
                swapTo -> tileSize * (colOf(swapFrom ?: index) - column)
                else -> 0.dp
            }
            val shiftY = when (index) {
                swapFrom -> tileSize * (rowOf(swapTo ?: index) - row)
                swapTo -> tileSize * (rowOf(swapFrom ?: index) - row)
                else -> 0.dp
            }
            val animX by animateDpAsState(
                targetValue = shiftX,
                animationSpec = tween(durationMillis = GameConfig.SWAP_MS.toInt()),
                label = "shiftX"
            )
            val animY by animateDpAsState(
                targetValue = shiftY,
                animationSpec = tween(durationMillis = GameConfig.SWAP_MS.toInt()),
                label = "shiftY"
            )
            SymbolTile(
                symbol = symbol,
                tileSize = tileSize,
                selected = selected == index,
                clearing = clearing.contains(index),
                hinted = hinted.contains(index),
                invalid = swapInvalid && (index == swapFrom || index == swapTo),
                showMark = showMarks,
                onClick = { onTileTap(index) },
                modifier = Modifier.offset(
                    x = frame + tileSize * column + animX,
                    y = frame + tileSize * row + animY
                )
            )
        }

        AnimatedVisibility(
            visible = beamColumn != null,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.offset(
                x = frame + tileSize * (beamColumn ?: 0),
                y = frame
            )
        ) {
            Box(
                modifier = Modifier
                    .width(tileSize)
                    .height(tileSize * GameConfig.ROWS)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                NeonSecondary.copy(alpha = 0.65f),
                                NeonPrimary.copy(alpha = 0.55f)
                            )
                        )
                    )
            )
        }
    }
}
