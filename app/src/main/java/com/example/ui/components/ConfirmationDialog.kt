package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AgentAction
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed

@Composable
fun ConfirmationDialog(
    action: AgentAction,
    onConfirm: () -> Unit,
    onReject: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onReject,
        containerColor = com.example.ui.theme.DarkSurface,
        titleContentColor = com.example.ui.theme.TextPrimary,
        textContentColor = com.example.ui.theme.TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = AmberWarning
            )
        },
        title = {
            Text(
                text = "Security Confirmation Required",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "The AI Agent requested a sensitive action:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Action Type: ${action.type}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!action.target?.text.isNullOrBlank()) {
                    Text(
                        text = "• Target: \"${action.target?.text}\"",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (!action.text.isNullOrBlank()) {
                    Text(
                        text = "• Input Content: \"${action.text}\"",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Do you authorize the agent to execute this operation?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = AmberWarning),
                modifier = Modifier.testTag("confirm_action_button")
            ) {
                Text("Authorize & Run", color = MaterialTheme.colorScheme.background)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onReject,
                modifier = Modifier.testTag("reject_action_button")
            ) {
                Text("Reject Action", color = DangerRed)
            }
        }
    )
}
