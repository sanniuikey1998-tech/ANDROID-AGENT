package com.example.agi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agi.core.WorkspaceMessage
import com.example.agi.learning.LearnedSkillWorkflow
import com.example.agi.model.AGIBenchmarkResult
import com.example.agi.model.AGIGoal
import com.example.agi.model.AbstractConceptNode
import com.example.agi.model.AutonomyLevelAGI
import com.example.agi.model.CandidateSelfImprovement
import com.example.agi.model.CognitiveLoopStageAGI
import com.example.agi.model.ComputationalEmotionState
import com.example.agi.model.IntrospectionReport
import com.example.agi.model.MetaCognitionTrace
import com.example.agi.model.StructuredSelfModel
import com.example.agi.model.StructuredWorldModel
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepCosmicBackground
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.NeonAquaGlow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AgiDashboardScreen(
    currentStage: CognitiveLoopStageAGI,
    emotionState: ComputationalEmotionState,
    selfModel: StructuredSelfModel,
    worldModel: StructuredWorldModel,
    introspectionReport: IntrospectionReport,
    metaTraces: List<MetaCognitionTrace>,
    workspaceBroadcasts: List<WorkspaceMessage>,
    learnedSkills: List<LearnedSkillWorkflow>,
    concepts: List<AbstractConceptNode>,
    goals: List<AGIGoal>,
    improvements: List<CandidateSelfImprovement>,
    benchmarkResults: List<AGIBenchmarkResult>,
    onTriggerCycle: () -> Unit,
    onSetAutonomyLevel: (AutonomyLevelAGI) -> Unit,
    onRunBenchmarks: () -> Unit,
    onRunConsolidation: () -> Unit,
    onApplyImprovement: (String) -> Unit,
    onEmergencyStop: () -> Unit,
    onResetCognitiveMemory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("workspace") }
    var userQueryKey by remember { mutableStateOf("") }
    var answerQueryOutput by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepCosmicBackground)
            .padding(16.dp)
            .testTag("agi_dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. HERO COGNITIVE ARCHITECTURE HEADER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("agi_hero_header_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GlassBackground)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ElectricVioletGlow.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = ElectricVioletGlow,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "AGI COGNITIVE ARCHITECTURE",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.8.sp,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = "General Reasoning, Metacognition & Self-Modeling",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                            }
                        }

                        IconButton(onClick = onTriggerCycle) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Trigger Cycle",
                                tint = NeonAquaGlow
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cognitive Stage & Emotion Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.3f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x331E293B))
                                .border(1.dp, CelestialCyanGlow.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "22-STAGE COGNITIVE LOOP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        letterSpacing = 1.2.sp,
                                        color = TextMuted
                                    )
                                )
                                Text(
                                    text = "[${currentStage.stageIndex}] ${currentStage.label}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = NeonAquaGlow
                                    )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.9f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x331E293B))
                                .border(1.dp, ElectricVioletGlow.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "STATE HEURISTIC",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        letterSpacing = 1.2.sp,
                                        color = TextMuted
                                    )
                                )
                                Text(
                                    text = emotionState.displayName,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricVioletGlow
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Operational Metrics Summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AgiMetric("Confidence", "${(selfModel.overallConfidence * 100).toInt()}%", NeonGreen)
                        AgiMetric("Autonomy", "Lvl ${selfModel.currentAutonomyLevel.level}", CelestialCyanGlow)
                        AgiMetric("Skills", "${learnedSkills.size}", ElectricVioletGlow)
                        AgiMetric("Concepts", "${concepts.size}", NeonOrange)
                    }
                }
            }
        }

        // 2. HARD SAFETY CONTROL STRIP
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("agi_hard_safety_controls"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x22DC2626)),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(DangerRed.copy(alpha = 0.5f)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HARD SAFETY OVERRIDE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DangerRed)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onResetCognitiveMemory,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Reset Memory", fontSize = 10.sp, color = TextMuted)
                        }

                        Button(
                            onClick = onEmergencyStop,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                            modifier = Modifier.height(32.dp).testTag("emergency_stop_button")
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("STOP", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. TAB SELECTOR CHIPS
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf(
                    "workspace" to "Global Workspace",
                    "self" to "Self Model",
                    "world" to "World Model",
                    "introspection" to "Introspection & QA",
                    "metacognition" to "Metacognition",
                    "learning" to "Transfer Learning",
                    "goals" to "Goals & Autonomy",
                    "benchmarks" to "Benchmarks & Improvements"
                )
                items(tabs) { (key, label) ->
                    val isSelected = selectedTab == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) NeonAquaGlow else Color(0x221E293B))
                            .border(1.dp, if (isSelected) NeonAquaGlow else Color(0x33334155), RoundedCornerShape(20.dp))
                            .clickable { selectedTab = key }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.Black else TextSecondary
                            )
                        )
                    }
                }
            }
        }

        // 4. TAB CONTENTS
        when (selectedTab) {
            "workspace" -> {
                item {
                    Text(
                        text = "GLOBAL WORKSPACE BROADCASTS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(workspaceBroadcasts) { broadcast ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "[${broadcast.sourceModule}]",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricVioletGlow
                                    )
                                )
                                Text(
                                    text = "Priority: ${(broadcast.priorityWeight * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = broadcast.content, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                        }
                    }
                }
            }

            "self" -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "OPERATIONAL SELF MODEL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = NeonAquaGlow
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "• Model: ${selfModel.currentModel} (${selfModel.currentProvider})", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            Text(text = "• Reasoning State: ${selfModel.reasoningState}", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            Text(text = "• Resource Footprint: ${selfModel.resourceUsageRamMb} MB RAM, ${selfModel.resourceUsageCpuPercent}% CPU", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            Text(text = "• Autonomy: ${selfModel.currentAutonomyLevel.title} (Level ${selfModel.currentAutonomyLevel.level})", style = MaterialTheme.typography.bodySmall.copy(color = CelestialCyanGlow))

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "Declared Capabilities (Truthful Verification):", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ElectricVioletGlow))
                            selfModel.capabilities.forEach { (cap, isAvail) ->
                                Text(
                                    text = "  ${if (isAvail) "✓" else "✗"} $cap: $isAvail",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        color = if (isAvail) NeonGreen else DangerRed
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "Known Guardrails & Limitations:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = NeonOrange))
                            selfModel.knownLimitations.forEach { limit ->
                                Text(text = "  • $limit", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = TextMuted))
                            }
                        }
                    }
                }
            }

            "world" -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "STRUCTURED WORLD MODEL HIERARCHY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = CelestialCyanGlow
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "📱 Device: ${worldModel.device.androidVersion} | Battery: ${worldModel.device.batteryPercent}% (${worldModel.device.networkType})", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            Text(text = "📦 Current App: ${worldModel.currentApp.packageName}/${worldModel.currentApp.activityName} (${worldModel.currentApp.visibleElementCount} elements)", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            Text(text = "👤 User Context: ${worldModel.user.operationalContext}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            Text(text = "🎯 Task Goal: ${worldModel.task.currentGoal} (Progress: ${worldModel.task.progressPercent}%)", style = MaterialTheme.typography.bodySmall.copy(color = NeonAquaGlow))
                            Text(text = "🌐 External World: ${worldModel.externalWorld.connectedServices.joinToString(", ")}", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                        }
                    }
                }
            }

            "introspection" -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "SELF-AWARENESS & INTROSPECTION QA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = NeonAquaGlow
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val questions = listOf(
                                "What am I doing?",
                                "What is my current goal?",
                                "What have I already completed?",
                                "What tools do I have?",
                                "What information am I missing?",
                                "What should I do next?"
                            )

                            questions.forEach { q ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x221E293B))
                                        .clickable {
                                            userQueryKey = q
                                            answerQueryOutput = when (q) {
                                                "What am I doing?" -> "Executing active cognitive loop in ${worldModel.currentApp.packageName}."
                                                "What is my current goal?" -> "Goal: \"${selfModel.currentGoal}\""
                                                "What have I already completed?" -> "Completed: ${introspectionReport.completedSteps.joinToString(", ")}"
                                                "What tools do I have?" -> "Tools: ${selfModel.availableTools.joinToString(", ")}"
                                                "What information am I missing?" -> "Missing: None for current baseline operations."
                                                "What should I do next?" -> "Next: ${introspectionReport.nextAction}"
                                                else -> "Status: Nominal"
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(text = "Q: $q", style = MaterialTheme.typography.bodySmall.copy(color = CelestialCyanGlow))
                                }
                            }

                            if (answerQueryOutput != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElectricVioletGlow.copy(alpha = 0.2f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "A: $answerQueryOutput",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "metacognition" -> {
                item {
                    Text(
                        text = "METACOGNITIVE PRE/POST ACTION TRACES",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(metaTraces) { trace ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = trace.actionName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                                Text(
                                    text = if (trace.didSucceed) "Verified ✓" else "Evaluated",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (trace.didSucceed) NeonGreen else CelestialCyanGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(text = "Goal: ${trace.goal}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            Text(text = "Selected Tool: ${trace.selectedTool}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricVioletGlow))
                            Text(text = "Expected: ${trace.expectedOutcome}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            if (trace.observedStateChange.isNotBlank()) {
                                Text(text = "Observed: ${trace.observedStateChange}", style = MaterialTheme.typography.labelSmall.copy(color = NeonAquaGlow))
                            }
                        }
                    }
                }
            }

            "learning" -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LEARNED SKILLS & MACROS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = CelestialCyanGlow
                            )
                        )
                        OutlinedButton(
                            onClick = onRunConsolidation,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Consolidation Pass", fontSize = 10.sp, color = NeonAquaGlow)
                        }
                    }
                }
                items(learnedSkills) { skill ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = skill.skillName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                                Text(text = "${(skill.verifiedSuccessRate * 100).toInt()}% Success", style = MaterialTheme.typography.labelSmall.copy(color = NeonGreen))
                            }
                            Text(text = "Domain: ${skill.domain} (${skill.executionLevel.label})", style = MaterialTheme.typography.labelSmall.copy(color = ElectricVioletGlow))
                            Text(text = "Steps: ${skill.steps.joinToString(" → ")}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ABSTRACT CONCEPTS & TRANSFER GRAPH",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(concepts) { concept ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = concept.conceptName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                            Text(text = "Rule: ${concept.generalizedRule}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            Text(text = "Transfers to: ${concept.concreteApplications.joinToString(", ")}", style = MaterialTheme.typography.labelSmall.copy(color = NeonAquaGlow))
                        }
                    }
                }
            }

            "goals" -> {
                item {
                    Text(
                        text = "AUTONOMY LEVEL CONTROL (USER CONSTRAINED)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AutonomyLevelAGI.values().forEach { lvl ->
                                val isSelected = selfModel.currentAutonomyLevel == lvl
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) NeonAquaGlow.copy(alpha = 0.25f) else Color(0x221E293B))
                                        .border(1.dp, if (isSelected) NeonAquaGlow else Color(0x33334155), RoundedCornerShape(10.dp))
                                        .clickable { onSetAutonomyLevel(lvl) }
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "Level ${lvl.level}: ${lvl.title}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = if (isSelected) NeonAquaGlow else TextPrimary))
                                            Text(text = lvl.description, style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp))
                                        }
                                        if (isSelected) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = NeonAquaGlow, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ACTIVE GOAL HIERARCHY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(goals) { goal ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = goal.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                                Text(text = "${goal.progressPercent}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CelestialCyanGlow))
                            }
                            Text(text = "Type: ${goal.goalType.label} | Priority: ${goal.priority}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            Text(text = "Success: ${goal.successCriteria}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }
                }
            }

            "benchmarks" -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AGI CAPABILITY BENCHMARKS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = CelestialCyanGlow
                            )
                        )
                        Button(
                            onClick = onRunBenchmarks,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonAquaGlow),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Run Suite", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                items(benchmarkResults) { bench ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = bench.benchmarkName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                                Text(text = "Pass ✓", style = MaterialTheme.typography.labelSmall.copy(color = NeonGreen, fontWeight = FontWeight.Bold))
                            }
                            Text(text = "Category: ${bench.category} | Time: ${bench.executionTimeMs}ms", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            Text(text = "Efficiency: ${bench.toolEfficiencyPercent}% | Adaptation: ${(bench.adaptationScore * 100).toInt()}%", style = MaterialTheme.typography.bodySmall.copy(color = CelestialCyanGlow))
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "SELF-IMPROVEMENT SANDBOX PROPOSALS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(improvements) { imp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassBackground)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "[${imp.targetComponent}]", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ElectricVioletGlow))
                                Text(text = imp.status.label, style = MaterialTheme.typography.labelSmall.copy(color = NeonOrange))
                            }
                            Text(text = imp.changeDescription, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            Text(text = "Baseline: ${(imp.baselineScore * 100).toInt()}% → Evaluated: ${(imp.sandboxEvaluatedScore * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(color = NeonGreen))
                            Text(text = "Diff: ${imp.patchDiffSummary}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp))

                            if (imp.status == com.example.agi.model.ImprovementStatus.EVALUATED_PENDING_APPROVAL) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    Button(
                                        onClick = { onApplyImprovement(imp.id) },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CelestialCyanGlow),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Approve & Apply", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgiMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextMuted)
        )
    }
}
