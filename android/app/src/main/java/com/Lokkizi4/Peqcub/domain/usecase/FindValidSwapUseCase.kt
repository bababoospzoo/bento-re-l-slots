package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.cellIndex

class FindValidSwapUseCase(
    private val applySwap: ApplySwapUseCase,
    private val findMatches: FindMatchesUseCase
) {

    operator fun invoke(board: List<GameSymbol>): Pair<Int, Int>? {
        for (row in 0 until GameConfig.ROWS) {
            for (col in 0 until GameConfig.COLS) {
                val origin = cellIndex(row, col)
                if (col + 1 < GameConfig.COLS) {
                    val right = cellIndex(row, col + 1)
                    if (findMatches(applySwap(board, origin, right)).isNotEmpty()) return origin to right
                }
                if (row + 1 < GameConfig.ROWS) {
                    val below = cellIndex(row + 1, col)
                    if (findMatches(applySwap(board, origin, below)).isNotEmpty()) return origin to below
                }
            }
        }
        return null
    }
}
