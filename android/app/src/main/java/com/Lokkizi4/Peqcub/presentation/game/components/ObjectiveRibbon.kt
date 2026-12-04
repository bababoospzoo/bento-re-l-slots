package com.Lokkizi4.Peqcub.presentation.game.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.ui.HudSurface
import com.Lokkizi4.Peqcub.core.ui.MeterBar
import com.Lokkizi4.Peqcub.core.ui.symbolAccent
import com.Lokkizi4.Peqcub.core.ui.symbolDrawable
import com.Lokkizi4.Peqcub.core.ui.symbolNameRes
import com.Lokkizi4.Peqcub.domain.model.Objective
import com.Lokkizi4.Peqcub.domain.model.ObjectiveType

@Composable
fun ObjectiveRibbon(
    objectives: List<Objective>,
    modifier: Modifier = Modifier
) {
    if (objectives.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        objectives.forEach { objective ->
            AnimatedContent(
                targetState = objective,
                transitionSpec = {
                    (slideInHorizontally { it } + fadeIn(tween(GameConfig.OBJECTIVE_ROTATE_IN_MS)))
                        .togetherWith(
                            scaleOut(targetScale = 0.8f, animationSpec = tween(GameConfig.OBJECTIVE_ROTATE_OUT_MS)) +
                                fadeOut(tween(GameConfig.OBJECTIVE_ROTATE_OUT_MS))
                        )
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                label = "objective"
            ) { current ->
                ObjectiveCard(objective = current)
            }
        }
    }
}

@Composable
private fun ObjectiveCard(objective: Objective) {
    val accent = objective.symbol?.let { symbolAccent(it) } ?: NeonSecondary
    val caption = when (objective.type) {
        ObjectiveType.COLLECT -> stringResource(
            R.string.objective_collect,
            objective.target,
            stringResource(objective.symbol?.let { symbolNameRes(it) } ?: R.string.symbol_prism)
        )

        ObjectiveType.SHAPE -> stringResource(R.string.objective_shape, objective.target)
        ObjectiveType.CHAIN -> stringResource(R.string.objective_chain, objective.target)
        ObjectiveType.PATH -> stringResource(R.string.objective_path, objective.target)
    }

    HudSurface(
        modifier = Modifier.fillMaxHeight(),
        accent = accent,
        containerColor = NeonSurface.copy(alpha = 0.8f),
        corner = 12.dp,
        borderAlpha = 0.4f,
        bracketAlpha = 0.4f,
        bracketArm = 9.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (objective.symbol != null) {
                    Image(
                        painter = painterResource(symbolDrawable(objective.symbol)),
                        contentDescription = stringResource(symbolNameRes(objective.symbol)),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                }
                Text(
                    text = stringResource(
                        R.string.format_fraction,
                        objective.progress.coerceAtMost(objective.target),
                        objective.target
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = accent
                )
            }
            MeterBar(
                progress = if (objective.target == 0) 0f else objective.progress.toFloat() / objective.target,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
