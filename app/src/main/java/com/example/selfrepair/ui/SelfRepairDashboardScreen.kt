package com.example.selfrepair.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.selfrepair.model.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfRepairDashboardScreen(
    overallHealth: SystemHealthState,
    componentHealthList: List<ComponentHealth>,
    auditLogs: List<RepairAuditEntry>,
    errorKnowledgeGraph: List<ErrorKnowledgeNode>,
    diagnosticResults: List<DiagnosticTestResult>,
    isRunningDiagnostics: Boolean,
    lastRepairMessage: String?,
    onRunDiagnostics: () -> Unit,
    onSimulateFailure: (ErrorType) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Autonomous Self-Repair Engine", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Continuous Diagnosis, Auto-Healing & Safety", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    val healthColor = when (overallHealth) {
                        SystemHealthState.HEALTHY -> Color(0xFF4CAF50)
                        SystemHealthState.DEGRADED -> Color(0xFF29B6F6)
                        SystemHealthState.WARNING -> Color(0xFFFFA726)
                        SystemHealthState.ERROR -> Color(0xFFEF5350)
                        SystemHealthState.CRITICAL -> Color(0xFFB71C1C)
                    }
                    AssistChip(
                        onClick = {},
                        label = { Text(overallHealth.name, fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(healthColor)
                            )
                        },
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
            if (!lastRepairMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(lastRepairMessage, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("System Health") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Self-Healing") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Audit & Tracing") })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Knowledge") })
            }

            when (selectedTab) {
                0 -> SystemHealthTab(componentHealthList = componentHealthList)
                1 -> SelfHealingTab(
                    diagnosticResults = diagnosticResults,
                    isRunningDiagnostics = isRunningDiagnostics,
                    onRunDiagnostics = onRunDiagnostics,
                    onSimulateFailure = onSimulateFailure
                )
                2 -> AuditAndTracingTab(auditLogs = auditLogs)
                3 -> KnowledgeGraphTab(knowledgeList = errorKnowledgeGraph)
            }
        }
    }
}

@Composable
fun SystemHealthTab(componentHealthList: List<ComponentHealth>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Real-Time Component Telemetry", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(componentHealthList) { comp ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(comp.component.displayName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(comp.metricValue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(comp.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (comp.state) {
                            SystemHealthState.HEALTHY -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                            SystemHealthState.DEGRADED -> Color(0xFF29B6F6).copy(alpha = 0.2f)
                            SystemHealthState.WARNING -> Color(0xFFFFA726).copy(alpha = 0.2f)
                            SystemHealthState.ERROR -> Color(0xFFEF5350).copy(alpha = 0.2f)
                            SystemHealthState.CRITICAL -> Color(0xFFB71C1C).copy(alpha = 0.2f)
                        }
                    ) {
                        Text(
                            text = comp.state.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SelfHealingTab(
    diagnosticResults: List<DiagnosticTestResult>,
    isRunningDiagnostics: Boolean,
    onRunDiagnostics: () -> Unit,
    onSimulateFailure: (ErrorType) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Self-Diagnostic Suite", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Runs automated validation across all audio, AI, database, memory, and accessibility components.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRunDiagnostics,
                        enabled = !isRunningDiagnostics
                    ) {
                        if (isRunningDiagnostics) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Running Diagnostics...")
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Run Full Diagnostics")
                        }
                    }
                }
            }
        }

        if (diagnosticResults.isNotEmpty()) {
            item {
                Text("Diagnostic Validation Results", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            items(diagnosticResults) { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.component.displayName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(res.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF4CAF50).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = res.status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Simulate Subsystem Failures & Auto-Healing", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Test Level 1-8 recovery hierarchy, root cause analysis, and safety rollbacks.", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { onSimulateFailure(ErrorType.TIMEOUT) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("API Timeout (Local Fallback)", fontSize = 11.sp)
                    }
                    FilledTonalButton(
                        onClick = { onSimulateFailure(ErrorType.UI_ELEMENT_NOT_FOUND) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("UI Selector Missing (OCR)", fontSize = 11.sp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { onSimulateFailure(ErrorType.VOICE_RECOGNITION_FAILURE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Audio Focus Lost (Rebind)", fontSize = 11.sp)
                    }
                    FilledTonalButton(
                        onClick = { onSimulateFailure(ErrorType.DB_ERROR) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("DB Lock (Snapshot Restore)", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AuditAndTracingTab(auditLogs: List<RepairAuditEntry>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Self-Repair Audit Trail & Root-Cause Traces", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Immutable log of all detected errors, root causes, repair levels, and rollbacks.", style = MaterialTheme.typography.bodySmall)
        }

        if (auditLogs.isEmpty()) {
            item {
                Text("No repair events recorded. All subsystems operating normally.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        items(auditLogs.reversed()) { entry ->
            val dateStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(entry.timestamp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${entry.errorType.name} (Level ${entry.repairLevel.levelNumber})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(entry.diagnosisSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Action: ${entry.actionTaken}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (entry.isSuccess) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFFEF5350).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (entry.isSuccess) "REPAIRED" else "FAILED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                        if (entry.isAutoRepaired) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF0288D1).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "AUTONOMOUS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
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
fun KnowledgeGraphTab(knowledgeList: List<ErrorKnowledgeNode>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Error Knowledge Graph & Reusable Fixes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Continuous learning from past faults to accelerate future auto-healing passes.", style = MaterialTheme.typography.bodySmall)
        }

        items(knowledgeList) { node ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(node.errorPattern, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF4CAF50).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${(node.successRate * 100).toInt()}% Success (${node.timesApplied}x)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Component: ${node.component} | Root Cause: ${node.rootCause}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Best Strategy: ${node.bestRepairStrategy}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
