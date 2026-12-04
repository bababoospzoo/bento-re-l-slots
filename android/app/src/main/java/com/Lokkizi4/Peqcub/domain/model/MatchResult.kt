package com.Lokkizi4.Peqcub.domain.model

enum class ClearShape {
    LINE,
    SQUARE,
    L_SHAPE,
    T_SHAPE
}

data class MatchGroup(
    val cells: Set<Int>,
    val shape: ClearShape,
    val pivot: Int
)
