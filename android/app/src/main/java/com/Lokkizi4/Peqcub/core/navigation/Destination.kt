package com.Lokkizi4.Peqcub.core.navigation

import com.Lokkizi4.Peqcub.domain.model.RoundResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val nodeIndex: Int, val attempt: Int) : Screen
    data class GameOver(val result: RoundResult) : Screen
    data object StoryMap : Screen
}
