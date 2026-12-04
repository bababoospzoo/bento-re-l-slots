package com.Lokkizi4.Peqcub.domain.model

enum class RoundOutcome {
    NODE_UNLOCKED,
    REEL_JAMMED,
    GRID_DESTABILIZED
}

data class RoundResult(
    val nodeIndex: Int = 0,
    val attempt: Int = 1,
    val outcome: RoundOutcome = RoundOutcome.REEL_JAMMED,
    val signal: Int = 0,
    val objectivesDone: Int = 0,
    val objectiveTarget: Int = 0,
    val bestChain: Int = 1
) {
    val won: Boolean
        get() = outcome == RoundOutcome.NODE_UNLOCKED
}
