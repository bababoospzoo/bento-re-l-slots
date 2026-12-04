package com.Lokkizi4.Peqcub.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.di.ServiceLocator
import com.Lokkizi4.Peqcub.core.theme.NeonBase
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceAlt
import com.Lokkizi4.Peqcub.core.theme.SymbolKey
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.theme.TextSecondary
import com.Lokkizi4.Peqcub.core.ui.HudSurface
import com.Lokkizi4.Peqcub.core.ui.PrimaryButton
import com.Lokkizi4.Peqcub.core.ui.ScreenBackground
import com.Lokkizi4.Peqcub.core.ui.SecondaryButton
import com.Lokkizi4.Peqcub.core.ui.StatCard
import com.Lokkizi4.Peqcub.domain.model.RoundOutcome
import com.Lokkizi4.Peqcub.domain.model.RoundResult

@Composable
fun GameOverRoute(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onStoryMap: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(
        factory = ServiceLocator.factory(
            nodeIndex = result.nodeIndex,
            attempt = result.attempt,
            roundResult = result
        ),
        key = "gameover_${result.nodeIndex}_${result.attempt}"
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    GameOverScreen(
        state = state,
        onPlayAgain = onPlayAgain,
        onStoryMap = onStoryMap,
        onMenu = onMenu
    )
}

@Composable
fun GameOverScreen(
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onStoryMap: () -> Unit,
    onMenu: () -> Unit
) {
    val result = state.result
    val won = result.won
    val accent = if (won) NeonSecondary else NeonPrimary
    val entry = remember { MutableTransitionState(false).apply { targetState = true } }

    val verdict = when (result.outcome) {
        RoundOutcome.NODE_UNLOCKED -> stringResource(R.string.verdict_unlocked)
        RoundOutcome.REEL_JAMMED -> stringResource(R.string.verdict_jammed)
        RoundOutcome.GRID_DESTABILIZED -> stringResource(R.string.verdict_destabilized)
    }

    val cards = buildList {
        if (result.signal > 0) {
            add(Triple(result.signal.toString(), stringResource(R.string.label_signal), NeonSecondary))
        }
        if (result.objectivesDone > 0) {
            add(
                Triple(
                    stringResource(
                        R.string.format_fraction,
                        result.objectivesDone,
                        result.objectiveTarget
                    ),
                    stringResource(R.string.label_objectives),
                    SymbolKey
                )
            )
        }
        if (result.bestChain > 1) {
            add(
                Triple(
                    stringResource(R.string.format_chain, result.bestChain),
                    stringResource(R.string.label_chain),
                    NeonPrimary
                )
            )
        }
        if (state.bestSignal > 0) {
            add(Triple(state.bestSignal.toString(), stringResource(R.string.label_best), TextSecondary))
        }
    }.take(3)

    ScreenBackground(
        overlay = Brush.verticalGradient(
            if (won) {
                listOf(NeonSurfaceAlt.copy(alpha = 0.88f), NeonBase)
            } else {
                listOf(NeonSurface.copy(alpha = 0.92f), NeonBase)
            }
        ),
        bloom = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
            radius = 620f
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visibleState = entry,
                enter = fadeIn(tween(280)) + scaleIn(
                    initialScale = 0.9f,
                    animationSpec = spring(dampingRatio = 0.5f, stiffness = 260f)
                )
            ) {
                HudSurface(
                    accent = accent,
                    borderAlpha = 0.35f,
                    bracketArm = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(
                                R.string.format_node,
                                result.nodeIndex + 1,
                                stringResource(state.nodeNameRes)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = verdict,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                shadow = Shadow(color = accent, blurRadius = 22f)
                            ),
                            color = accent,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (state.fragmentRes != 0) {
                                stringResource(state.fragmentRes)
                            } else {
                                stringResource(R.string.result_loss_subtitle)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 3
                        )
                    }
                }
            }

            if (cards.size >= 2) {
                Spacer(modifier = Modifier.height(18.dp))
                AnimatedVisibility(
                    visibleState = entry,
                    enter = fadeIn(tween(260)) + slideInVertically { it / 5 }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        cards.forEach { card ->
                            StatCard(
                                value = card.first,
                                label = card.second,
                                accent = card.third,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.story_map),
                onClick = onStoryMap
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                leadingIcon = painterResource(R.drawable.icon_home)
            )
        }
    }
}
