package com.yesha.deviceeventmonitor.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yesha.deviceeventmonitor.R
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DeviceEventItem(
    event: DeviceEvent,
    modifier: Modifier = Modifier
) {
    // Maps severity levels to their corresponding display colors.
    val severityColor = when (event.severity) {
        EventSeverity.INFO -> Color(0xFF2E9D62)
        EventSeverity.WARNING -> Color(0xFFE69A25)
        EventSeverity.ERROR -> Color(0xFFD94B4B)
    }

    val severityText = when (event.severity) {
        EventSeverity.INFO -> stringResource(R.string.info)
        EventSeverity.WARNING -> stringResource(R.string.warning)
        EventSeverity.ERROR -> stringResource(R.string.error)
    }

    // Resolves event types into user-readable messages.
    val eventMessage = when (event.type) {
        DeviceEventType.DEVICE_CONNECTED ->
            stringResource(R.string.event_device_connected)

        DeviceEventType.SENSOR_READING ->
            stringResource(R.string.event_sensor_reading)

        DeviceEventType.STATUS_UPDATED ->
            stringResource(R.string.event_status_updated)

        DeviceEventType.TEMPERATURE_WARNING ->
            stringResource(R.string.event_temperature_warning)

        DeviceEventType.LOW_BATTERY ->
            stringResource(R.string.event_low_battery)

        DeviceEventType.UNEXPECTED_RESPONSE ->
            stringResource(R.string.event_unexpected_response)

        DeviceEventType.COMMUNICATION_TIMEOUT ->
            stringResource(R.string.event_communication_timeout)
    }

    // Reuses the formatted timestamp while the event timestamp remains unchanged.
    val formattedTime = remember(event.timestamp) {
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm:ss a",
            Locale.getDefault()
        ).format(Date(event.timestamp))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = event.id,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = severityText,
                    fontSize = 12.sp,
                    color = severityColor,
                    modifier = Modifier
                        .background(
                            color = severityColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(
                text = eventMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
