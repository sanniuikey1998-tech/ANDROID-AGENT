package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AgentState
import com.example.data.model.AgentTask
import com.example.security.PermissionStatus
import com.example.ui.ScreenTab
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ElegantLavender
import com.example.ui.theme.ElegantLavenderDark
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SoftAmberWarning
import com.example.ui.theme.SoftCoralRed
import com.example.ui.theme.SoftCoralRedDark
import com.example.ui.theme.SoftIceBlue
import com.example.ui.theme.SoftSageGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.MicState
import com.example.voice.VoiceMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainVoiceScreen(
    agentState: AgentState,
    currentTask: AgentTask?,
    isListening: Boolean,
    rmsDb: Float,
    inputText: String,
    onInputTextChanged: (String) -> Unit,
    onMicTapped: () -> Unit,
    onSubmitGoal: (String) -> Unit,
    onStopAgent: () -> Unit,
    permissionStatus: PermissionStatus? = null,
    onNavigateTab: ((ScreenTab) -> Unit)? = null,
    detectedLanguage: com.example.language.LanguageDetectionResult? = null,
    preferredLanguageMode: com.example.language.ResponseLanguageMode? = null,
    voiceMode: VoiceMode = VoiceMode.OFF,
    micState: MicState = MicState.OFF,
    personalityStyle: com.example.personality.PersonalityStyle = com.example.personality.PersonalityStyle.FRIENDLY
) {
    val scrollState = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val currentTime = remember(voiceMode, micState, agentState) { timeFormat.format(Date()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header: Status Indicator + Title + Settings Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SoftIceBlue)
                            .shadow(8.dp, CircleShape, spotColor = SoftIceBlue, ambientColor = SoftIceBlue)
                    )
                    Text(
                        text = "SYSTEM ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = SoftIceBlue
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Light, color = TextPrimary)) {
                            append("Autonomous ")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = ElegantLavender)) {
                            append("Agent")
                        }
                    },
                    fontSize = 24.sp,
                    letterSpacing = (-0.5).sp
                )
            }

            // Circular Settings / Action Button
            Surface(
                shape = CircleShape,
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkSurfaceBorder),
                modifier = Modifier
                    .size(44.dp)
                    .clickable { onNavigateTab?.invoke(ScreenTab.SETTINGS) }
                    .testTag("header_settings_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Center Hero: Concentric Glowing Rings + Lavender Voice Orb
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(220.dp)
                .clickable(onClick = onMicTapped)
                .testTag("voice_orb_button")
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = if (isListening) 1.25f else 1.06f,
                animationSpec = infiniteRepeatable(
                    animation = tween(900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "scale"
            )

            val isActive = isListening || agentState in listOf(
                AgentState.THINKING,
                AgentState.OBSERVING,
                AgentState.EXECUTING,
                AgentState.VERIFYING
            )

            // Outer Pulse Ring 1
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .scale(if (isActive) pulseScale else 1f)
                    .clip(CircleShape)
                    .border(1.dp, ElegantLavender.copy(alpha = if (isActive) 0.25f else 0.10f), CircleShape)
            )

            // Inner Pulse Ring 2
            Box(
                modifier = Modifier
                    .size(165.dp)
                    .scale(1f + (rmsDb * 0.35f))
                    .clip(CircleShape)
                    .border(1.5.dp, ElegantLavender.copy(alpha = if (isActive) 0.45f else 0.25f), CircleShape)
            )

            // Central Vibrant Button
            Surface(
                shape = CircleShape,
                color = ElegantLavender,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (agentState in listOf(AgentState.THINKING, AgentState.OBSERVING, AgentState.EXECUTING)) {
                        CircularProgressIndicator(
                            color = ElegantLavenderDark,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = agentState.name.take(9),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = ElegantLavenderDark
                        )
                    } else {
                        val icon = when (micState) {
                            MicState.LISTENING -> Icons.Default.Mic
                            MicState.STARTING, MicState.RESTARTING -> Icons.Default.Mic
                            MicState.SPEAKING -> Icons.Default.VolumeUp
                            MicState.PROCESSING -> Icons.Default.AutoAwesome
                            MicState.ERROR -> Icons.Default.MicOff
                            MicState.OFF -> if (voiceMode == VoiceMode.ON) Icons.Default.Mic else Icons.Default.MicOff
                        }
                        val label = when (micState) {
                            MicState.LISTENING -> "LISTENING"
                            MicState.STARTING -> "STARTING"
                            MicState.RESTARTING -> "LISTENING"
                            MicState.SPEAKING -> "SPEAKING"
                            MicState.PROCESSING -> "THINKING"
                            MicState.ERROR -> "RETRYING"
                            MicState.OFF -> if (voiceMode == VoiceMode.ON) "STANDBY" else "TAP TO TALK"
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = "Microphone",
                            tint = ElegantLavenderDark,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = ElegantLavenderDark
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Status Pill Badge & Live Multilingual Detection Badge
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AgentStatusPill(state = agentState)
            if (voiceMode == VoiceMode.ON) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("voice_mode_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(NeonGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "VOICE: PERSISTENT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            ),
                            color = NeonGreen
                        )
                    }
                }
            }
            if (detectedLanguage != null) {
                LanguageIntelligencePill(detection = detectedLanguage, mode = preferredLanguageMode)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, ElegantLavender.copy(alpha = 0.4f)),
                modifier = Modifier.testTag("personality_style_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "TONE: ${personalityStyle.displayName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = ElegantLavender
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dynamic Subtitle Feedback
        Text(
            text = when {
                micState == MicState.LISTENING -> "\"I'm listening... Speak in English, Hindi, Hinglish, or any regional language.\""
                micState == MicState.SPEAKING -> "\"Assistant speaking...\""
                agentState == AgentState.THINKING -> "\"Reasoning with Gemini multimodal intelligence...\""
                agentState == AgentState.OBSERVING -> "\"Observing screen hierarchy and finding active nodes...\""
                agentState == AgentState.EXECUTING -> "\"Executing requested actions on your behalf...\""
                agentState == AgentState.VERIFYING -> "\"Verifying screen state and post-conditions...\""
                voiceMode == VoiceMode.ON -> "\"Continuous Voice Mode ON. Listening for commands (Say 'Turn assistant off' to stop)...\""
                currentTask != null -> "\"${currentTask.goal}\""
                else -> "\"Try 'YouTube kholo', 'Open Chrome & search Bitcoin price', or 'Settings mein Wi-Fi dhundo'\""
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal
            ),
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Action Log / Real-time Execution Card
        ActionLogCard(
            task = currentTask,
            agentState = agentState,
            currentTime = currentTime
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 4-Column Quick Navigation / Action Grid (Memory, Safety, Logs, Stop)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionTile(
                icon = Icons.Default.Psychology,
                label = "MEMORY",
                tint = TextSecondary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab?.invoke(ScreenTab.MEMORY) }
            )
            QuickActionTile(
                icon = Icons.Default.Security,
                label = "SAFETY",
                tint = TextSecondary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab?.invoke(ScreenTab.PERMISSIONS) }
            )
            QuickActionTile(
                icon = Icons.Default.Description,
                label = "LOGS",
                tint = SoftIceBlue,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab?.invoke(ScreenTab.LOGS) }
            )
            QuickActionTile(
                icon = Icons.Default.Stop,
                label = "STOP",
                tint = SoftCoralRedDark,
                containerColor = SoftCoralRed,
                modifier = Modifier.weight(1f),
                onClick = onStopAgent
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Text Command Input Field
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputTextChanged,
            placeholder = {
                Text(
                    text = "Type in any language (e.g. 'YouTube kholo', 'Search Bitcoin')",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = { onSubmitGoal(inputText) },
                    enabled = inputText.isNotBlank(),
                    modifier = Modifier.testTag("send_goal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = if (inputText.isNotBlank()) ElegantLavender else TextMuted
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = ElegantLavender,
                unfocusedBorderColor = DarkSurfaceBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("goal_input_field")
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Goal Template Prompt Chips in Multiple Languages
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Multilingual Quick Goals",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextMuted
            )
            Text(
                text = "Auto-detected",
                fontSize = 11.sp,
                color = ElegantLavender
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val suggestions = listOf(
                "Yaar YouTube khol do" to "Friendly Hinglish",
                "Chrome kholo aur Bitcoin search karo" to "Multi-step",
                "Pehla wala kholo" to "Contextual",
                "Mujhe thoda YouTube dekhna hai" to "Natural Intent",
                "Screen pe kya hai?" to "Visual Query",
                "Ruko" to "Interruption",
                "Settings mein Wi-Fi dhundo" to "Hinglish",
                "YouTube उघडा" to "Marathi",
                "Go back" to "English"
            )

            suggestions.forEach { (suggestion, langTag) ->
                SuggestionChip(
                    text = "$suggestion  •  $langTag",
                    onClick = {
                        onInputTextChanged(suggestion)
                        onSubmitGoal(suggestion)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer System Capability Status Bar
        FooterCapabilityStatus(permissionStatus = permissionStatus)

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun LanguageIntelligencePill(
    detection: com.example.language.LanguageDetectionResult,
    mode: com.example.language.ResponseLanguageMode?
) {
    val isAuto = mode == null || mode == com.example.language.ResponseLanguageMode.AUTO
    val displayLabel = if (isAuto) {
        "🌐 ${detection.languageName} (${(detection.confidence * 100).toInt()}%)"
    } else {
        "🌐 ${mode.displayName}"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, ElegantLavender.copy(alpha = 0.5f)),
        modifier = Modifier.testTag("language_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = ElegantLavender
            )
        }
    }
}

@Composable
fun AgentStatusPill(state: AgentState) {
    val (dotColor, statusText) = when (state) {
        AgentState.IDLE -> Pair(TextMuted, "STATUS: IDLE")
        AgentState.LISTENING -> Pair(ElegantLavender, "STATUS: LISTENING")
        AgentState.THINKING -> Pair(ElegantLavender, "STATUS: THINKING")
        AgentState.PLANNING -> Pair(ElegantLavender, "STATUS: PLANNING")
        AgentState.OBSERVING -> Pair(SoftIceBlue, "STATUS: OBSERVING")
        AgentState.EXECUTING -> Pair(SoftSageGreen, "STATUS: EXECUTING")
        AgentState.VERIFYING -> Pair(SoftAmberWarning, "STATUS: VERIFYING")
        AgentState.RECOVERING -> Pair(SoftAmberWarning, "STATUS: RECOVERING")
        AgentState.WAITING_FOR_USER -> Pair(SoftAmberWarning, "STATUS: CONFIRMATION")
        AgentState.COMPLETED -> Pair(SoftSageGreen, "STATUS: COMPLETED")
        AgentState.FAILED -> Pair(SoftCoralRed, "STATUS: FAILED")
        AgentState.CANCELLED -> Pair(TextMuted, "STATUS: CANCELLED")
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.4f)),
        modifier = Modifier.testTag("agent_state_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = dotColor
            )
        }
    }
}

@Composable
fun ActionLogCard(
    task: AgentTask?,
    agentState: AgentState,
    currentTime: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkSurfaceBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_status_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Card Header: "ACTION LOG" + Monospace Clock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(0.dp, Color.Transparent)
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTION LOG",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = SoftIceBlue
                )
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(DarkSurfaceBorder)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Log item entries with monospace tags
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (task != null && task.steps.isNotEmpty()) {
                    task.steps.takeLast(4).forEach { step ->
                        LogLine(
                            tag = if (step.status == com.example.data.model.StepStatus.SUCCESS) "ACTN" else "INFO",
                            tagColor = if (step.status == com.example.data.model.StepStatus.SUCCESS) ElegantLavender else SoftIceBlue,
                            message = step.description
                        )
                    }
                } else {
                    LogLine(tag = "INFO", tagColor = SoftIceBlue, message = "Goal identified: Voice & screen agent")
                    LogLine(tag = "ACTN", tagColor = ElegantLavender, message = "Listening for user voice & intent")
                    LogLine(tag = "OBSR", tagColor = SoftSageGreen, message = "Accessibility tree scanner ready")
                    LogLine(tag = "INFO", tagColor = TextMuted, message = "Awaiting command input...")
                }
            }
        }
    }
}

@Composable
fun LogLine(tag: String, tagColor: Color, message: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "[$tag]",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            ),
            color = tagColor,
            modifier = Modifier.width(48.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            ),
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    containerColor: Color = DarkSurfaceElevated,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, if (containerColor == DarkSurfaceElevated) DarkSurfaceBorder else Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable(onClick = onClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                fontSize = 10.sp
            ),
            color = if (label == "STOP") SoftCoralRed else TextMuted
        )
    }
}

@Composable
fun SuggestionChip(text: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkSurfaceBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = ElegantLavender,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun FooterCapabilityStatus(permissionStatus: PermissionStatus?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DarkSurfaceBorder.copy(alpha = 0.4f))
    )
    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val micOk = permissionStatus?.microphone ?: true
        val accessOk = permissionStatus?.accessibility ?: false
        val overlayOk = permissionStatus?.overlay ?: false

        StatusIndicatorItem(label = "MICROPHONE", isOk = micOk)
        StatusIndicatorItem(label = "ACCESSIBILITY", isOk = accessOk)
        StatusIndicatorItem(label = "VISION", isOk = overlayOk)
    }
}

@Composable
fun StatusIndicatorItem(label: String, isOk: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isOk) SoftSageGreen else SoftCoralRed)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                fontSize = 10.sp
            ),
            color = TextMuted
        )
    }
}
