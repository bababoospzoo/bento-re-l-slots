package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.cellIndex
import kotlin.random.Random

class GenerateBoardUseCase(
    private val findMatches: FindMatchesUseCase,
    private val findValidSwap: FindValidSwapUseCase
) {

    operator fun invoke(symbols: List<GameSymbol>, random: Random): List<GameSymbol> {
        val size = GameConfig.COLS * GameConfig.ROWS
        repeat(GameConfig.GENERATOR_ATTEMPTS) {
            val board = List(size) { symbols[random.nextInt(symbols.size)] }
            if (findMatches(board).isEmpty() && findValidSwap(board) != null) return board
        }
        repeat(GameConfig.GENERATOR_ATTEMPTS) {
            val board = List(size) { symbols[random.nextInt(symbols.size)] }
            if (findMatches(board).isEmpty()) return board
        }
        return fallback(symbols)
    }

    fun reflow(board: List<GameSymbol>, symbols: List<GameSymbol>, random: Random): List<GameSymbol> {
        val pool = board.toMutableList()
        repeat(GameConfig.GENERATOR_ATTEMPTS) {
            pool.shuffle(random)
            val candidate = pool.toList()
            if (findMatches(candidate).isEmpty() && findValidSwap(candidate) != null) return candidate
        }
        return invoke(symbols, random)
    }

    private fun fallback(symbols: List<GameSymbol>): List<GameSymbol> {
        val count = symbols.size
        val board = MutableList(GameConfig.COLS * GameConfig.ROWS) { symbols[0] }
        for (row in 0 until GameConfig.ROWS) {
            for (col in 0 until GameConfig.COLS) {
                board[cellIndex(row, col)] = symbols[(col + 2 * row) % count]
            }
        }
        return board
    }
}
