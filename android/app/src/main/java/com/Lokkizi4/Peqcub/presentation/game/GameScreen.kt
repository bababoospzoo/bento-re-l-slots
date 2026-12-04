package com.Lokkizi4.Peqcub.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.di.ServiceLocator
import com.Lokkizi4.Peqcub.core.theme.NeonBase
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.ui.HintCaption
import com.Lokkizi4.Peqcub.core.ui.MeterBar
import com.Lokkizi4.Peqcub.core.ui.ScreenBackground
import com.Lokkizi4.Peqcub.core.ui.ToastStrip
import com.Lokkizi4.Peqcub.domain.model.RoundResult
import com.Lokkizi4.Peqcub.presentation.dialog.PauseDialog
import com.Lokkizi4.Peqcub.presentation.dialog.SettingsDialog
import com.Lokkizi4.Peqcub.presentation.game.components.FloatingControlBar
import com.Lokkizi4.Peqcub.presentation.game.components.ObjectiveRibbon
import com.Lokkizi4.Peqcub.presentation.game.components.ReelBoard
import kotlin.math.floor

@Composable
fun GameRoute(
    nodeIndex: Int,
    attempt: Int,
    onGameOver: (RoundResult) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(
        factory = ServiceLocator.factory(nodeIndex = nodeIndex, attempt = attempt),
        key = "game_${nodeIndex}_$attempt"
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result)
            }
        }
    }

    DisposableEffect(viewModel) {
        onDispose { viewModel.pause() }
    }

    GameScreen(
        state = state,
        onTileTap = viewModel::onTileTap,
        onPause = viewModel::showPause,
        onResume = viewModel::resume,
        onRoll = viewModel::onRollGrid,
        onHint = viewModel::onHint,
        onOpenSettings = viewModel::openSettings,
        onCloseSettings = viewModel::closeSettings,
        onSymbolMarks = viewModel::setSymbolMarks,
        onReducedMotion = viewModel::setReducedMotion,
        onHintAssist = viewModel::setHintAssist,
        onMenu = onMenu
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onTileTap: (Int) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRoll: () -> Unit,
    onHint: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onSymbolMarks: (Boolean) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onHintAssist: (Boolean) -> Unit,
    onMenu: () -> Unit
) {
    val animatedSignal by animateIntAsState(
        targetValue = state.signal,
        animationSpec = tween(durationMillis = 320),
        label = "signal"
    )

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                NeonBase.copy(alpha = 0.82f),
                NeonSurfaceLow.copy(alpha = 0.9f),
                NeonBase.copy(alpha = 0.95f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                moves = state.moves,
                signal = animatedSignal,
                stability = state.stability,
                pauseEnabled = !state.inputLocked,
                onPause = onPause
            )

            Spacer(modifier = Modifier.height(10.dp))

            ObjectiveRibbon(
                objectives = state.objectives,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val frame = 8.dp
                val widthBudget = androidx.compose.ui.unit.min(maxWidth - 14.dp, 380.dp)
                val tileFromWidth = floor(((widthBudget - frame * 2) / GameConfig.COLS).value)
                val tileFromHeight = floor(((maxHeight - 70.dp - frame * 2) / GameConfig.ROWS).value)
                val tile = kotlin.math.min(tileFromWidth, tileFromHeight).coerceAtLeast(36f).dp
                val boardHeight = tile * GameConfig.ROWS + frame * 2

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        ReelBoard(
                            board = state.board,
                            tileSize = tile,
                            frame = frame,
                            selected = state.selected,
                            clearing = state.clearing,
                            hinted = state.hinted,
                            swapFrom = state.swapFrom,
                            swapTo = state.swapTo,
                            swapInvalid = state.swapInvalid,
                            beamColumn = state.beamColumn,
                            showMarks = state.settings.symbolMarks,
                            onTileTap = onTileTap
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        MeterBar(
                            progress = state.charge.toFloat() / GameConfig.CHARGE_MAX,
                            vertical = true,
                            animated = !state.settings.reducedMotion,
                            modifier = Modifier
                                .width(4.dp)
                                .height(boardHeight)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HintCaption(text = stringResource(R.string.control_hint))

                    AnimatedVisibility(
                        visible = state.surgeReady,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(220))
                    ) {
                        Text(
                            text = stringResource(R.string.surge_ready),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        )
                    }
                }

                ToastStrip(
                    text = if (state.toastRes != 0) stringResource(state.toastRes) else "",
                    visible = state.toastRes != 0,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = state.moveRefund,
                        enter = fadeIn(tween(160)),
                        exit = fadeOut(tween(400))
                    ) {
                        Text(
                            text = stringResource(R.string.toast_move_refund),
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonSecondary
                        )
                    }
                }
            }

            FloatingControlBar(
                rollEnabled = !state.inputLocked && state.moves > 1,
                hintEnabled = !state.inputLocked &&
                    state.settings.hintAssist &&
                    state.charge >= GameConfig.HINT_COST,
                hintLocked = state.charge < GameConfig.HINT_COST,
                onRoll = onRoll,
                onHint = onHint,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }

    if (state.paused && !state.settingsOpen) {
        PauseDialog(
            moves = state.moves,
            signal = state.signal,
            stability = state.stability,
            onResume = onResume,
            onSettings = onOpenSettings,
            onMenu = onMenu
        )
    }
    if (state.settingsOpen) {
        SettingsDialog(
            settings = state.settings,
            onSymbolMarks = onSymbolMarks,
            onReducedMotion = onReducedMotion,
            onHintAssist = onHintAssist,
            onClose = onCloseSettings
        )
    }
}

@Composable
private fun GameHeader(
    moves: Int,
    signal: Int,
    stability: Int,
    pauseEnabled: Boolean,
    onPause: () -> Unit
) {
    val stabilityLabel = stringResource(R.string.a11y_stability, stability, GameConfig.STABILITY_MAX)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(NeonBase.copy(alpha = 0.55f))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onPause,
            enabled = pauseEnabled,
            modifier = Modifier.size(48.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                alpha = if (pauseEnabled) 1f else 0.38f,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.label_moves),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = moves.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Monospace,
                color = if (moves <= 3) NeonPrimary else TextPrimary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.label_signal),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = signal.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Monospace,
                color = NeonSecondary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.semantics { stateDescription = stabilityLabel }
            ) {
                for (pip in 1..GameConfig.STABILITY_MAX) {
                    val alive = pip <= stability
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = if (alive) NeonPrimary else Color.Transparent,
                                shape = CircleShape
                            )
                            .border(1.dp, if (alive) NeonPrimary else TextMuted, CircleShape)
                    )
                }
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(NeonSecondary.copy(alpha = 0.16f))
    )
}
