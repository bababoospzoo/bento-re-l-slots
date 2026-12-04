package com.Lokkizi4.Peqcub.presentation.menu

import com.Lokkizi4.Peqcub.domain.model.GameSettings

enum class MenuDialog {
    NONE,
    RULES,
    SETTINGS
}

data class MenuUiState(
    val unlockedNodes: Int = 1,
    val bestSignal: Int = 0,
    val nextNodeIndex: Int = 0,
    val nextNodeNameRes: Int = 0,
    val lastFragmentRes: Int = 0,
    val settings: GameSettings = GameSettings(),
    val dialog: MenuDialog = MenuDialog.NONE
)
