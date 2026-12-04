package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.domain.model.GameSymbol

class ApplySwapUseCase {
    operator fun invoke(board: List<GameSymbol>, first: Int, second: Int): List<GameSymbol> {
        if (first !in board.indices || second !in board.indices) return board
        val next = board.toMutableList()
        val keep = next[first]
        next[first] = next[second]
        next[second] = keep
        return next
    }
}
