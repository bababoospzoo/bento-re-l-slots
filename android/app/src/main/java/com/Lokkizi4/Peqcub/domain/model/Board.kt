package com.Lokkizi4.Peqcub.domain.model

import com.Lokkizi4.Peqcub.core.config.GameConfig
import kotlin.math.abs

fun cellIndex(row: Int, col: Int): Int = row * GameConfig.COLS + col

fun rowOf(index: Int): Int = index / GameConfig.COLS

fun colOf(index: Int): Int = index % GameConfig.COLS

fun areNeighbours(first: Int, second: Int): Boolean {
    val rowGap = abs(rowOf(first) - rowOf(second))
    val colGap = abs(colOf(first) - colOf(second))
    return rowGap + colGap == 1
}

fun columnIndices(col: Int): List<Int> = (0 until GameConfig.ROWS).map { cellIndex(it, col) }

fun crossIndices(index: Int): Set<Int> {
    val row = rowOf(index)
    val col = colOf(index)
    val cells = mutableSetOf<Int>()
    for (c in 0 until GameConfig.COLS) cells.add(cellIndex(row, c))
    for (r in 0 until GameConfig.ROWS) cells.add(cellIndex(r, col))
    return cells
}
