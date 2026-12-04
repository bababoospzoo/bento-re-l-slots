package com.Lokkizi4.Peqcub.presentation.storymap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.data.sample.SampleData
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import com.Lokkizi4.Peqcub.domain.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StoryMapViewModel(
    progressRepository: ProgressRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val lockedToast = MutableStateFlow(false)
    private var toastJob: Job? = null

    val uiState: StateFlow<StoryMapUiState> = combine(
        progressRepository.progress,
        settingsRepository.settings,
        lockedToast
    ) { progress, settings, toast ->
        val unlocked = progress.unlockedNodes.coerceIn(1, GameConfig.TOTAL_NODES)
        StoryMapUiState(
            nodes = buildNodes(unlocked),
            unlockedNodes = unlocked,
            totalNodes = GameConfig.TOTAL_NODES,
            reducedMotion = settings.reducedMotion,
            lockedToast = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = StoryMapUiState(nodes = buildNodes(1))
    )

    fun onLockedNode() {
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            lockedToast.value = true
            delay(GameConfig.TOAST_MS)
            lockedToast.value = false
        }
    }

    private fun buildNodes(unlocked: Int): List<StoryNodeItem> = SampleData.storyNodes.map { node ->
        val state = when {
            node.index < unlocked - 1 -> NodeState.UNLOCKED
            node.index == unlocked - 1 -> NodeState.CURRENT
            else -> NodeState.LOCKED
        }
        StoryNodeItem(
            index = node.index,
            nameRes = node.nameRes,
            fragmentRes = node.fragmentRes,
            state = state
        )
    }
}
