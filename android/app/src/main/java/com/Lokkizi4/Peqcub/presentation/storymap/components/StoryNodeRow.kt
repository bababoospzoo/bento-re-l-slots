package com.Lokkizi4.Peqcub.presentation.storymap.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.theme.TextSecondary
import com.Lokkizi4.Peqcub.core.ui.HudSurface
import com.Lokkizi4.Peqcub.presentation.storymap.NodeState
import com.Lokkizi4.Peqcub.presentation.storymap.StoryNodeItem

private val RowHeight = 86.dp
private val LaneWidth = 96.dp
private val ChipSize = 56.dp

@Composable
fun StoryNodeRow(
    item: StoryNodeItem,
    isLast: Boolean,
    nextLocked: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "node")
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring"
    )

    val current = item.state == NodeState.CURRENT
    val ringAlpha = if (current && !reducedMotion) pulse else 1f
    val accent = when (item.state) {
        NodeState.UNLOCKED -> NeonPrimary
        NodeState.CURRENT -> NeonSecondary
        NodeState.LOCKED -> TextMuted
    }
    val fill = when (item.state) {
        NodeState.UNLOCKED -> NeonPrimary
        NodeState.CURRENT -> NeonSurface
        NodeState.LOCKED -> NeonSurface
    }
    val indexColor = when (item.state) {
        NodeState.UNLOCKED -> TextPrimary
        NodeState.CURRENT -> NeonSecondary
        NodeState.LOCKED -> TextMuted.copy(alpha = 0.6f)
    }
    val laneX = if (item.index % 2 == 0) 30.dp else 62.dp
    val nextLaneX = if ((item.index + 1) % 2 == 0) 30.dp else 62.dp
    val stateText = stringResource(
        if (item.playable) R.string.a11y_unlocked else R.string.a11y_locked
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(RowHeight)
    ) {
        Box(
            modifier = Modifier
                .width(LaneWidth)
                .fillMaxHeight()
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val centerY = size.height / 2f
                val radius = ChipSize.toPx() / 2f
                val thisX = laneX.toPx()
                val nextX = nextLaneX.toPx()
                val line = NeonSecondary.copy(alpha = 0.25f)
                val dashes = PathEffect.dashPathEffect(floatArrayOf(8f, 10f))
                if (item.index > 0) {
                    drawLine(
                        color = line,
                        start = Offset(thisX, 0f),
                        end = Offset(thisX, centerY - radius),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = if (item.state == NodeState.LOCKED) dashes else null
                    )
                }
                if (!isLast) {
                    drawLine(
                        color = line,
                        start = Offset(thisX, centerY + radius),
                        end = Offset(nextX, size.height),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = if (nextLocked) dashes else null
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = laneX - ChipSize / 2)
                    .size(ChipSize)
                    .clip(CircleShape)
                    .background(fill)
                    .border(2.dp, accent.copy(alpha = ringAlpha), CircleShape)
                    .clickable(onClick = onClick)
                    .semantics { stateDescription = stateText },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.format_node_index, item.index + 1),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    color = indexColor
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        HudSurface(
            modifier = Modifier
                .weight(1f)
                .height(70.dp)
                .align(Alignment.CenterVertically),
            accent = accent,
            borderAlpha = if (item.playable) 0.34f else 0.14f,
            bracketAlpha = if (item.playable) 0.5f else 0.2f,
            bracketArm = 10.dp,
            corner = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(item.nameRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (item.playable) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                when (item.state) {
                    NodeState.UNLOCKED -> Text(
                        text = stringResource(item.fragmentRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    NodeState.CURRENT -> Text(
                        text = stringResource(
                            if (item.index == 0) R.string.node_first_hint
                            else R.string.node_current_hint
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    NodeState.LOCKED -> Text(
                        text = stringResource(R.string.format_locked_node, item.index),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
