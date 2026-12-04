package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.cellIndex
import kotlin.random.Random

class CollapseBoardUseCase {

    operator fun invoke(
        board: List<GameSymbol>,
        cleared: Set<Int>,
        symbols: List<GameSymbol>,
        random: Random
    ): List<GameSymbol> {
        if (cleared.isEmpty()) return board
        val next = board.toMutableList()
        for (col in 0 until GameConfig.COLS) {
            val kept = (0 until GameConfig.ROWS)
                .map { cellIndex(it, col) }
                .filter { it !in cleared }
                .map { board[it] }
            val missing = GameConfig.ROWS - kept.size
            val refilled = List(missing) { symbols[random.nextInt(symbols.size)] } + kept
            for (row in 0 until GameConfig.ROWS) {
                next[cellIndex(row, col)] = refilled[row]
            }
        }
        return next
    }
}
