package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proactive.executive.ModelPerformanceTelemetry
import com.example.proactive.executive.PreparedContextResource
import com.example.proactive.model.AttentionState
import com.example.proactive.model.AutonomyBoundaryCategory
import com.example.proactive.model.AutonomyLevel
import com.example.proactive.model.AutonomousKnowledgeGraph
import com.example.proactive.model.CognitiveStage
import com.example.proactive.model.HabitPattern
import com.example.proactive.model.IntentPrediction
import com.example.proactive.model.LongHorizonGoal
import com.example.proactive.model.PersonalWorldModel
import com.example.proactive.model.ProactiveMetrics
import com.example.proactive.model.RoutineDefinition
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
fun ProactiveIntelligenceScreen(
    worldModel: PersonalWorldModel,
    knowledgeGraph: AutonomousKnowledgeGraph,
    attentionState: AttentionState,
    cognitiveStage: CognitiveStage,
    proactiveMetrics: ProactiveMetrics,
    predictions: List<IntentPrediction>,
    activeSuggestion: IntentPrediction?,
    habits: List<HabitPattern>,
    routines: List<RoutineDefinition>,
    boundaries: Map<AutonomyBoundaryCategory, AutonomyLevel>,
    modelTelemetry: Map<String, ModelPerformanceTelemetry>,
    longHorizonGoals: List<LongHorizonGoal>,
    preparedResources: List<PreparedContextResource>,
    onAcceptSuggestion: (IntentPrediction) -> Unit,
    onDismissSuggestion: (IntentPrediction) -> Unit,
    onUpdateBoundary: (AutonomyBoundaryCategory, AutonomyLevel) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onTriggerProactivePass: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableStateOf("predictions") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepCosmicBackground)
            .padding(16.dp)
            .testTag("proactive_intelligence_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. HEADER & COGNITIVE STAGE HERO CARD
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cognitive_stage_hero_card"),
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
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricVioletGlow.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = ElectricVioletGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PROACTIVE INTELLIGENCE",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = "Autonomous 18-Stage Cognitive Loop",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                            }
                        }

                        IconButton(onClick = onTriggerProactivePass) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Trigger Proactive Cycle",
                                tint = NeonAquaGlow
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cognitive Stage Status Badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x331E293B))
                            .border(1.dp, CelestialCyanGlow.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "CURRENT COGNITIVE STAGE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 1.5.sp,
                                        color = TextMuted
                                    )
                                )
                                Text(
                                    text = cognitiveStage.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = NeonAquaGlow
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricVioletGlow.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Focus: ${attentionState.displayName}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = CelestialCyanGlow
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Proactive Metrics Dashboard Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricItem("Accuracy", "${(proactiveMetrics.predictionAccuracy * 100).toInt()}%", NeonGreen)
                        MetricItem("Acceptance", "${(proactiveMetrics.userAcceptanceRate * 100).toInt()}%", CelestialCyanGlow)
                        MetricItem("Avoided Interr.", "${proactiveMetrics.interruptionsAvoided}", NeonOrange)
                        MetricItem("Auto Actions", "${proactiveMetrics.autonomousActionsCompleted}", ElectricVioletGlow)
                    }
                }
            }
        }

        // 2. ACTIVE PROACTIVE SUGGESTION CARD (If triggered by loop)
        if (activeSuggestion != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_proactive_suggestion_banner"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x3338BDF8)),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(NeonAquaGlow, ElectricVioletGlow)))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = NeonAquaGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PROACTIVE SUGGESTION READY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        color = NeonAquaGlow
                                    )
                                )
                            }
                            Text(
                                text = "Conf: ${(activeSuggestion.confidence * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGreen
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = activeSuggestion.intentSummary,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )

                        Text(
                            text = "Command: \"${activeSuggestion.suggestedGoalOrCommand}\"",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { onDismissSuggestion(activeSuggestion) },
                                modifier = Modifier.testTag("dismiss_suggestion_button")
                            ) {
                                Text("Dismiss", color = TextMuted)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onAcceptSuggestion(activeSuggestion) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonAquaGlow),
                                modifier = Modifier.testTag("accept_suggestion_button")
                            ) {
                                Text("Execute Now", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. SECTION SELECTOR CHIPS
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val sections = listOf(
                    "predictions" to "Intent Predictions",
                    "world" to "World Model & Graph",
                    "boundaries" to "Autonomy Policy",
                    "routines" to "Habits & Routines",
                    "telemetry" to "Model Router"
                )
                items(sections) { (key, label) ->
                    val isSelected = selectedSection == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) NeonAquaGlow else Color(0x221E293B))
                            .border(1.dp, if (isSelected) NeonAquaGlow else Color(0x33334155), RoundedCornerShape(20.dp))
                            .clickable { selectedSection = key }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.Black else TextSecondary
                            )
                        )
                    }
                }
            }
        }

        // 4. SECTION CONTENTS
        when (selectedSection) {
            "predictions" -> {
                item {
                    Text(
                        text = "HIGH-CONFIDENCE PREDICTIONS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(predictions) { prediction ->
                    PredictionCard(
                        prediction = prediction,
                        onExecute = { onAcceptSuggestion(prediction) }
                    )
                }
            }

            "world" -> {
                item {
                    PersonalWorldModelCard(worldModel = worldModel, preparedResources = preparedResources)
                }
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "AUTONOMOUS KNOWLEDGE GRAPH (${knowledgeGraph.nodes.size} Nodes, ${knowledgeGraph.edges.size} Edges)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(knowledgeGraph.nodes.values.toList()) { node ->
                    KnowledgeNodeCard(node = node, graph = knowledgeGraph)
                }
            }

            "boundaries" -> {
                item {
                    Text(
                        text = "AUTONOMY BOUNDARIES & PERMISSION MATRIX",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(boundaries.entries.toList()) { (category, level) ->
                    BoundaryCard(category = category, level = level, onUpdate = onUpdateBoundary)
                }
            }

            "routines" -> {
                item {
                    Text(
                        text = "DISCOVERED REPEATED ROUTINES",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(routines) { routine ->
                    RoutineCard(routine = routine, onToggle = onToggleRoutine)
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "RECORDED OPERATIONAL HABITS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(habits) { habit ->
                    HabitCard(habit = habit)
                }
            }

            "telemetry" -> {
                item {
                    Text(
                        text = "SELF-IMPROVING MODEL ROUTER TELEMETRY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = CelestialCyanGlow
                        )
                    )
                }
                items(modelTelemetry.values.toList()) { telem ->
                    ModelTelemetryCard(telem = telem)
                }
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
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

@Composable
private fun PredictionCard(
    prediction: IntentPrediction,
    onExecute: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prediction_card_${prediction.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = GlassBackground)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prediction.intentSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${(prediction.confidence * 100).toInt()}% Conf",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = NeonGreen)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Command: \"${prediction.suggestedGoalOrCommand}\"",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )

            if (prediction.evidence.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Evidence: ${prediction.evidence.joinToString { it.description }}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = TextMuted)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onExecute,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CelestialCyanGlow.copy(alpha = 0.3f))
                ) {
                    Text("Trigger Action", color = CelestialCyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PersonalWorldModelCard(
    worldModel: PersonalWorldModel,
    preparedResources: List<PreparedContextResource>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = GlassBackground)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "OPERATIONAL WORLD MODEL SNAPSHOT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = NeonAquaGlow
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "• Current App: ${worldModel.deviceContext.currentAppLabel} (${worldModel.deviceContext.currentAppPackage})", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
            Text(text = "• Active Project: ${worldModel.activeProject}", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
            Text(text = "• Battery: ${worldModel.deviceContext.batteryPercent}% (Charging: ${worldModel.deviceContext.isCharging})", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            Text(text = "• Recent Context: ${worldModel.recentActivityLog.take(2).joinToString(" → ")}", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))

            if (preparedResources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Pre-loaded Context (${preparedResources.size}):",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ElectricVioletGlow)
                )
                preparedResources.forEach { res ->
                    Text(
                        text = "  ✓ [${res.resourceType}] ${res.title}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = TextSecondary)
                    )
                }
            }
        }
    }
}

@Composable
private fun KnowledgeNodeCard(
    node: com.example.proactive.model.GraphNode,
    graph: AutonomousKnowledgeGraph
) {
    val connections = graph.findConnectedNodes(node.id)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = GlassBackground)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = node.label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x336366F1))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = node.type.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(color = ElectricVioletGlow, fontWeight = FontWeight.Bold)
                    )
                }
            }
            if (node.summary.isNotBlank()) {
                Text(text = node.summary, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }
            if (connections.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Connected to: ${connections.joinToString { "${it.second.label} (${it.first.label})" }}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = CelestialCyanGlow)
                )
            }
        }
    }
}

@Composable
private fun BoundaryCard(
    category: AutonomyBoundaryCategory,
    level: AutonomyLevel,
    onUpdate: (AutonomyBoundaryCategory, AutonomyLevel) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = GlassBackground)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = category.displayName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                    Text(text = category.description, style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                }

                val color = when (level) {
                    AutonomyLevel.ALWAYS_ALLOWED -> NeonGreen
                    AutonomyLevel.ASK_FIRST -> NeonOrange
                    AutonomyLevel.NEVER_ALLOWED -> DangerRed
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(color.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = level.label, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold))
                }
            }

            // Quick toggle chips (if not strictly never allowed)
            if (category != AutonomyBoundaryCategory.SECURITY_BYPASS && category != AutonomyBoundaryCategory.DATA_EXFILTRATION) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BoundaryChip("Always Allowed", level == AutonomyLevel.ALWAYS_ALLOWED) {
                        onUpdate(category, AutonomyLevel.ALWAYS_ALLOWED)
                    }
                    BoundaryChip("Ask First", level == AutonomyLevel.ASK_FIRST) {
                        onUpdate(category, AutonomyLevel.ASK_FIRST)
                    }
                    BoundaryChip("Block", level == AutonomyLevel.NEVER_ALLOWED) {
                        onUpdate(category, AutonomyLevel.NEVER_ALLOWED)
                    }
                }
            }
        }
    }
}

@Composable
private fun BoundaryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) NeonAquaGlow.copy(alpha = 0.3f) else Color(0x221E293B))
            .border(1.dp, if (selected) NeonAquaGlow else Color(0x33334155), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = if (selected) NeonAquaGlow else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        )
    }
}

@Composable
private fun RoutineCard(
    routine: RoutineDefinition,
    onToggle: (String, Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = GlassBackground)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = routine.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                    Text(text = "Trigger: ${routine.triggerPattern}", style = MaterialTheme.typography.labelSmall.copy(color = CelestialCyanGlow))
                }
                Switch(
                    checked = routine.isEnabled,
                    onCheckedChange = { onToggle(routine.id, it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = NeonAquaGlow, checkedTrackColor = Color(0x6638BDF8))
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            routine.steps.forEach { step ->
                Text(
                    text = "  ${step.stepIndex}. ${step.stepLabel}: ${step.actionDescription}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = TextSecondary)
                )
            }
        }
    }
}

@Composable
private fun HabitCard(habit: HabitPattern) {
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
                Text(text = habit.patternName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                Text(text = "${habit.occurrenceCount}x Occurred", style = MaterialTheme.typography.labelSmall.copy(color = NeonOrange))
            }
            Text(text = "Context: ${habit.triggerContext}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
            Text(text = "Steps: ${habit.sequenceSteps.joinToString(" → ")}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
        }
    }
}

@Composable
private fun ModelTelemetryCard(telem: ModelPerformanceTelemetry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = GlassBackground)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${telem.taskCategory.uppercase()} → ${telem.modelName}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
                Text(
                    text = "${(telem.score * 100).toInt()}% Score",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = NeonGreen)
                )
            }
            Text(
                text = "Total Requests: ${telem.totalRequests} | Latency: ${telem.avgLatencyMs}ms",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { telem.score },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = NeonAquaGlow,
                trackColor = Color(0x331E293B)
            )
        }
    }
}
