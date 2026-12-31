package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AgentState
import com.example.ui.ScreenTab
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DeepCosmicBackground
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonAquaGlow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class NavEntry(
    val tab: ScreenTab,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
fun SideNavigationPanel(
    selectedTab: ScreenTab,
    agentState: AgentState,
    memoryCount: Int,
    isObsidianConnected: Boolean,
    onTabSelected: (ScreenTab) -> Unit,
    onClosePanel: () -> Unit,
    onEmergencyStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navEntries = listOf(
        NavEntry(ScreenTab.HOME, "Home", "Neural Sphere OS", Icons.Default.GraphicEq),
        NavEntry(ScreenTab.HANDS_FREE, "Hands-Free Voice", "Screen-Off & Lock-Screen Security", Icons.Default.Mic),
        NavEntry(ScreenTab.SELF_REPAIR, "Self-Repair Engine", "Autonomous Diagnosis & Healing", Icons.Default.Security),
        NavEntry(ScreenTab.DEVELOPER_OPTIONS, "Developer Options", "Crash Interceptor & Auto-Fix", Icons.Default.Settings),
        NavEntry(ScreenTab.AGI_COGNITIVE, "AGI Cognitive Core", "General Reasoning & Metacognition", Icons.Default.Psychology),
        NavEntry(ScreenTab.PROACTIVE, "Proactive AI", "World Model & Intent Predictions", Icons.Default.Hub),
        NavEntry(ScreenTab.VOICE_AGENT, "Voice", "Continuous Voice & Chat", Icons.Default.Mic),
        NavEntry(ScreenTab.AGENT_MONITOR, "Agent", "Autonomous Goals & Sub-Agents", Icons.Default.Hub),
        NavEntry(ScreenTab.TASKS, "Tasks", "Execution Queue & History", Icons.Default.Assignment),
        NavEntry(ScreenTab.MEMORY, "Memory", "$memoryCount records & skills", Icons.Default.Psychology),
        NavEntry(ScreenTab.OBSIDIAN, "Obsidian", if (isObsidianConnected) "Vault Synced" else "Offline Vault", Icons.Default.AutoStories),
        NavEntry(ScreenTab.LOGS, "Logs", "Diagnostic & Action Logs", Icons.Default.History),
        NavEntry(ScreenTab.PERMISSIONS, "Access", "System Permissions", Icons.Default.Security),
        NavEntry(ScreenTab.SETTINGS, "Settings", "Preferences & AI Models", Icons.Default.Settings),
        NavEntry(ScreenTab.HELP, "Help", "Voice Commands & Gestures", Icons.AutoMirrored.Filled.Help)
    )

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(300.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        DeepCosmicBackground.copy(alpha = 0.96f),
                        GlassBackground.copy(alpha = 0.92f)
                    )
                )
            )
            .testTag("side_navigation_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(top = statusBarPadding + 8.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NEURAL OS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = NeonAquaGlow
                        )
                    )
                    Text(
                        text = "AUTONOMOUS SYSTEM v3.5",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            color = TextMuted
                        )
                    )
                }

                IconButton(
                    onClick = onClosePanel,
                    modifier = Modifier.testTag("close_nav_panel_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Navigation",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                navEntries.forEach { entry ->
                    val isSelected = selectedTab == entry.tab
                    NavPanelItem(
                        entry = entry,
                        isSelected = isSelected,
                        onClick = {
                            onTabSelected(entry.tab)
                            onClosePanel()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Emergency Stop Button
            OutlinedButton(
                onClick = onEmergencyStop,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_emergency_stop_button"),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = DangerRed.copy(alpha = 0.12f),
                    contentColor = DangerRed
                ),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "EMERGENCY STOP",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun NavPanelItem(
    entry: NavEntry,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgBrush = if (isSelected) {
        Brush.horizontalGradient(
            colors = listOf(
                ElectricVioletGlow.copy(alpha = 0.25f),
                NeonAquaGlow.copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color.Transparent)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgBrush)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("nav_item_${entry.tab.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) ElectricVioletGlow.copy(alpha = 0.3f)
                    else DarkSurfaceBorder.copy(alpha = 0.4f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = entry.icon,
                contentDescription = entry.title,
                tint = if (isSelected) NeonAquaGlow else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) TextPrimary else TextSecondary
                )
            )
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isSelected) ElectricViolet else TextMuted
                ),
                maxLines = 1
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(NeonAquaGlow)
            )
        }
    }
}
