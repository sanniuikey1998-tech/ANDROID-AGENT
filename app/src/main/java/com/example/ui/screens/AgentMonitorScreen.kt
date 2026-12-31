package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.agent.ActiveAgentStatus
import com.example.core.agent.AgentBrainState
import com.example.data.model.AgentState
import com.example.data.model.AgentTask
import com.example.ui.components.GlassPanel
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DeepCosmicBackground
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.NeonAquaGlow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AgentMonitorScreen(
    agentState: AgentState,
    currentTask: AgentTask?,
    brainState: AgentBrainState?,
    activeStatus: ActiveAgentStatus?,
    onStopAgent: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val currentGoal = currentTask?.goal ?: "Autonomous Agent Active"
    val activeAgent = activeStatus?.activeAgentName ?: "MasterAgent"
    val currentAction = activeStatus?.currentActionDescription ?: "Awaiting user command or autonomous trigger"
    val progress = (currentTask?.progress ?: activeStatus?.progressPercent ?: 0) / 100f
    val currentApp = "Android Native Environment"
    val verificationStatus = if (agentState == AgentState.VERIFYING) "Verifying UI state" else "System Nominal"
    val recoveryStatus = if (agentState == AgentState.RECOVERING) "Recovering step" else "Ready (0 retries)"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepCosmicBackground,
                        Color(0xFF090C16),
                        DeepCosmicBackground
                    )
                )
            )
            .testTag("agent_monitor_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusBarPadding + 8.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("agent_monitor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CelestialCyanGlow
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AUTONOMOUS AGENT MONITOR",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = NeonAquaGlow
                        )
                    )
                    Text(
                        text = "SUB-AGENT COORDINATION & GOAL EXECUTION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            color = TextMuted
                        )
                    )
                }

                // Emergency stop button in header
                IconButton(
                    onClick = onStopAgent,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(DangerRed.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop Agent",
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Current Goal Card
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = DarkCard
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CURRENT GOAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    color = CelestialCyanGlow
                                )
                            )
                            AgentStateBadge(state = agentState)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentGoal,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "EXECUTION PROGRESS",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NeonAquaGlow
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = NeonAquaGlow,
                            trackColor = DarkSurfaceElevated,
                        )
                    }
                }

                // 2. Active Agent & Action Details
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = DarkCard
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow(
                            label = "ACTIVE SUB-AGENT",
                            value = activeAgent,
                            icon = Icons.Default.Hub,
                            accentColor = ElectricVioletGlow
                        )
                        DetailRow(
                            label = "CURRENT ACTION",
                            value = currentAction,
                            icon = Icons.Default.PlayArrow,
                            accentColor = NeonAquaGlow
                        )
                        DetailRow(
                            label = "TARGET APPLICATION",
                            value = currentApp,
                            icon = Icons.Default.Psychology,
                            accentColor = CelestialCyanGlow
                        )
                        DetailRow(
                            label = "VERIFICATION STATUS",
                            value = verificationStatus,
                            icon = Icons.Default.CheckCircle,
                            accentColor = NeonGreen
                        )
                        DetailRow(
                            label = "RECOVERY & SAFETY STATE",
                            value = recoveryStatus,
                            icon = Icons.Default.Security,
                            accentColor = NeonOrange
                        )
                    }
                }

                // 3. Sub-Agent Network Topology
                Text(
                    text = "COORDINATION TOPOLOGY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = CelestialCyanGlow
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                val subAgents = listOf(
                    "MasterAgent" to "Goal decomposition & planning",
                    "ActionAgent" to "Android UI navigation & clicks",
                    "VisionAgent" to "OCR & screenshot understanding",
                    "LearningAgent" to "Autonomous skill acquisition",
                    "ObsidianAgent" to "Markdown vault memory synchronization",
                    "SafetyAgent" to "Risk verification & safety gating"
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    subAgents.forEach { (name, desc) ->
                        val isActive = activeAgent.contains(name, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isActive) ElectricVioletGlow.copy(alpha = 0.2f) else DarkCard)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) NeonAquaGlow else TextMuted)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) TextPrimary else TextSecondary
                                    )
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                            }
                            if (isActive) {
                                Text(
                                    text = "RUNNING",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = NeonAquaGlow
                                    )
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
private fun DetailRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = TextMuted
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            )
        }
    }
}

@Composable
private fun AgentStateBadge(state: AgentState) {
    val (text, color) = when (state) {
        AgentState.IDLE -> "IDLE" to TextMuted
        AgentState.LISTENING -> "LISTENING" to NeonAquaGlow
        AgentState.THINKING -> "THINKING" to ElectricVioletGlow
        AgentState.PLANNING -> "PLANNING" to ElectricVioletGlow
        AgentState.OBSERVING -> "OBSERVING" to CelestialCyanGlow
        AgentState.EXECUTING -> "EXECUTING" to NeonAquaGlow
        AgentState.VERIFYING -> "VERIFYING" to CelestialCyanGlow
        AgentState.RECOVERING -> "RECOVERING" to NeonOrange
        AgentState.WAITING_FOR_USER -> "AWAITING CONFIRMATION" to NeonOrange
        AgentState.COMPLETED -> "COMPLETED" to NeonGreen
        AgentState.FAILED -> "FAILED" to DangerRed
        AgentState.CANCELLED -> "CANCELLED" to DangerRed
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}
