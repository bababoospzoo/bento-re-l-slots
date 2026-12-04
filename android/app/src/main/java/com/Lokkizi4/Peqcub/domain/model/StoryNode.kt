package com.Lokkizi4.Peqcub.domain.model

data class StoryNode(
    val index: Int,
    val nameRes: Int,
    val fragmentRes: Int,
    val symbols: List<GameSymbol>,
    val moves: Int,
    val objectiveTarget: Int
)
