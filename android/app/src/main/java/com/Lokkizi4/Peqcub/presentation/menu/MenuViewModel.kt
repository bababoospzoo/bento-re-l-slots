package com.Lokkizi4.Peqcub.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lokkizi4.Peqcub.data.sample.SampleData
import com.Lokkizi4.Peqcub.domain.model.GameSettings
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import com.Lokkizi4.Peqcub.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val dialog = MutableStateFlow(MenuDialog.NONE)

    val uiState: StateFlow<MenuUiState> = combine(
        progressRepository.progress,
        settingsRepository.settings,
        dialog
    ) { progress, settings, openDialog ->
        val nextIndex = (progress.unlockedNodes - 1).coerceIn(0, SampleData.storyNodes.lastIndex)
        val fragmentRes = if (progress.unlockedNodes > 1) {
            SampleData.nodeAt(progress.unlockedNodes - 2).fragmentRes
        } else {
            0
        }
        MenuUiState(
            unlockedNodes = progress.unlockedNodes,
            bestSignal = progress.bestSignal,
            nextNodeIndex = nextIndex,
            nextNodeNameRes = SampleData.nodeAt(nextIndex).nameRes,
            lastFragmentRes = fragmentRes,
            settings = settings,
            dialog = openDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MenuUiState(nextNodeNameRes = SampleData.nodeAt(0).nameRes)
    )

    fun openRules() {
        dialog.update { MenuDialog.RULES }
    }

    fun openSettings() {
        dialog.update { MenuDialog.SETTINGS }
    }

    fun closeDialog() {
        dialog.update { MenuDialog.NONE }
    }

    fun setSymbolMarks(enabled: Boolean) {
        updateSettings { it.copy(symbolMarks = enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        updateSettings { it.copy(reducedMotion = enabled) }
    }

    fun setHintAssist(enabled: Boolean) {
        updateSettings { it.copy(hintAssist = enabled) }
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        settingsRepository.save(transform(settingsRepository.settings.value))
    }
}
