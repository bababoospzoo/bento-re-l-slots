package com.Lokkizi4.Peqcub.presentation.game.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.ui.HudSurface

@Composable
fun FloatingControlBar(
    rollEnabled: Boolean,
    hintEnabled: Boolean,
    hintLocked: Boolean,
    onRoll: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val disabledMoves = stringResource(R.string.a11y_disabled_moves)
    val disabledCharge = stringResource(R.string.a11y_disabled_charge)

    HudSurface(
        modifier = modifier.height(60.dp),
        accent = NeonSecondary,
        containerColor = NeonSurface.copy(alpha = 0.92f),
        corner = 16.dp,
        borderAlpha = 0.3f,
        bracketAlpha = 0.5f,
        bracketArm = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onRoll,
                enabled = rollEnabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextMuted
                ),
                border = BorderStroke(
                    1.dp,
                    if (rollEnabled) NeonSecondary.copy(alpha = 0.55f) else TextMuted.copy(alpha = 0.38f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .semantics { if (!rollEnabled) stateDescription = disabledMoves }
            ) {
                Text(
                    text = stringResource(R.string.roll_grid),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (rollEnabled) TextPrimary else TextMuted
                )
            }
            OutlinedButton(
                onClick = onHint,
                enabled = hintEnabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextMuted
                ),
                border = BorderStroke(
                    1.dp,
                    if (hintEnabled) NeonSecondary.copy(alpha = 0.55f) else TextMuted.copy(alpha = 0.38f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .semantics { if (!hintEnabled) stateDescription = disabledCharge }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.hint),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (hintEnabled) TextPrimary else TextMuted
                    )
                    if (hintLocked) {
                        Text(
                            text = stringResource(R.string.hint_cost),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
