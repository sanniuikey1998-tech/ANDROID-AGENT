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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.components.GlassPanel
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DeepCosmicBackground
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.NeonAquaGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HelpScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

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
            .testTag("help_screen")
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
                    modifier = Modifier.testTag("help_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CelestialCyanGlow
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = "HELP & GESTURE GUIDE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = NeonAquaGlow
                        )
                    )
                    Text(
                        text = "VOICE COMMANDS & INTERACTION CONTROLS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            color = TextMuted
                        )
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
                // 1. Gesture Navigation
                HelpSection(
                    title = "GESTURE SYSTEM",
                    icon = Icons.Default.Swipe,
                    items = listOf(
                        "Left Edge → Swipe Right" to "Opens the Left Side Navigation Panel with all OS modules.",
                        "Right Edge → Swipe Left" to "Opens the Right Side Settings & Quick Configuration Panel.",
                        "Tap Outside Panel" to "Closes any active overlay panel smoothly.",
                        "Tap Central AI Sphere" to "Activates/toggles voice listening & autonomous recognition."
                    )
                )

                // 2. Multilingual Voice Commands
                HelpSection(
                    title = "VOICE COMMANDS (EN / HI / HINGLISH)",
                    icon = Icons.Default.Mic,
                    items = listOf(
                        "\"Open YouTube and search lo-fi music\"" to "Autonomous app navigation and automated interaction.",
                        "\"Obsidian me save karo: Meeting notes\"" to "Directly writes formatted Markdown note to your Obsidian vault.",
                        "\"Sync my memory\" / \"Obsidian sync karo\"" to "Triggers instantaneous bidirectional Markdown synchronization.",
                        "\"Learn about Jetpack Compose Canvas\"" to "Autonomous Research & Learning Engine acquires skills.",
                        "\"Emergency Stop\" / \"Ruk jao\"" to "Instantly cancels all autonomous operations and halts execution."
                    )
                )

                // 3. Continuous Voice Mode
                HelpSection(
                    title = "CONTINUOUS VOICE MODE",
                    icon = Icons.Default.GraphicEq,
                    items = listOf(
                        "Auto-Loop Conversation" to "The assistant remains active across commands (Listen → Execute → Respond → Return to Listen).",
                        "Automatic Language Switching" to "Seamlessly transitions between English, Hindi, and Hinglish without manual toggling."
                    )
                )
            }
        }
    }
}

@Composable
private fun HelpSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    items: List<Pair<String, String>>
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = DarkCard
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CelestialCyanGlow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = CelestialCyanGlow
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { (cmd, desc) ->
                    Column {
                        Text(
                            text = cmd,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ElectricVioletGlow
                            )
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
