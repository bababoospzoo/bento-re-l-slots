package com.Lokkizi4.Peqcub.presentation.storymap

import com.Lokkizi4.Peqcub.core.config.GameConfig

enum class NodeState {
    UNLOCKED,
    CURRENT,
    LOCKED
}

data class StoryNodeItem(
    val index: Int,
    val nameRes: Int,
    val fragmentRes: Int,
    val state: NodeState
) {
    val playable: Boolean
        get() = state != NodeState.LOCKED
}

data class StoryMapUiState(
    val nodes: List<StoryNodeItem> = emptyList(),
    val unlockedNodes: Int = 1,
    val totalNodes: Int = GameConfig.TOTAL_NODES,
    val reducedMotion: Boolean = false,
    val lockedToast: Boolean = false
)
