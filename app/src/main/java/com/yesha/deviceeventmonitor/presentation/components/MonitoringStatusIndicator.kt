package com.yesha.deviceeventmonitor.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yesha.deviceeventmonitor.R

/**
 * Displays the current device monitoring status using a colored indicator and label.
 *
 * @param isMonitoring Indicates whether device monitoring is currently active.
 * @param modifier Modifier applied to the status indicator.
 */
@Composable
fun MonitoringStatusIndicator(
    isMonitoring: Boolean,
    modifier: Modifier = Modifier
) {
    // Uses green for active monitoring and gray for stopped monitoring.
    val statusColor = if (isMonitoring) {
        Color(0xFF2E9D62)
    } else {
        Color(0xFF858585)
    }

    val statusText = if (isMonitoring) {
        stringResource(R.string.monitoring_active)
    } else {
        stringResource(R.string.monitoring_stopped)
    }

    Row(
        modifier = modifier
            .background(
                color = statusColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Small colored dot provides a quick visual status indicator.
        Box(
            modifier = Modifier
                .background(statusColor, CircleShape)
                .padding(4.dp)
        )

        Text(
            text = statusText,
            color = statusColor,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
