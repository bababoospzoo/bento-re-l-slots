package com.Lokkizi4.Peqcub.domain.usecase

import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.PlayerProgress
import kotlin.math.max
import kotlin.math.min

class UnlockNodeUseCase {
    operator fun invoke(
        current: PlayerProgress,
        nodeIndex: Int,
        won: Boolean,
        signal: Int
    ): PlayerProgress {
        val unlocked = if (won) {
            min(GameConfig.TOTAL_NODES, max(current.unlockedNodes, nodeIndex + 1))
        } else {
            current.unlockedNodes
        }
        return current.copy(
            unlockedNodes = unlocked,
            bestSignal = max(current.bestSignal, signal)
        )
    }
}
