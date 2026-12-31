package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AgentState
import com.example.data.model.AgentTask
import com.example.language.LanguageDetectionResult
import com.example.language.ResponseLanguageMode
import com.example.ui.components.AiEnergySphere
import com.example.ui.components.AudioWaveform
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
import com.example.proactive.model.IntentPrediction
import com.example.voice.MicState
import com.example.voice.VoiceMode

@Composable
fun MainAiOsScreen(
    agentState: AgentState,
    currentTask: AgentTask?,
    micState: MicState,
    voiceMode: VoiceMode,
    rmsDb: Float,
    inputText: String,
    detectedLanguage: LanguageDetectionResult,
    preferredLanguageMode: ResponseLanguageMode,
    isLearningActive: Boolean,
    onInputTextChanged: (String) -> Unit,
    onSubmitGoal: (String) -> Unit,
    onSphereTapped: () -> Unit,
    onOpenNavPanel: () -> Unit,
    onOpenSettingsPanel: () -> Unit,
    activeProactiveSuggestion: IntentPrediction? = null,
    onAcceptSuggestion: ((IntentPrediction) -> Unit)? = null,
    onDismissSuggestion: ((IntentPrediction) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val focusManager = LocalFocusManager.current

    var showTextInputBar by remember { mutableStateOf(false) }

    // Pulsing green/cyan online status dot
    val infiniteTransition = rememberInfiniteTransition(label = "os_status_pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    val isListening = micState == MicState.LISTENING
    val isSpeaking = micState == MicState.PROCESSING // or audio TTS playback

    val statusText = when {
        agentState == AgentState.FAILED -> "SYSTEM ERROR"
        agentState == AgentState.RECOVERING -> "RECOVERING..."
        agentState == AgentState.EXECUTING -> "EXECUTING..."
        agentState == AgentState.PLANNING -> "THINKING..."
        agentState == AgentState.VERIFYING -> "VERIFYING ACTION..."
        isLearningActive -> "LEARNING KNOWLEDGE..."
        micState == MicState.LISTENING -> "LISTENING..."
        micState == MicState.PROCESSING -> "PROCESSING AUDIO..."
        voiceMode == VoiceMode.OFF -> "STANDBY"
        else -> "READY"
    }

    val statusColor = when {
        agentState == AgentState.FAILED || agentState == AgentState.RECOVERING -> DangerRed
        agentState == AgentState.EXECUTING -> NeonAquaGlow
        agentState == AgentState.PLANNING || isLearningActive -> ElectricVioletGlow
        micState == MicState.LISTENING -> NeonAquaGlow
        else -> CelestialCyanGlow
    }

    val languageBadgeText = when (preferredLanguageMode) {
        ResponseLanguageMode.AUTO -> detectedLanguage.language.uppercase()
        ResponseLanguageMode.ENGLISH -> "EN"
        ResponseLanguageMode.HINDI -> "HI"
        ResponseLanguageMode.HINGLISH -> "HINGLISH"
        else -> preferredLanguageMode.languageCode.uppercase()
    }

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
            .imePadding()
            .testTag("main_ai_os_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = statusBarPadding + 8.dp,
                    bottom = navBarPadding + 16.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP HEADER (Minimalist, non-intrusive)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("os_top_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenNavPanel,
                    modifier = Modifier.testTag("nav_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open Navigation Menu",
                        tint = CelestialCyanGlow
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "AUTONOMOUS AGENT",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp,
                            color = TextPrimary
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (agentState == AgentState.FAILED) DangerRed
                                    else NeonGreen.copy(alpha = dotAlpha)
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (agentState == AgentState.FAILED) "SYSTEM ALERT" else "SYSTEM ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.8.sp,
                                color = if (agentState == AgentState.FAILED) DangerRed else TextSecondary
                            )
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        // Subtle Language Indicator Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0x3338BDF8))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = languageBadgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = NeonAquaGlow
                                )
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onOpenSettingsPanel,
                    modifier = Modifier.testTag("os_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Open Settings Panel",
                        tint = ElectricVioletGlow
                    )
                }
            }

            // 2. CENTER STAGE (Large AI Energy Sphere + Status Typography + Waveform)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // The Central Animated AI Energy Sphere
                AiEnergySphere(
                    agentState = agentState,
                    micState = micState,
                    voiceMode = voiceMode,
                    rmsDb = rmsDb,
                    isLearningActive = isLearningActive,
                    onSphereTapped = onSphereTapped,
                    sphereSize = 280.dp
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Futuristic Status Typography
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        color = statusColor
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("os_status_text")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Subtle Animated Audio Waveform
                AudioWaveform(
                    isActive = isListening || isSpeaking || agentState == AgentState.EXECUTING,
                    rmsDb = rmsDb,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    height = 24.dp
                )

                // Task / Goal Execution Context (if any active)
                if (currentTask != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x331E293B))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = currentTask.goal,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 3. BOTTOM AREA (Proactive Suggestion Banner, Minimal Status Capsule & Optional Quick Text Input)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Proactive Suggestion Banner
                AnimatedVisibility(
                    visible = activeProactiveSuggestion != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (activeProactiveSuggestion != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x3338BDF8))
                                .border(1.dp, NeonAquaGlow.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("home_proactive_suggestion_banner")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = NeonAquaGlow,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PROACTIVE SUGGESTION (${(activeProactiveSuggestion.confidence * 100).toInt()}%)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                letterSpacing = 1.2.sp,
                                                color = NeonAquaGlow
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = activeProactiveSuggestion.intentSummary,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        ),
                                        maxLines = 1
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onDismissSuggestion?.invoke(activeProactiveSuggestion) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss",
                                            tint = TextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonAquaGlow)
                                            .clickable { onAcceptSuggestion?.invoke(activeProactiveSuggestion) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Execute",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showTextInputBar,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = onInputTextChanged,
                            placeholder = {
                                Text(
                                    text = "Instruct Autonomous Agent...",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("os_text_input_field"),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = GlassBackground,
                                unfocusedContainerColor = GlassBackground,
                                focusedBorderColor = NeonAquaGlow,
                                unfocusedBorderColor = Color(0x33818CF8),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (inputText.isNotBlank()) {
                                        onSubmitGoal(inputText)
                                        focusManager.clearFocus()
                                        showTextInputBar = false
                                    }
                                }
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    onSubmitGoal(inputText)
                                    focusManager.clearFocus()
                                    showTextInputBar = false
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(NeonAquaGlow.copy(alpha = 0.2f))
                                .testTag("os_send_goal_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send Goal",
                                tint = NeonAquaGlow,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = { showTextInputBar = false }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Input",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Minimal Bottom Capsule: ● AGENT ONLINE + Quick Keyboard toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0x221E293B))
                        .clickable { showTextInputBar = !showTextInputBar }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("os_bottom_status_capsule"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (voiceMode == VoiceMode.OFF) TextMuted else NeonGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (voiceMode == VoiceMode.OFF) "AGENT STANDBY" else "AGENT ONLINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = if (voiceMode == VoiceMode.OFF) TextMuted else TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Toggle Keyboard Input",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
