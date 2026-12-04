package com.Lokkizi4.Peqcub.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.theme.TextSecondary
import com.Lokkizi4.Peqcub.core.ui.StatCard

@Composable
fun PauseDialog(
    moves: Int,
    signal: Int,
    stability: Int,
    onResume: () -> Unit,
    onSettings: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        shape = RoundedCornerShape(18.dp),
        containerColor = NeonSurfaceLow,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.titleMedium,
                color = NeonPrimary
            )
        },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    value = moves.toString(),
                    label = stringResource(R.string.label_moves),
                    accent = NeonPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = signal.toString(),
                    label = stringResource(R.string.label_signal),
                    accent = NeonSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = stringResource(R.string.format_fraction, stability, GameConfig.STABILITY_MAX),
                    label = stringResource(R.string.label_stability),
                    accent = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.resume),
                    style = MaterialTheme.typography.titleSmall,
                    color = NeonSecondary
                )
            }
        },
        dismissButton = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = onSettings) {
                    Text(
                        text = stringResource(R.string.settings),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                }
                TextButton(onClick = onMenu) {
                    Text(
                        text = stringResource(R.string.menu),
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonPrimary
                    )
                }
            }
        }
    )
}
