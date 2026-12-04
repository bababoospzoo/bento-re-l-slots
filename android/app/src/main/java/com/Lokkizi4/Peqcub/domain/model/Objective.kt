package com.Lokkizi4.Peqcub.domain.model

enum class ObjectiveType {
    COLLECT,
    SHAPE,
    CHAIN,
    PATH
}

data class Objective(
    val id: Int,
    val type: ObjectiveType,
    val symbol: GameSymbol?,
    val target: Int,
    val progress: Int = 0
) {
    val done: Boolean
        get() = progress >= target
}

data class ObjectiveUpdate(
    val active: List<Objective>,
    val queue: List<Objective>,
    val completed: Int
)
