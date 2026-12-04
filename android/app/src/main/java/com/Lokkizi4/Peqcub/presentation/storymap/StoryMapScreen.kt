package com.Lokkizi4.Peqcub.presentation.storymap

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.di.ServiceLocator
import com.Lokkizi4.Peqcub.core.theme.NeonBase
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceAlt
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.ui.HintCaption
import com.Lokkizi4.Peqcub.core.ui.ScreenBackground
import com.Lokkizi4.Peqcub.core.ui.ToastStrip
import com.Lokkizi4.Peqcub.presentation.storymap.components.StoryNodeRow

@Composable
fun StoryMapRoute(
    onPlayNode: (Int) -> Unit,
    onBack: () -> Unit
) {
    val viewModel: StoryMapViewModel = viewModel(factory = ServiceLocator.factory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    StoryMapScreen(
        state = state,
        onPlayNode = onPlayNode,
        onLockedNode = viewModel::onLockedNode,
        onBack = onBack
    )
}

@Composable
fun StoryMapScreen(
    state: StoryMapUiState,
    onPlayNode: (Int) -> Unit,
    onLockedNode: () -> Unit,
    onBack: () -> Unit
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                NeonSurfaceLow.copy(alpha = 0.90f),
                NeonSurfaceAlt.copy(alpha = 0.82f),
                NeonBase.copy(alpha = 0.94f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = stringResource(R.string.cd_back),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.story_map),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Text(
                    text = stringResource(
                        R.string.format_fraction,
                        state.unlockedNodes,
                        state.totalNodes
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = FontFamily.Monospace,
                    color = NeonSecondary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(56.dp)
                )
            }

            HintCaption(
                text = stringResource(R.string.story_map_hint),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                state.nodes.forEachIndexed { position, item ->
                    val next = state.nodes.getOrNull(position + 1)
                    StoryNodeRow(
                        item = item,
                        isLast = next == null,
                        nextLocked = next == null || next.state == NodeState.LOCKED,
                        reducedMotion = state.reducedMotion,
                        onClick = {
                            if (item.playable) onPlayNode(item.index) else onLockedNode()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 28.dp)
                .width(220.dp)
        ) {
            ToastStrip(
                text = stringResource(R.string.toast_node_locked),
                visible = state.lockedToast,
                accent = NeonPrimary
            )
        }
    }
}
