package com.example.developer.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.developer.model.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperOptionsScreen(
    isDeveloperModeEnabled: Boolean,
    isVerboseLogging: Boolean,
    isCrashInterceptorActive: Boolean,
    isPerformingAutoFix: Boolean,
    lastAutoFixReport: String?,
    systemMetrics: DeveloperSystemMetrics,
    capturedLogs: List<CapturedCrashLog>,
    onToggleDeveloperMode: (Boolean) -> Unit,
    onToggleVerboseLogging: (Boolean) -> Unit,
    onToggleCrashInterceptor: (Boolean) -> Unit,
    onTriggerAutoFix: () -> Unit,
    onRestartSubsystem: (SubsystemType) -> Unit,
    onInjectFault: (SimulatedFaultType) -> Unit,
    onClearLogs: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Autonomous Fix", "Telemetry", "Subsystems", "Fault Sandbox", "Error Logs")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Developer Options & Diagnostics", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (isDeveloperModeEnabled) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFF9E9E9E).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (isDeveloperModeEnabled) "ACTIVE" else "DISABLED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDeveloperModeEnabled) Color(0xFF2E7D32) else Color(0xFF616161),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text("Autonomous Self-Repair, Crash Interceptor & Subsystem Controls", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    Switch(
                        checked = isDeveloperModeEnabled,
                        onCheckedChange = onToggleDeveloperMode,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Master Switches Quick Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Crash Interceptor", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = isCrashInterceptorActive,
                            onCheckedChange = onToggleCrashInterceptor
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Verbose Logs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = isVerboseLogging,
                            onCheckedChange = onToggleVerboseLogging
                        )
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 12.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            when (selectedTab) {
                0 -> AutoFixTab(
                    isPerformingAutoFix = isPerformingAutoFix,
                    lastAutoFixReport = lastAutoFixReport,
                    onTriggerAutoFix = onTriggerAutoFix
                )
                1 -> TelemetryTab(systemMetrics = systemMetrics)
                2 -> SubsystemsTab(onRestartSubsystem = onRestartSubsystem)
                3 -> FaultSandboxTab(onInjectFault = onInjectFault)
                4 -> ErrorLogsTab(
                    capturedLogs = capturedLogs,
                    onClearLogs = onClearLogs
                )
            }
        }
    }
}

@Composable
fun AutoFixTab(
    isPerformingAutoFix: Boolean,
    lastAutoFixReport: String?,
    onTriggerAutoFix: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Autonomous One-Click Repair & Fix", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Deep diagnostic scan, memory purge, DB index repair & socket refresh", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onTriggerAutoFix,
                        enabled = !isPerformingAutoFix,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (isPerformingAutoFix) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Auto-Repair in Progress...")
                        } else {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Run AI Self-Repair & Optimization")
                        }
                    }
                }
            }
        }

        if (!lastAutoFixReport.isNullOrBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Diagnostic & Repair Output", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = lastAutoFixReport,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Automated Self-Repair Modules", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            RepairCapabilityItem(
                title = "1. Diagnostic Verification",
                description = "Runs comprehensive health checks across 16 components (CPU, RAM, Audio, Database, AI, Gestures)."
            )
        }
        item {
            RepairCapabilityItem(
                title = "2. Memory & Coroutine Purge",
                description = "Identifies uncollected references, invokes system GC, and clears stale coroutine continuations."
            )
        }
        item {
            RepairCapabilityItem(
                title = "3. SQLite Integrity & Checkpoints",
                description = "Restores database index trees, releases stale transaction locks, and resets corrupted checkpoints."
            )
        }
        item {
            RepairCapabilityItem(
                title = "4. AI Provider & Token Refresh",
                description = "Validates API endpoint latency, renews connection pools, and tests local fallback availability."
            )
        }
        item {
            RepairCapabilityItem(
                title = "5. Audio Focus & Accessibility Rebinding",
                description = "Clears buffer underflows, re-registers Accessibility node cache, and resets mic audio pipeline."
            )
        }
    }
}

@Composable
fun RepairCapabilityItem(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TelemetryTab(systemMetrics: DeveloperSystemMetrics) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Live Hardware & System Telemetry", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("JVM Heap Memory", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${systemMetrics.heapUsedMb} MB / ${systemMetrics.heapMaxMb} MB (${(systemMetrics.heapPercent * 100).toInt()}%)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { systemMetrics.heapPercent.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (systemMetrics.heapPercent > 0.8f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(
                    title = "Active Threads",
                    value = "${systemMetrics.activeThreads}",
                    icon = Icons.Default.List,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "API Latency",
                    value = "${systemMetrics.apiLatencyMs} ms",
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(
                    title = "Database Records",
                    value = "${systemMetrics.totalDbRecords}",
                    icon = Icons.Default.List,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "System Uptime",
                    value = "${systemMetrics.systemUptimeSeconds}s",
                    icon = Icons.Default.DateRange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(
                    title = "Accessibility Bridge",
                    value = if (systemMetrics.isAccessibilityActive) "CONNECTED" else "DISCONNECTED",
                    icon = Icons.Default.Person,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Mic Pipeline",
                    value = if (systemMetrics.isMicActive) "16kHz PCM" else "STANDBY",
                    icon = Icons.Default.Mic,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun SubsystemsTab(onRestartSubsystem: (SubsystemType) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Subsystem Process Control & Recovery", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Force restart individual engine components without restarting the entire application.", style = MaterialTheme.typography.bodySmall)
        }

        items(SubsystemType.values()) { sub ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sub.displayName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Status: Running (Healthy)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32))
                    }
                    FilledTonalButton(
                        onClick = { onRestartSubsystem(sub) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restart", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FaultSandboxTab(onInjectFault: (SimulatedFaultType) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Fault Injection Sandbox & Self-Healing Tests", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Inject synthetic failures to verify that autonomous self-repair and rollback mechanisms execute correctly.", style = MaterialTheme.typography.bodySmall)
        }

        items(SimulatedFaultType.values()) { fault ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fault.displayName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(fault.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { onInjectFault(fault) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Inject", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorLogsTab(
    capturedLogs: List<CapturedCrashLog>,
    onClearLogs: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Captured Faults & Crash Interceptor Logs", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${capturedLogs.size} events captured by interceptor", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onClearLogs) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear")
                }
            }
        }

        if (capturedLogs.isEmpty()) {
            item {
                Text("No exceptions or crash events recorded. System clean.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        items(capturedLogs.reversed()) { log ->
            val dateStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val badgeColor = when (log.severity) {
                                CrashSeverity.INFO -> Color(0xFF29B6F6)
                                CrashSeverity.WARNING -> Color(0xFFFFA726)
                                CrashSeverity.ERROR -> Color(0xFFEF5350)
                                CrashSeverity.CRITICAL -> Color(0xFFD32F2F)
                            }
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(log.source, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(log.errorMessage, fontWeight = FontWeight.Medium, fontSize = 13.sp)

                    if (log.stackTraceSnippet.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = log.stackTraceSnippet,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }

                    if (log.isAutoResolved) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(log.resolutionAction ?: "Auto-repaired", fontSize = 11.sp, color = Color(0xFF2E7D32))
                        }
                    }
                }
            }
        }
    }
}
