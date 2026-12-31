package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.security.PermissionManager
import com.example.security.PermissionStatus
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen

@Composable
fun PermissionsScreen(
    permissionStatus: PermissionStatus,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val permissionManager = PermissionManager(context)
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "System Permissions & Access",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Required capabilities for autonomous Android operation",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRefresh, modifier = Modifier.testTag("refresh_permissions_button")) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = CyberCyan)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Accessibility Service Card (MANDATORY)
        PermissionItemCard(
            title = "Accessibility Service",
            description = "Allows the agent to observe screen elements, perform gestures, tap buttons, scroll, and type safely on your behalf.",
            icon = Icons.Default.AccessibilityNew,
            isGranted = permissionStatus.accessibility,
            actionLabel = if (permissionStatus.accessibility) "Enabled" else "Enable in Settings",
            onAction = {
                try {
                    context.startActivity(permissionManager.getAccessibilitySettingsIntent())
                } catch (_: android.content.ActivityNotFoundException) { }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Microphone Card
        PermissionItemCard(
            title = "Microphone (Voice Control)",
            description = "Enables real-time natural language speech-to-text input in English & Hindi.",
            icon = Icons.Default.Mic,
            isGranted = permissionStatus.microphone,
            actionLabel = if (permissionStatus.microphone) "Granted" else "App Permissions",
            onAction = {
                try {
                    context.startActivity(permissionManager.getAppSettingsIntent())
                } catch (_: android.content.ActivityNotFoundException) { }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Screen Overlay Card
        PermissionItemCard(
            title = "Display Over Other Apps",
            description = "Allows the agent to present floating indicators and confirmation dialogs over other applications.",
            icon = Icons.Default.Layers,
            isGranted = permissionStatus.overlay,
            actionLabel = if (permissionStatus.overlay) "Granted" else "Grant Overlay",
            onAction = {
                try {
                    context.startActivity(permissionManager.getOverlaySettingsIntent())
                } catch (_: android.content.ActivityNotFoundException) { }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Notifications Card
        PermissionItemCard(
            title = "Notifications",
            description = "Provides ongoing background status updates and an instant emergency stop button.",
            icon = Icons.Default.Notifications,
            isGranted = permissionStatus.notifications,
            actionLabel = if (permissionStatus.notifications) "Granted" else "Enable Notifications",
            onAction = {
                try {
                    context.startActivity(permissionManager.getAppSettingsIntent())
                } catch (_: android.content.ActivityNotFoundException) { }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PermissionItemCard(
    title: String,
    description: String,
    icon: ImageVector,
    isGranted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            1.dp,
            if (isGranted) NeonGreen.copy(alpha = 0.3f) else AmberWarning.copy(alpha = 0.3f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isGranted) NeonGreen else AmberWarning,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isGranted) NeonGreen else AmberWarning,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!isGranted) {
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(actionLabel, color = MaterialTheme.colorScheme.background)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NeonGreen.copy(alpha = 0.15f),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = "Active & Verified",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
