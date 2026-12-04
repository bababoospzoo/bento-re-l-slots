package com.Lokkizi4.Peqcub.presentation.game.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.ui.BracketFrame
import com.Lokkizi4.Peqcub.core.ui.symbolAccent
import com.Lokkizi4.Peqcub.core.ui.symbolDrawable
import com.Lokkizi4.Peqcub.core.ui.symbolMarkRes
import com.Lokkizi4.Peqcub.core.ui.symbolNameRes
import com.Lokkizi4.Peqcub.domain.model.GameSymbol

@Composable
fun SymbolTile(
    symbol: GameSymbol,
    tileSize: Dp,
    selected: Boolean,
    clearing: Boolean,
    hinted: Boolean,
    invalid: Boolean,
    showMark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = symbolAccent(symbol)
    val selectedState = stringResource(R.string.a11y_selected)
    val idleState = stringResource(R.string.a11y_idle)
    val scale by animateFloatAsState(
        targetValue = when {
            clearing -> 0.1f
            selected -> 1.06f
            hinted -> 1.04f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "tileScale"
    )
    val fade by animateFloatAsState(
        targetValue = if (clearing) 0f else 1f,
        animationSpec = tween(durationMillis = GameConfig.CLEAR_MS.toInt()),
        label = "tileFade"
    )
    val faceColor = if (invalid) NeonPrimary else accent

    Box(
        modifier = modifier
            .size(tileSize)
            .padding(3.dp)
            .scale(scale)
            .alpha(fade)
            .clip(RoundedCornerShape(10.dp))
            .background(faceColor.copy(alpha = if (hinted) 0.3f else 0.14f))
            .border(
                BorderStroke(1.dp, faceColor.copy(alpha = if (selected) 0.9f else 0.4f)),
                RoundedCornerShape(10.dp)
            )
            .semantics { stateDescription = if (selected) selectedState else idleState }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = symbol,
            transitionSpec = {
                (slideInVertically { -it } + fadeIn(tween(220)))
                    .togetherWith(fadeOut(tween(120)))
            },
            label = "tileSymbol"
        ) { current ->
            Image(
                painter = painterResource(symbolDrawable(current)),
                contentDescription = stringResource(symbolNameRes(current)),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(tileSize * 0.62f)
            )
        }
        if (showMark) {
            Text(
                text = stringResource(symbolMarkRes(symbol)),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = accent.copy(alpha = 0.75f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 3.dp)
            )
        }
        if (selected) {
            BracketFrame(
                accent = NeonPrimary,
                modifier = Modifier.fillMaxSize(),
                armLength = 10.dp,
                strokeWidth = 2.dp,
                alpha = 1f,
                inset = 3.dp
            )
        }
    }
}
