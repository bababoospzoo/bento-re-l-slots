package com.Lokkizi4.Peqcub.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lokkizi4.Peqcub.data.sample.SampleData
import com.Lokkizi4.Peqcub.domain.model.RoundResult
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val result: RoundResult = RoundResult(),
    val bestSignal: Int = 0,
    val nodeNameRes: Int = 0,
    val fragmentRes: Int = 0
)

class GameOverViewModel(
    progressRepository: ProgressRepository,
    private val result: RoundResult
) : ViewModel() {

    private val node = SampleData.nodeAt(result.nodeIndex)

    val uiState: StateFlow<GameOverUiState> = progressRepository.progress
        .map { progress ->
            GameOverUiState(
                result = result,
                bestSignal = progress.bestSignal,
                nodeNameRes = node.nameRes,
                fragmentRes = if (result.won) node.fragmentRes else 0
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameOverUiState(result = result, nodeNameRes = node.nameRes)
        )
}
