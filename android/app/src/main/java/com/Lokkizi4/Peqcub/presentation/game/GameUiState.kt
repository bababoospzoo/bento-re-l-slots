package com.Lokkizi4.Peqcub.presentation.game

import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.GameSettings
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.Objective

data class GameUiState(
    val nodeIndex: Int = 0,
    val nodeNameRes: Int = 0,
    val board: List<GameSymbol> = emptyList(),
    val selected: Int? = null,
    val clearing: Set<Int> = emptySet(),
    val hinted: Set<Int> = emptySet(),
    val swapFrom: Int? = null,
    val swapTo: Int? = null,
    val swapInvalid: Boolean = false,
    val beamColumn: Int? = null,
    val moveRefund: Boolean = false,
    val moves: Int = 0,
    val signal: Int = 0,
    val stability: Int = GameConfig.STABILITY_MAX,
    val charge: Int = 0,
    val surgeReady: Boolean = false,
    val bestChain: Int = 1,
    val objectives: List<Objective> = emptyList(),
    val objectivesDone: Int = 0,
    val objectiveTarget: Int = 0,
    val inputLocked: Boolean = true,
    val paused: Boolean = false,
    val settingsOpen: Boolean = false,
    val toastRes: Int = 0,
    val settings: GameSettings = GameSettings()
)
