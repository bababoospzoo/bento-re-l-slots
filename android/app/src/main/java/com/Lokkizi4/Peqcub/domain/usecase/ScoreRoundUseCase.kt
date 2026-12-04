package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.domain.model.ClearShape

class ScoreRoundUseCase {
    operator fun invoke(clearedTiles: Int, shape: ClearShape, chain: Int): Int {
        val base = clearedTiles * 10
        val shapeBonus = when (shape) {
            ClearShape.SQUARE -> 60
            ClearShape.L_SHAPE -> 40
            ClearShape.T_SHAPE -> 40
            ClearShape.LINE -> 0
        }
        return (base + shapeBonus) * chain
    }
}
