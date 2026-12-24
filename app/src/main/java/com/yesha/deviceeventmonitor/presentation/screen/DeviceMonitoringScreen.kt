package com.yesha.deviceeventmonitor.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yesha.deviceeventmonitor.R
import com.yesha.deviceeventmonitor.presentation.components.DeviceEventItem
import com.yesha.deviceeventmonitor.presentation.components.MonitoringControlButtons
import com.yesha.deviceeventmonitor.presentation.components.MonitoringStatsCard
import com.yesha.deviceeventmonitor.presentation.components.MonitoringStatusIndicator
import com.yesha.deviceeventmonitor.presentation.components.StopMonitoringDialog
import com.yesha.deviceeventmonitor.presentation.viewmodel.DeviceMonitoringViewModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import com.yesha.deviceeventmonitor.domain.model.EventSeverity

/**
 * Displays device monitoring status, event statistics, controls, and recent events.
 *
 * @param onStartMonitoring Callback to start monitoring through the foreground service.
 * @param onStopMonitoring Callback to stop monitoring through the foreground service.
 * @param viewModel Supplies the UI state and event-related actions.
 */
@Composable
fun DeviceMonitoringScreen(
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit,
    viewModel: DeviceMonitoringViewModel = koinViewModel()
) {
    // Collects UI state in a lifecycle-aware manner.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Controls the visibility of the stop confirmation dialog.
    var showStopDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall
                        )

                        MonitoringStatusIndicator(
                            isMonitoring = uiState.isMonitoring
                        )
                    }
                }

                item {
                    MonitoringStatsCard(
                        totalEvents = uiState.totalEventsReceived,
                        warningCount = uiState.warningCount
                    )
                }

                item {
                    MonitoringControlButtons(
                        isMonitoring = uiState.isMonitoring,
                        onStartClick = onStartMonitoring,
                        onStopClick = {
                            showStopDialog = true
                        }
                    )
                }

                item {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.recent_events),
                            style = MaterialTheme.typography.titleMedium
                        )

                        TextButton(
                            onClick = viewModel::clearEvents,
                            enabled = uiState.events.isNotEmpty()
                        ) {
                            Text(stringResource(R.string.clear_events))
                        }
                    }
                }

                // Allows users to filter events by severity.
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedSeverity == null,
                            onClick = {
                                viewModel.updateSeverityFilter(null)
                            },
                            label = { Text("All") }
                        )

                        EventSeverity.entries.forEach { severity ->
                            FilterChip(
                                selected = uiState.selectedSeverity == severity,
                                onClick = {
                                    viewModel.updateSeverityFilter(severity)
                                },
                                label = {
                                    Text(severity.name)
                                }
                            )
                        }
                    }
                }

                if (uiState.events.isEmpty()) {
                    item {
                        Text(
                            text = if (uiState.selectedSeverity == null) {
                                stringResource(R.string.no_events_received)
                            } else {
                                "No events found for ${uiState.selectedSeverity?.name}"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    // Stable event IDs help LazyColumn track items efficiently.
                    items(
                        items = uiState.events,
                        key = { event -> event.id }
                    ) { event ->
                        DeviceEventItem(event = event)
                    }
                }
            }
        }
    }

    // Confirms the user's intention before stopping monitoring.
    if (showStopDialog) {
        StopMonitoringDialog(
            onConfirm = {
                showStopDialog = false
                onStopMonitoring()
            },
            onDismiss = {
                showStopDialog = false
            }
        )
    }
}
