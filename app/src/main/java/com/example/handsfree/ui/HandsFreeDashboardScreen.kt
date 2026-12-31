package com.example.handsfree.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.handsfree.model.*
import com.example.handsfree.service.CommandClassification
import com.example.handsfree.service.InteractionStepResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandsFreeDashboardScreen(
    micState: HandsFreeMicState,
    settings: HandsFreeSettings,
    isScreenLocked: Boolean,
    isScreenOn: Boolean,
    voiceStatus: VoiceIdentityStatus,
    voiceConfidence: Float,
    activeSession: HandsFreeTaskSession?,
    lastSpokenResponse: String?,
    commandHistory: List<CommandClassification>,
    recentInteractions: List<InteractionStepResult>,
    onUpdateSettings: (HandsFreeSettings) -> Unit,
    onApplyPreset: (HandsFreePreset) -> Unit,
    onToggleLock: (Boolean) -> Unit,
    onToggleScreenOn: (Boolean) -> Unit,
    onProcessCommand: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var customCommandText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hands-Free & Screen-Off Mode", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Far-Field Voice & Lock-Screen Security", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    AssistChip(
                        onClick = { onToggleLock(!isScreenLocked) },
                        label = { Text(if (isScreenLocked) "Device Locked" else "Device Unlocked") },
                        leadingIcon = {
                            Icon(
                                if (isScreenLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = if (isScreenLocked) Color(0xFFEF5350) else Color(0xFF4CAF50)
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
            // Live Truthful Mic State Banner
            MicStateBanner(
                micState = micState,
                isScreenLocked = isScreenLocked,
                isScreenOn = isScreenOn,
                voiceStatus = voiceStatus,
                voiceConfidence = voiceConfidence,
                lastSpokenResponse = lastSpokenResponse
            )

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Voice Control") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("UI Automation") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Presets & Safety") })
            }

            when (selectedTab) {
                0 -> VoiceControlTab(
                    commandHistory = commandHistory,
                    activeSession = activeSession,
                    customCommandText = customCommandText,
                    onCustomTextChange = { customCommandText = it },
                    onProcessCommand = onProcessCommand
                )
                1 -> UIAutomationTab(
                    recentInteractions = recentInteractions,
                    activeSession = activeSession,
                    onProcessCommand = onProcessCommand
                )
                2 -> PresetsAndSafetyTab(
                    settings = settings,
                    isScreenLocked = isScreenLocked,
                    isScreenOn = isScreenOn,
                    voiceConfidence = voiceConfidence,
                    onUpdateSettings = onUpdateSettings,
                    onApplyPreset = onApplyPreset,
                    onToggleLock = onToggleLock,
                    onToggleScreenOn = onToggleScreenOn
                )
            }
        }
    }
}

@Composable
fun MicStateBanner(
    micState: HandsFreeMicState,
    isScreenLocked: Boolean,
    isScreenOn: Boolean,
    voiceStatus: VoiceIdentityStatus,
    voiceConfidence: Float,
    lastSpokenResponse: String?
) {
    val stateColor = when (micState) {
        HandsFreeMicState.MIC_OFF -> Color(0xFF757575)
        HandsFreeMicState.MIC_STANDBY -> Color(0xFF29B6F6)
        HandsFreeMicState.WAKE_DETECTION -> Color(0xFFFFA726)
        HandsFreeMicState.LISTENING -> Color(0xFF66BB6A)
        HandsFreeMicState.PROCESSING -> Color(0xFFAB47BC)
        HandsFreeMicState.SPEAKING -> Color(0xFF42A5F5)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(stateColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = micState.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = stateColor
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isScreenOn) Color(0xFF388E3C).copy(alpha = 0.2f) else Color(0xFF424242).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isScreenOn) "SCREEN ON" else "SCREEN OFF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0288D1).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "VOICE ID: ${(voiceConfidence * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (!lastSpokenResponse.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "\"$lastSpokenResponse\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceControlTab(
    commandHistory: List<CommandClassification>,
    activeSession: HandsFreeTaskSession?,
    customCommandText: String,
    onCustomTextChange: (String) -> Unit,
    onProcessCommand: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Simulate Spoken Hands-Free Commands", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customCommandText,
                    onValueChange = onCustomTextChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Say e.g. 'WhatsApp kholo' or 'What time is it?'") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (customCommandText.isNotBlank()) {
                            onProcessCommand(customCommandText)
                            onCustomTextChange("")
                        }
                    }
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Speak")
                }
            }
        }

        item {
            Text("Quick Hands-Free Scenarios (English & Hindi)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { onProcessCommand("Hey Assistant, what time is it?") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("What time is it? (Safe/Screen Off)", fontSize = 11.sp)
                    }
                    FilledTonalButton(
                        onClick = { onProcessCommand("Hey Assistant, what's the weather?") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("What's the weather?", fontSize = 11.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { onProcessCommand("WhatsApp kholo.") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("WhatsApp kholo (App Launch)", fontSize = 11.sp)
                    }
                    FilledTonalButton(
                        onClick = { onProcessCommand("Chrome kholo, weather check karo aur mujhe batao.") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Chrome weather search", fontSize = 11.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { onProcessCommand("Delta Exchange kholo aur BTC buy karo.") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFFEF5350).copy(alpha = 0.2f))
                    ) {
                        Text("Trading Buy (Requires Auth)", fontSize = 11.sp)
                    }
                    FilledTonalButton(
                        onClick = { onProcessCommand("Assistant sleep") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF757575).copy(alpha = 0.2f))
                    ) {
                        Text("Assistant sleep (Off)", fontSize = 11.sp)
                    }
                }
            }
        }

        if (activeSession != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Active Multi-Turn Task Session", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Session ID: ${activeSession.sessionId.take(8)} | Active App: ${activeSession.activeApp ?: "System"}", style = MaterialTheme.typography.bodySmall)
                        Text("Last Command: ${activeSession.lastCommand ?: "None"}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Text("Classification & Lock-Screen Security Audit", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(commandHistory.reversed()) { cmd ->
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
                        Text("\"${cmd.originalCommand}\"", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (cmd.safetyLevel) {
                                LockScreenSafetyLevel.LOCK_SCREEN_SAFE -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                LockScreenSafetyLevel.REQUIRES_UNLOCK -> Color(0xFFFFA726).copy(alpha = 0.2f)
                                LockScreenSafetyLevel.REQUIRES_USER_AUTHENTICATION -> Color(0xFFEF5350).copy(alpha = 0.2f)
                                LockScreenSafetyLevel.NOT_ALLOWED_WHILE_LOCKED -> Color(0xFFB71C1C).copy(alpha = 0.2f)
                            }
                        ) {
                            Text(
                                text = cmd.safetyLevel.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(cmd.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun UIAutomationTab(
    recentInteractions: List<InteractionStepResult>,
    activeSession: HandsFreeTaskSession?,
    onProcessCommand: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Screen Interaction Engine (Priority Chain)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                "Accessibility Tree → Semantic UI → OCR → Vision → Coordinates (Last Resort)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { onProcessCommand("Neeche scroll karo.") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Scroll Down", fontSize = 12.sp)
                }
                Button(
                    onClick = { onProcessCommand("Is button ko press karo.") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Press Button", fontSize = 12.sp)
                }
            }
        }

        item {
            Text("Execution & Verification History", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        items(recentInteractions.reversed()) { interaction ->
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
                        Text(interaction.targetQuery, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF673AB7).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = interaction.methodUsed.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(interaction.verificationOutcome, style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
fun PresetsAndSafetyTab(
    settings: HandsFreeSettings,
    isScreenLocked: Boolean,
    isScreenOn: Boolean,
    voiceConfidence: Float,
    onUpdateSettings: (HandsFreeSettings) -> Unit,
    onApplyPreset: (HandsFreePreset) -> Unit,
    onToggleLock: (Boolean) -> Unit,
    onToggleScreenOn: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Hands-Free Mode Presets", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HandsFreePreset.values().forEach { preset ->
                    val isSelected = settings.activePreset == preset
                    Card(
                        onClick = { onApplyPreset(preset) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.name.replace("_", " "), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    when (preset) {
                                        HandsFreePreset.MAXIMUM_HANDS_FREE -> "High sensitivity far-field listening, background audio, full lock-screen utility."
                                        HandsFreePreset.BALANCED -> "Default balance of sensitivity, screen-off listening, and strict unlock requirements."
                                        HandsFreePreset.BATTERY_SAVER -> "Conservative audio polling, screen-off disabled, short voice timeout."
                                        HandsFreePreset.PRIVACY_FIRST -> "Strict voice identity checks required for all interactions, lock-screen disabled."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Hardware & Privacy Toggles", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hands-Free Master Switch")
                        Switch(
                            checked = settings.isHandsFreeEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(isHandsFreeEnabled = it)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Far-Field Noise & Echo Cancellation")
                        Switch(
                            checked = settings.farFieldOptimizationEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(farFieldOptimizationEnabled = it)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Screen-Off Voice Listening")
                        Switch(
                            checked = settings.isScreenOffListeningAllowed,
                            onCheckedChange = { onUpdateSettings(settings.copy(isScreenOffListeningAllowed = it)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Voice Identity Verification")
                        Switch(
                            checked = settings.isVoiceIdentityEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(isVoiceIdentityEnabled = it)) }
                        )
                    }
                }
            }
        }
    }
}
