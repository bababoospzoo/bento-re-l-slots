package com.Lokkizi4.Peqcub.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.theme.NeonPrimary
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurface
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.core.theme.TextMuted
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.theme.TextSecondary
import com.Lokkizi4.Peqcub.domain.model.GameSettings

@Composable
fun SettingsDialog(
    settings: GameSettings,
    onSymbolMarks: (Boolean) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onHintAssist: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(18.dp),
        containerColor = NeonSurfaceLow,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.titleMedium,
                color = NeonSecondary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingRow(
                    label = stringResource(R.string.setting_marks),
                    checked = settings.symbolMarks,
                    onCheckedChange = onSymbolMarks
                )
                SettingRow(
                    label = stringResource(R.string.setting_motion),
                    checked = settings.reducedMotion,
                    onCheckedChange = onReducedMotion
                )
                SettingRow(
                    label = stringResource(R.string.setting_hints),
                    checked = settings.hintAssist,
                    onCheckedChange = onHintAssist
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(
                    text = stringResource(R.string.close),
                    style = MaterialTheme.typography.titleSmall,
                    color = NeonSecondary
                )
            }
        }
    )
}

@Composable
private fun SettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val state = if (checked) stringResource(R.string.a11y_on) else stringResource(R.string.a11y_off)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { stateDescription = state },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (checked) TextPrimary else TextMuted
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NeonSecondary,
                checkedTrackColor = NeonSurface,
                checkedBorderColor = NeonSecondary,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = NeonSurface,
                uncheckedBorderColor = NeonPrimary.copy(alpha = 0.4f)
            )
        )
    }
}
