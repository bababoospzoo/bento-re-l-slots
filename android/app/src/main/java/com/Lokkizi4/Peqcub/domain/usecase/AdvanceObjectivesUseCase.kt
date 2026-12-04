package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.Objective
import com.Lokkizi4.Peqcub.domain.model.ObjectiveType
import com.Lokkizi4.Peqcub.domain.model.ObjectiveUpdate

class AdvanceObjectivesUseCase {

    operator fun invoke(
        active: List<Objective>,
        queue: List<Objective>,
        clearedBySymbol: Map<GameSymbol, Int>,
        shapeClears: Int,
        bestChain: Int,
        pathsFired: Int
    ): ObjectiveUpdate {
        val pending = queue.toMutableList()
        val next = mutableListOf<Objective>()
        var completed = 0

        for (objective in active) {
            val gain = when (objective.type) {
                ObjectiveType.COLLECT -> clearedBySymbol[objective.symbol] ?: 0
                ObjectiveType.SHAPE -> shapeClears
                ObjectiveType.CHAIN -> if (bestChain >= objective.target) objective.target else 0
                ObjectiveType.PATH -> pathsFired
            }
            val advanced = objective.copy(progress = objective.progress + gain)
            if (advanced.done) {
                completed++
                val replacement = pending.removeFirstOrNull()
                if (replacement != null) next.add(replacement)
            } else {
                next.add(advanced)
            }
        }
        return ObjectiveUpdate(next, pending, completed)
    }
}
