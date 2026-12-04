package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.MatchGroup
import com.Lokkizi4.Peqcub.domain.model.cellIndex

class FindMatchesUseCase(
    private val classifyShape: ClassifyShapeUseCase
) {

    operator fun invoke(board: List<GameSymbol>): List<MatchGroup> {
        if (board.size < GameConfig.COLS * GameConfig.ROWS) return emptyList()
        val runs = mutableListOf<Set<Int>>()

        for (row in 0 until GameConfig.ROWS) {
            var col = 0
            while (col < GameConfig.COLS) {
                val symbol = board[cellIndex(row, col)]
                var end = col
                while (end + 1 < GameConfig.COLS && board[cellIndex(row, end + 1)] == symbol) end++
                if (end - col + 1 >= 3) runs.add((col..end).map { cellIndex(row, it) }.toSet())
                col = end + 1
            }
        }
        for (col in 0 until GameConfig.COLS) {
            var row = 0
            while (row < GameConfig.ROWS) {
                val symbol = board[cellIndex(row, col)]
                var end = row
                while (end + 1 < GameConfig.ROWS && board[cellIndex(end + 1, col)] == symbol) end++
                if (end - row + 1 >= 3) runs.add((row..end).map { cellIndex(it, col) }.toSet())
                row = end + 1
            }
        }
        for (row in 0 until GameConfig.ROWS - 1) {
            for (col in 0 until GameConfig.COLS - 1) {
                val symbol = board[cellIndex(row, col)]
                val block = setOf(
                    cellIndex(row, col),
                    cellIndex(row, col + 1),
                    cellIndex(row + 1, col),
                    cellIndex(row + 1, col + 1)
                )
                if (block.all { board[it] == symbol }) runs.add(block)
            }
        }
        if (runs.isEmpty()) return emptyList()

        val merged = mutableListOf<MutableSet<Int>>()
        for (run in runs) {
            val symbol = board[run.first()]
            val target = merged.firstOrNull { group ->
                board[group.first()] == symbol && group.any { it in run }
            }
            if (target == null) merged.add(run.toMutableSet()) else target.addAll(run)
        }
        var changed = true
        while (changed) {
            changed = false
            outer@ for (i in merged.indices) {
                for (j in merged.indices) {
                    if (i >= j) continue
                    val a = merged[i]
                    val b = merged[j]
                    if (board[a.first()] == board[b.first()] && a.any { it in b }) {
                        a.addAll(b)
                        merged.removeAt(j)
                        changed = true
                        break@outer
                    }
                }
            }
        }

        return merged.map { group ->
            val classification = classifyShape(group)
            MatchGroup(group.toSet(), classification.shape, classification.pivot)
        }
    }
}
