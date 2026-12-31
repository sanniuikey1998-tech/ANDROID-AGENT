package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entities.ActionLogEntity
import com.example.errorboundary.model.DeveloperDiagnosticLogEntry
import com.example.errorboundary.model.SubsystemDomain
import com.example.errorboundary.model.SubsystemHealthState
import com.example.errorboundary.model.SubsystemStatus
import com.example.errorboundary.model.UserLogEntry
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogsScreen(
    logs: List<ActionLogEntity>,
    userLogs: List<UserLogEntry> = emptyList(),
    developerLogs: List<DeveloperDiagnosticLogEntry> = emptyList(),
    subsystemHealth: Map<SubsystemDomain, SubsystemHealthState> = emptyMap(),
    onClearLogs: () -> Unit,
    onClearUserLogs: () -> Unit = {},
    onClearDevLogs: () -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("User Activity", "Developer Diag", "Subsystems", "Action Steps")
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Observability & Logs",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Dual Observability: Clean User Feedback & Tech Diagnostics",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = {
                    when (selectedTabIndex) {
                        0 -> onClearUserLogs()
                        1 -> onClearDevLogs()
                        3 -> onClearLogs()
                        else -> {}
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("clear_logs_button")
            ) {
                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tabs
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = DarkSurface,
            contentColor = ElegantLavender,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = ElegantLavender
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTabIndex) {
            0 -> UserLogsView(userLogs = userLogs, dateFormat = dateFormat)
            1 -> DeveloperLogsView(devLogs = developerLogs, dateFormat = dateFormat)
            2 -> SubsystemsHealthView(subsystemHealth = subsystemHealth)
            3 -> ActionStepsView(logs = logs, dateFormat = dateFormat)
        }
    }
}

@Composable
fun UserLogsView(
    userLogs: List<UserLogEntry>,
    dateFormat: SimpleDateFormat
) {
    if (userLogs.isEmpty()) {
        EmptyLogPlaceholder(message = "No user events recorded yet.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(userLogs.reversed(), key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, if (log.isActionItem) SoftAmberWarning.copy(alpha = 0.4f) else DarkSurfaceBorder),
                    modifier = Modifier.fillMaxWidth().testTag("user_log_${log.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (log.isActionItem) SoftAmberWarning.copy(alpha = 0.2f) else SoftIceBlue.copy(alpha = 0.2f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (log.isActionItem) Icons.Default.BugReport else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (log.isActionItem) SoftAmberWarning else SoftIceBlue,
                                modifier = Modifier.padding(6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.message,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary
                            )
                            Text(
                                text = "[${log.category}] • ${dateFormat.format(Date(log.timestamp))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperLogsView(
    devLogs: List<DeveloperDiagnosticLogEntry>,
    dateFormat: SimpleDateFormat
) {
    if (devLogs.isEmpty()) {
        EmptyLogPlaceholder(message = "No developer diagnostic logs recorded.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(devLogs.reversed(), key = { it.id }) { log ->
                val severityColor = when (log.severity) {
                    com.example.errorboundary.model.ErrorSeverity.INFO -> SoftIceBlue
                    com.example.errorboundary.model.ErrorSeverity.WARNING -> SoftAmberWarning
                    com.example.errorboundary.model.ErrorSeverity.RECOVERABLE -> ElegantLavender
                    com.example.errorboundary.model.ErrorSeverity.TASK_FAILURE -> SoftCoralRed
                    com.example.errorboundary.model.ErrorSeverity.CRITICAL -> DangerRed
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, severityColor.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("dev_log_${log.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = severityColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = log.domain.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = severityColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Text(
                                text = "(${log.severity.name})",
                                fontSize = 11.sp,
                                color = severityColor,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Text(
                                text = dateFormat.format(Date(log.timestamp)),
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = log.technicalError,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimary
                        )

                        if (log.recoveryAttempted.isNotBlank()) {
                            Text(
                                text = "Recovery: ${log.recoveryAttempted}",
                                fontSize = 11.sp,
                                color = NeonGreen
                            )
                        }

                        if (log.stackTrace.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0F172A))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = log.stackTrace,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = SoftCoralRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubsystemsHealthView(
    subsystemHealth: Map<SubsystemDomain, SubsystemHealthState>
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        val list = SubsystemDomain.values().toList()
        items(list) { domain ->
            val health = subsystemHealth[domain] ?: SubsystemHealthState(domain)
            val statusColor = when (health.status) {
                SubsystemStatus.ONLINE -> NeonGreen
                SubsystemStatus.DEGRADED -> SoftAmberWarning
                SubsystemStatus.OFFLINE -> DangerRed
            }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth().testTag("subsystem_${domain.name}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = domain.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Status: ${health.status.name} • Failures: ${health.consecutiveFailures}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        if (health.lastError != null) {
                            Text(
                                text = "Last Error: ${health.lastError}",
                                fontSize = 10.sp,
                                color = SoftCoralRed,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionStepsView(
    logs: List<ActionLogEntity>,
    dateFormat: SimpleDateFormat
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredLogs = logs.filter { log ->
        val matchesFilter = when (selectedFilter) {
            "ALL" -> true
            else -> log.level.equals(selectedFilter, ignoreCase = true)
        }
        val matchesSearch = searchQuery.isBlank() ||
                log.title.contains(searchQuery, ignoreCase = true) ||
                log.message.contains(searchQuery, ignoreCase = true)

        matchesFilter && matchesSearch
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Filter logs...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = ElegantLavender,
                unfocusedBorderColor = DarkSurfaceBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth().testTag("logs_search_field")
        )

        Spacer(modifier = Modifier.height(8.dp))

        val filters = listOf("ALL", "FAST_PATH", "AI", "ACTION", "OBSERVATION", "SECURITY", "ERROR")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElegantLavender.copy(alpha = 0.2f),
                        selectedLabelColor = ElegantLavender,
                        containerColor = DarkSurface,
                        labelColor = TextSecondary
                    ),
                    border = BorderStroke(1.dp, if (selectedFilter == filter) ElegantLavender.copy(alpha = 0.5f) else DarkSurfaceBorder)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredLogs.isEmpty()) {
            EmptyLogPlaceholder("No logs matching filter")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredLogs, key = { it.id }) { log ->
                    LogItemCard(log = log, dateFormat = dateFormat)
                }
            }
        }
    }
}

@Composable
fun EmptyLogPlaceholder(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LogItemCard(log: ActionLogEntity, dateFormat: SimpleDateFormat) {
    val tagColor = when (log.level.uppercase()) {
        "FAST_PATH" -> NeonGreen
        "AI" -> ElegantLavender
        "ACTION" -> SoftIceBlue
        "OBSERVATION" -> SoftSageGreen
        "SECURITY" -> SoftAmberWarning
        "ERROR" -> SoftCoralRed
        else -> TextMuted
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkSurfaceBorder),
        modifier = Modifier.fillMaxWidth().testTag("log_item_${log.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = tagColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = log.level,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = tagColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = log.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = dateFormat.format(Date(log.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = log.message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
