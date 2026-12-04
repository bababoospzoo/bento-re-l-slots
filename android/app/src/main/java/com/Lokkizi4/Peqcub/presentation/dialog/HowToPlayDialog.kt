package com.Lokkizi4.Peqcub.presentation.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.theme.NeonSecondary
import com.Lokkizi4.Peqcub.core.theme.NeonSurfaceLow
import com.Lokkizi4.Peqcub.core.theme.TextPrimary
import com.Lokkizi4.Peqcub.core.theme.TextSecondary
import com.Lokkizi4.Peqcub.core.ui.symbolDrawable
import com.Lokkizi4.Peqcub.core.ui.symbolNameRes
import com.Lokkizi4.Peqcub.domain.model.GameSymbol

@Composable
fun HowToPlayDialog(onClose: () -> Unit) {
    val steps = listOf(
        GameSymbol.PRISM to R.string.how_to_1,
        GameSymbol.COIL to R.string.how_to_2,
        GameSymbol.KEY to R.string.how_to_3,
        GameSymbol.BLOOM to R.string.how_to_4
    )
    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(18.dp),
        containerColor = NeonSurfaceLow,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.how_to_title),
                style = MaterialTheme.typography.titleMedium,
                color = NeonSecondary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                steps.forEach { step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(symbolDrawable(step.first)),
                            contentDescription = stringResource(symbolNameRes(step.first)),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(step.second),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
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
