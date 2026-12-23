package com.yesha.deviceeventmonitor.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yesha.deviceeventmonitor.R

@Composable
fun MonitoringControlButtons(
    isMonitoring: Boolean,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onStartClick,
            enabled = !isMonitoring,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = stringResource(R.string.start_monitoring),
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onStopClick,
            enabled = isMonitoring,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.stop_monitoring),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
