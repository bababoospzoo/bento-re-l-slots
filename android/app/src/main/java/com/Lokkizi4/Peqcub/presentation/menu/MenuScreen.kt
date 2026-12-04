package com.Lokkizi4.Peqcub.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.di.ServiceLocator
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonPrimaryDeep
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceAlt
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.ui.BracketFrame
import com.Lokkizi4.Peqcub.core.ui.ScreenBackground
import com.Lokkizi4.Peqcub.core.ui.StatCard
import com.Lokkizi4.Peqcub.presentation.dialog.HowToPlayDialog
import com.Lokkizi4.Peqcub.presentation.dialog.SettingsDialog

@Composable
fun MenuRoute(
    onPlay: (Int) -> Unit,
    onStoryMap: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MenuScreen(
        state = state,
        onPlay = { onPlay(state.nextNodeIndex) },
        onStoryMap = onStoryMap,
        onRules = viewModel::openRules,
        onSettings = viewModel::openSettings,
        onCloseDialog = viewModel::closeDialog,
        onSymbolMarks = viewModel::setSymbolMarks,
        onReducedMotion = viewModel::setReducedMotion,
        onHintAssist = viewModel::setHintAssist
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onStoryMap: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onCloseDialog: () -> Unit,
    onSymbolMarks: (Boolean) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onHintAssist: (Boolean) -> Unit
) {
    val entry = remember { MutableTransitionState(false).apply { targetState = true } }
    val pulseTransition = rememberInfiniteTransition(label = "menu")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val glow = if (state.settings.reducedMotion) 0.55f else pulse
    val showStats = state.bestSignal > 0

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                NeonSurfaceAlt.copy(alpha = 0.74f),
                NeonSurface.copy(alpha = 0.86f),
                NeonSurfaceLow.copy(alpha = 0.92f)
            )
        ),
        bloom = Brush.radialGradient(
            colors = listOf(NeonPrimary.copy(alpha = 0.25f), Color.Transparent),
            radius = 520f
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                IconButton(
                    onClick = onRules,
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = stringResource(R.string.cd_rules),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = NeonSecondary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, NeonSecondary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            ) {
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(
                visibleState = entry,
                enter = fadeIn(tween(260)) + slideInVertically { it / 6 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlayTile(
                        nodeLabel = stringResource(
                            R.string.format_node,
                            state.nextNodeIndex + 1,
                            stringResource(state.nextNodeNameRes)
                        ),
                        glow = glow,
                        onClick = onPlay,
                        modifier = Modifier
                            .weight(if (showStats) 1.6f else 1f)
                            .fillMaxSize()
                    )
                    if (showStats) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                value = stringResource(
                                    R.string.format_fraction,
                                    state.unlockedNodes,
                                    GameConfig.TOTAL_NODES
                                ),
                                label = stringResource(R.string.label_nodes),
                                accent = NeonSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                            StatCard(
                                value = state.bestSignal.toString(),
                                label = stringResource(R.string.label_best),
                                accent = NeonPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = stringResource(R.string.story_map),
                    subtitle = stringResource(
                        R.string.format_fraction,
                        state.unlockedNodes,
                        GameConfig.TOTAL_NODES
                    ),
                    accent = NeonSecondary,
                    onClick = onStoryMap,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                MenuTile(
                    title = stringResource(R.string.rules),
                    subtitle = stringResource(R.string.rules_sub),
                    accent = NeonPrimary,
                    onClick = onRules,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            MenuTile(
                title = stringResource(R.string.settings),
                subtitle = stringResource(
                    R.string.format_settings_summary,
                    stringResource(if (state.settings.symbolMarks) R.string.marks_on else R.string.marks_off),
                    stringResource(if (state.settings.reducedMotion) R.string.motion_low else R.string.motion_full),
                    stringResource(if (state.settings.hintAssist) R.string.hints_on else R.string.hints_off)
                ),
                accent = NeonSecondary,
                onClick = onSettings,
                horizontal = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = if (state.lastFragmentRes != 0) {
                    stringResource(R.string.format_last_fragment, stringResource(state.lastFragmentRes))
                } else {
                    stringResource(R.string.empty_fragments)
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }
    }

    when (state.dialog) {
        MenuDialog.RULES -> HowToPlayDialog(onClose = onCloseDialog)
        MenuDialog.SETTINGS -> SettingsDialog(
            settings = state.settings,
            onSymbolMarks = onSymbolMarks,
            onReducedMotion = onReducedMotion,
            onHintAssist = onHintAssist,
            onClose = onCloseDialog
        )
        MenuDialog.NONE -> Unit
    }
}

@Composable
private fun PlayTile(
    nodeLabel: String,
    glow: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextPrimary
        ),
        border = BorderStroke(1.5.dp, NeonSecondary.copy(alpha = glow)),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.linearGradient(listOf(NeonPrimary, NeonPrimaryDeep)))
            )
            BracketFrame(
                accent = NeonSecondary,
                modifier = Modifier.matchParentSize(),
                armLength = 18.dp,
                alpha = glow,
                inset = 10.dp
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, bottom = 20.dp, end = 16.dp)
            ) {
                Text(
                    text = nodeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFD9EC)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.play),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = NeonSurface.copy(alpha = 0.72f),
            contentColor = TextPrimary
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BracketFrame(
                accent = accent,
                modifier = Modifier.matchParentSize(),
                armLength = 14.dp,
                alpha = 0.55f,
                inset = 8.dp
            )
            if (horizontal) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 18.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}
