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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.language.ResponseLanguageMode
import com.example.obsidian.model.ObsidianConnectionState
import com.example.personality.PersonalityStyle
import com.example.ui.AgentSettingsState
import com.example.ui.ScreenTab
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DeepCosmicBackground
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.NeonAquaGlow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.VoiceMode

@Composable
fun SettingsPanel(
    settings: AgentSettingsState,
    voiceMode: VoiceMode,
    obsidianConnectionState: ObsidianConnectionState,
    onVoiceModeChanged: (VoiceMode) -> Unit,
    onLanguageModeChanged: (ResponseLanguageMode) -> Unit,
    onPersonalityChanged: (PersonalityStyle) -> Unit,
    onModelChanged: (String) -> Unit,
    onToggleConfirmHighRisk: (Boolean) -> Unit,
    onTogglePrivacyFilter: (Boolean) -> Unit,
    onSyncObsidianNow: () -> Unit,
    onOpenFullSettings: () -> Unit,
    onClosePanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(310.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        GlassBackground.copy(alpha = 0.92f),
                        DeepCosmicBackground.copy(alpha = 0.96f)
                    )
                )
            )
            .testTag("right_settings_panel")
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
                IconButton(
                    onClick = onClosePanel,
                    modifier = Modifier.testTag("close_settings_panel_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Settings",
                        tint = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "NEURAL CONFIG",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = CelestialCyanGlow
                        )
                    )
                    Text(
                        text = "AGENT PARAMETERS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            color = TextMuted
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Settings Controls List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Voice Mode Selector
                SectionHeader(title = "VOICE ENGINE", icon = Icons.Default.Mic)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VoiceModeChip(
                        title = "Wake-Word",
                        selected = voiceMode == VoiceMode.WAKE_WORD,
                        onClick = { onVoiceModeChanged(VoiceMode.WAKE_WORD) },
                        modifier = Modifier.weight(1f)
                    )
                    VoiceModeChip(
                        title = "Continuous",
                        selected = voiceMode == VoiceMode.CONTINUOUS,
                        onClick = { onVoiceModeChanged(VoiceMode.CONTINUOUS) },
                        modifier = Modifier.weight(1f)
                    )
                    VoiceModeChip(
                        title = "Push-to-Talk",
                        selected = voiceMode == VoiceMode.PUSH_TO_TALK,
                        onClick = { onVoiceModeChanged(VoiceMode.PUSH_TO_TALK) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 2. Language Intelligence
                SectionHeader(title = "LANGUAGE MODE", icon = Icons.Default.Language)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        ResponseLanguageMode.AUTO to "Auto",
                        ResponseLanguageMode.ENGLISH to "EN",
                        ResponseLanguageMode.HINDI to "HI",
                        ResponseLanguageMode.HINGLISH to "Hinglish"
                    ).forEach { (mode, label) ->
                        val isSelected = settings.languageMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NeonAquaGlow.copy(alpha = 0.2f) else DarkSurfaceElevated)
                                .clickable { onLanguageModeChanged(mode) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) NeonAquaGlow else TextSecondary
                                )
                            )
                        }
                    }
                }

                // 3. AI Model Selection
                SectionHeader(title = "GEMINI CORE", icon = Icons.Default.Psychology)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "gemini-2.5-flash" to "Gemini 2.5 Flash (Ultra-Fast)",
                        "gemini-2.5-pro" to "Gemini 2.5 Pro (High-Reasoning)"
                    ).forEach { (modelId, modelName) ->
                        val isSelected = settings.selectedModel == modelId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ElectricVioletGlow.copy(alpha = 0.2f) else DarkSurfaceElevated)
                                .clickable { onModelChanged(modelId) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = modelName,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) TextPrimary else TextSecondary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ElectricVioletGlow,
                                        fontWeight = FontWeight.Black
                                    )
                                )
                            }
                        }
                    }
                }

                // 4. Obsidian Knowledge Vault
                SectionHeader(title = "OBSIDIAN VAULT", icon = Icons.Default.AutoStories)
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    backgroundColor = DarkSurfaceElevated
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isVaultConnected = obsidianConnectionState == ObsidianConnectionState.VAULT_CONNECTED || obsidianConnectionState == ObsidianConnectionState.SYNCED
                            Text(
                                text = if (isVaultConnected) "Connected (AI Knowledge)" else "Vault Disconnected",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isVaultConnected) NeonGreen else TextMuted
                                )
                            )
                            IconButton(
                                onClick = onSyncObsidianNow,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Sync Obsidian",
                                    tint = NeonAquaGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Safety & Security Toggles
                SectionHeader(title = "SAFETY CONTROLS", icon = Icons.Default.Security)
                ToggleRow(
                    label = "Confirm High-Risk Actions",
                    checked = settings.confirmHighRiskActions,
                    onCheckedChange = onToggleConfirmHighRisk
                )
                ToggleRow(
                    label = "Privacy Redaction Filter",
                    checked = settings.isPrivacyFilterEnabled,
                    onCheckedChange = onTogglePrivacyFilter
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Full Settings Button
            ElevatedButton(
                onClick = {
                    onOpenFullSettings()
                    onClosePanel()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_full_settings_button"),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = ElectricVioletGlow.copy(alpha = 0.25f),
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = NeonAquaGlow
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ADVANCED SETTINGS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CelestialCyanGlow,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = CelestialCyanGlow
            )
        )
    }
}

@Composable
private fun VoiceModeChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) ElectricVioletGlow.copy(alpha = 0.25f) else DarkSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) NeonAquaGlow else TextSecondary
            )
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NeonAquaGlow,
                checkedTrackColor = ElectricVioletGlow.copy(alpha = 0.4f),
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = DarkBackground
            )
        )
    }
}
