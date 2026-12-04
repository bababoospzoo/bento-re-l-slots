package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.domain.model.ClearShape
import com.Lokkizi4.Peqcub.domain.model.cellIndex
import com.Lokkizi4.Peqcub.domain.model.colOf
import com.Lokkizi4.Peqcub.domain.model.rowOf

class ClassifyShapeUseCase {

    data class Classification(val shape: ClearShape, val pivot: Int)

    operator fun invoke(cells: Set<Int>): Classification {
        val fallback = Classification(ClearShape.LINE, cells.minOrNull() ?: 0)
        if (cells.isEmpty()) return fallback
        val rows = cells.map { rowOf(it) }
        val cols = cells.map { colOf(it) }
        val minRow = rows.min()
        val maxRow = rows.max()
        val minCol = cols.min()
        val maxCol = cols.max()
        val width = maxCol - minCol + 1
        val height = maxRow - minRow + 1

        if (cells.size == 4 && width == 2 && height == 2) {
            return Classification(ClearShape.SQUARE, cellIndex(minRow, minCol))
        }
        if (cells.size != 5 || width != 3 || height != 3) return fallback

        val fullRow = (minRow..maxRow).firstOrNull { row -> cells.count { rowOf(it) == row } == 3 }
        val fullCol = (minCol..maxCol).firstOrNull { col -> cells.count { colOf(it) == col } == 3 }
        if (fullRow == null || fullCol == null) return fallback

        val pivot = cellIndex(fullRow, fullCol)
        if (!cells.contains(pivot)) return fallback

        val rowEnd = fullCol == minCol || fullCol == maxCol
        val colEnd = fullRow == minRow || fullRow == maxRow
        val shape = if (rowEnd && colEnd) ClearShape.L_SHAPE else ClearShape.T_SHAPE
        return Classification(shape, pivot)
    }
}
