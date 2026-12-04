package com.Lokkizi4.Peqcub.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.data.sample.SampleData
import com.Lokkizi4.Peqcub.domain.model.ClearShape
import com.Lokkizi4.Peqcub.domain.model.GameSettings
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.Objective
import com.Lokkizi4.Peqcub.domain.model.RoundOutcome
import com.Lokkizi4.Peqcub.domain.model.RoundResult
import com.Lokkizi4.Peqcub.domain.model.areNeighbours
import com.Lokkizi4.Peqcub.domain.model.colOf
import com.Lokkizi4.Peqcub.domain.model.columnIndices
import com.Lokkizi4.Peqcub.domain.model.crossIndices
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import com.Lokkizi4.Peqcub.domain.repository.SettingsRepository
import com.Lokkizi4.Peqcub.domain.usecase.AdvanceObjectivesUseCase
import com.Lokkizi4.Peqcub.domain.usecase.ApplySwapUseCase
import com.Lokkizi4.Peqcub.domain.usecase.ClassifyShapeUseCase
import com.Lokkizi4.Peqcub.domain.usecase.CollapseBoardUseCase
import com.Lokkizi4.Peqcub.domain.usecase.FindMatchesUseCase
import com.Lokkizi4.Peqcub.domain.usecase.FindValidSwapUseCase
import com.Lokkizi4.Peqcub.domain.usecase.GenerateBoardUseCase
import com.Lokkizi4.Peqcub.domain.usecase.ScoreRoundUseCase
import com.Lokkizi4.Peqcub.domain.usecase.UnlockNodeUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

sealed interface GameEvent {
    data class Finished(val result: RoundResult) : GameEvent
}

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val nodeIndex: Int,
    private val attempt: Int
) : ViewModel() {

    private val classifyShape = ClassifyShapeUseCase()
    private val findMatches = FindMatchesUseCase(classifyShape)
    private val applySwap = ApplySwapUseCase()
    private val findValidSwap = FindValidSwapUseCase(applySwap, findMatches)
    private val generateBoard = GenerateBoardUseCase(findMatches, findValidSwap)
    private val collapseBoard = CollapseBoardUseCase()
    private val scoreRound = ScoreRoundUseCase()
    private val advanceObjectives = AdvanceObjectivesUseCase()
    private val unlockNode = UnlockNodeUseCase()

    private val node = SampleData.nodeAt(nodeIndex)
    private val random = Random(
        nodeIndex * GameConfig.SEED_PRIME_NODE xor attempt * GameConfig.SEED_PRIME_ATTEMPT
    )

    private var objectiveQueue: List<Objective> = emptyList()
    private var resolveJob: Job? = null
    private var idleJob: Job? = null
    private var toastJob: Job? = null
    private var finished = false

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        startRound()
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    private fun startRound() {
        val board = generateBoard(node.symbols, random)
        val queue = SampleData.objectiveQueue(node, random)
        objectiveQueue = queue.drop(GameConfig.RIBBON_SIZE)
        _uiState.value = GameUiState(
            nodeIndex = nodeIndex,
            nodeNameRes = node.nameRes,
            board = board,
            moves = node.moves,
            objectives = queue.take(GameConfig.RIBBON_SIZE),
            objectiveTarget = node.objectiveTarget,
            inputLocked = false,
            settings = settingsRepository.settings.value
        )
        scheduleIdleHint()
    }

    fun onTileTap(index: Int) {
        val state = _uiState.value
        if (state.inputLocked || state.paused || finished) return
        if (index !in state.board.indices) return
        val selected = state.selected
        when {
            selected == null -> {
                _uiState.update { it.copy(selected = index, hinted = emptySet()) }
                scheduleIdleHint()
            }

            selected == index -> {
                _uiState.update { it.copy(selected = null) }
                scheduleIdleHint()
            }

            areNeighbours(selected, index) -> attemptSwap(selected, index)

            else -> {
                _uiState.update { it.copy(selected = index, hinted = emptySet()) }
                scheduleIdleHint()
            }
        }
    }

    private fun attemptSwap(first: Int, second: Int) {
        idleJob?.cancel()
        resolveJob?.cancel()
        resolveJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    inputLocked = true,
                    selected = null,
                    hinted = emptySet(),
                    swapFrom = first,
                    swapTo = second,
                    toastRes = 0
                )
            }
            delay(GameConfig.SWAP_MS)
            val swapped = applySwap(_uiState.value.board, first, second)
            if (findMatches(swapped).isEmpty()) {
                _uiState.update { it.copy(swapInvalid = true) }
                delay(GameConfig.SWAP_REVERT_MS)
                val stability = _uiState.value.stability - 1
                _uiState.update {
                    it.copy(swapFrom = null, swapTo = null, swapInvalid = false, stability = stability)
                }
                if (stability <= 0) {
                    finish(RoundOutcome.GRID_DESTABILIZED)
                } else {
                    _uiState.update { it.copy(inputLocked = false) }
                    scheduleIdleHint()
                }
            } else {
                val surge = _uiState.value.surgeReady
                _uiState.update {
                    it.copy(
                        board = swapped,
                        swapFrom = null,
                        swapTo = null,
                        moves = if (surge) it.moves else it.moves - 1,
                        charge = if (surge) 0 else it.charge,
                        surgeReady = false
                    )
                }
                resolveCascades(if (surge) crossIndices(second) else emptySet())
            }
        }
    }

    private suspend fun resolveCascades(seed: Set<Int>) {
        var chain = 1
        var bestChain = _uiState.value.bestChain
        var shapeClears = 0
        var pathsFired = 0
        val clearedBySymbol = mutableMapOf<GameSymbol, Int>()
        var extra = seed

        while (true) {
            val board = _uiState.value.board
            val groups = findMatches(board)
            if (groups.isEmpty() && extra.isEmpty()) break

            val cleared = mutableSetOf<Int>()
            groups.forEach { cleared.addAll(it.cells) }
            cleared.addAll(extra)
            extra = emptySet()

            var beam: Int? = null
            var refund = 0
            var stagePaths = 0
            var shapeBest = ClearShape.LINE
            groups.forEach { group ->
                if (group.shape != ClearShape.LINE) {
                    shapeClears++
                    stagePaths++
                    shapeBest = group.shape
                    val column = colOf(group.pivot)
                    beam = column
                    cleared.addAll(columnIndices(column))
                    refund++
                }
            }
            pathsFired += stagePaths

            cleared.forEach { index ->
                val symbol = board[index]
                clearedBySymbol[symbol] = (clearedBySymbol[symbol] ?: 0) + 1
            }

            val gained = scoreRound(cleared.size, shapeBest, chain)
            val chargeGain = (if (chain > 1) GameConfig.CASCADE_CHARGE else 0) +
                stagePaths * GameConfig.BONUS_CHARGE

            _uiState.update {
                it.copy(
                    clearing = cleared,
                    beamColumn = beam,
                    moveRefund = refund > 0,
                    signal = it.signal + gained,
                    moves = it.moves + refund,
                    charge = min(GameConfig.CHARGE_MAX, it.charge + chargeGain)
                )
            }

            val reduced = _uiState.value.settings.reducedMotion
            val beamMs = if (reduced) GameConfig.BONUS_BEAM_REDUCED_MS else GameConfig.BONUS_BEAM_MS
            delay(if (beam != null) beamMs else GameConfig.CLEAR_MS)

            val next = collapseBoard(board, cleared, node.symbols, random)
            _uiState.update {
                it.copy(board = next, clearing = emptySet(), beamColumn = null, moveRefund = false)
            }
            delay(if (reduced) GameConfig.FALL_REDUCED_MS else GameConfig.FALL_MS)

            bestChain = max(bestChain, chain)
            chain++
        }

        val state = _uiState.value
        val update = advanceObjectives(
            active = state.objectives,
            queue = objectiveQueue,
            clearedBySymbol = clearedBySymbol,
            shapeClears = shapeClears,
            bestChain = bestChain,
            pathsFired = pathsFired
        )
        objectiveQueue = update.queue
        val done = state.objectivesDone + update.completed
        _uiState.update {
            it.copy(
                objectives = update.active,
                objectivesDone = done,
                bestChain = bestChain,
                surgeReady = it.charge >= GameConfig.CHARGE_MAX
            )
        }

        when {
            done >= state.objectiveTarget -> finish(RoundOutcome.NODE_UNLOCKED)
            _uiState.value.moves <= 0 -> finish(RoundOutcome.REEL_JAMMED)
            else -> {
                ensurePlayable()
                _uiState.update { it.copy(inputLocked = false) }
                scheduleIdleHint()
            }
        }
    }

    private fun ensurePlayable() {
        val board = _uiState.value.board
        if (findValidSwap(board) != null) return
        val reflowed = generateBoard.reflow(board, node.symbols, random)
        _uiState.update { it.copy(board = reflowed) }
        showToast(R.string.toast_reflow)
    }

    fun onRollGrid() {
        val state = _uiState.value
        if (state.inputLocked || state.paused || finished || state.moves <= 1) return
        resolveJob?.cancel()
        idleJob?.cancel()
        resolveJob = viewModelScope.launch {
            _uiState.update { it.copy(inputLocked = true, selected = null, hinted = emptySet()) }
            val reflowed = generateBoard.reflow(_uiState.value.board, node.symbols, random)
            _uiState.update { it.copy(board = reflowed, moves = it.moves - 1) }
            delay(GameConfig.CLEAR_MS)
            if (_uiState.value.moves <= 0) {
                finish(RoundOutcome.REEL_JAMMED)
            } else {
                _uiState.update { it.copy(inputLocked = false) }
                scheduleIdleHint()
            }
        }
    }

    fun onHint() {
        val state = _uiState.value
        if (state.inputLocked || state.paused || finished) return
        if (!state.settings.hintAssist || state.charge < GameConfig.HINT_COST) return
        val pair = findValidSwap(state.board) ?: return
        _uiState.update {
            it.copy(hinted = setOf(pair.first, pair.second), charge = it.charge - GameConfig.HINT_COST)
        }
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(GameConfig.HINT_PULSE_MS)
            _uiState.update { it.copy(hinted = emptySet()) }
            scheduleIdleHint()
        }
    }

    fun showPause() {
        val state = _uiState.value
        if (state.inputLocked || finished) return
        idleJob?.cancel()
        _uiState.update { it.copy(paused = true, hinted = emptySet()) }
    }

    fun resume() {
        _uiState.update { it.copy(paused = false, settingsOpen = false) }
        scheduleIdleHint()
    }

    fun openSettings() {
        _uiState.update { it.copy(settingsOpen = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(settingsOpen = false) }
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

    fun pause() {
        idleJob?.cancel()
        resolveJob?.cancel()
        toastJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        pause()
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        settingsRepository.save(transform(settingsRepository.settings.value))
    }

    private fun scheduleIdleHint() {
        idleJob?.cancel()
        if (!_uiState.value.settings.hintAssist) return
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_HINT_MS)
            val state = _uiState.value
            if (state.inputLocked || state.paused || finished) return@launch
            val pair = findValidSwap(state.board) ?: return@launch
            _uiState.update { it.copy(hinted = setOf(pair.first, pair.second)) }
            delay(GameConfig.HINT_PULSE_MS)
            _uiState.update { it.copy(hinted = emptySet()) }
        }
    }

    private fun showToast(messageRes: Int) {
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            _uiState.update { it.copy(toastRes = messageRes) }
            delay(GameConfig.TOAST_MS)
            _uiState.update { it.copy(toastRes = 0) }
        }
    }

    private suspend fun finish(outcome: RoundOutcome) {
        if (finished) return
        finished = true
        idleJob?.cancel()
        val state = _uiState.value
        val result = RoundResult(
            nodeIndex = nodeIndex,
            attempt = attempt,
            outcome = outcome,
            signal = state.signal,
            objectivesDone = state.objectivesDone,
            objectiveTarget = state.objectiveTarget,
            bestChain = state.bestChain
        )
        progressRepository.save(
            unlockNode(
                current = progressRepository.progress.value,
                nodeIndex = nodeIndex,
                won = result.won,
                signal = state.signal
            )
        )
        _uiState.update { it.copy(inputLocked = true, selected = null, hinted = emptySet()) }
        _events.send(GameEvent.Finished(result))
    }
}
