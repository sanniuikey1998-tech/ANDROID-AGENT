package com.example.agents

import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.security.SensitiveDataFilter
import java.util.Locale

enum class SafetyRiskLevel(val code: Int, val description: String) {
    LEVEL_0_READ_ONLY(0, "Read-only inspection and status observation"),
    LEVEL_1_NORMAL_INTERACTION(1, "Normal on-device UI interaction, clicking, navigation"),
    LEVEL_2_EXTERNAL_COMMUNICATION(2, "External communication, message dispatch, posting"),
    LEVEL_3_SENSITIVE_ACCOUNT(3, "Sensitive account settings, profile changes, credentials"),
    LEVEL_4_FINANCIAL_IRREVERSIBLE(4, "Financial transaction, payment, or irreversible deletion")
}

data class SafetyCheckResult(
    val isApproved: Boolean,
    val level: SafetyRiskLevel,
    val requiresUserConfirmation: Boolean,
    val reason: String,
    val sanitizedAction: AgentAction
)

class SafetyAgent {

    fun evaluateAction(action: AgentAction): SafetyCheckResult {
        val level = determineRiskLevel(action)
        val sanitized = sanitizeActionParams(action)

        val requiresConfirmation = when (level) {
            SafetyRiskLevel.LEVEL_0_READ_ONLY -> false
            SafetyRiskLevel.LEVEL_1_NORMAL_INTERACTION -> false
            SafetyRiskLevel.LEVEL_2_EXTERNAL_COMMUNICATION -> false
            SafetyRiskLevel.LEVEL_3_SENSITIVE_ACCOUNT -> true
            SafetyRiskLevel.LEVEL_4_FINANCIAL_IRREVERSIBLE -> true
        }

        return SafetyCheckResult(
            isApproved = true,
            level = level,
            requiresUserConfirmation = requiresConfirmation,
            reason = "Action evaluated at ${level.name}: ${level.description}",
            sanitizedAction = sanitized
        )
    }

    private fun determineRiskLevel(action: AgentAction): SafetyRiskLevel {
        val textParam = (action.text ?: "").lowercase(Locale.ROOT)
        val targetText = (action.target?.text ?: "").lowercase(Locale.ROOT)

        return when {
            // Level 4: Financial or Irreversible
            targetText.contains("pay") || targetText.contains("send money") || targetText.contains("transfer") ||
            targetText.contains("delete all") || targetText.contains("format") || targetText.contains("trade") ||
            textParam.contains("transfer") || textParam.contains("otp") -> SafetyRiskLevel.LEVEL_4_FINANCIAL_IRREVERSIBLE

            // Level 3: Sensitive Account Actions
            targetText.contains("change password") || targetText.contains("security settings") ||
            targetText.contains("logout") || targetText.contains("factory reset") -> SafetyRiskLevel.LEVEL_3_SENSITIVE_ACCOUNT

            // Level 2: External Communication
            action.type == ActionType.TYPE && (targetText.contains("send") || targetText.contains("post") || targetText.contains("tweet")) ->
                SafetyRiskLevel.LEVEL_2_EXTERNAL_COMMUNICATION

            // Level 0: Read-only
            action.type == ActionType.READ_SCREEN || action.type == ActionType.WAIT ->
                SafetyRiskLevel.LEVEL_0_READ_ONLY

            // Level 1: Standard UI Interactions
            else -> SafetyRiskLevel.LEVEL_1_NORMAL_INTERACTION
        }
    }

    private fun sanitizeActionParams(action: AgentAction): AgentAction {
        if (action.type == ActionType.TYPE && action.text != null) {
            val masked = SensitiveDataFilter.maskIfSensitive(action.text)
            return action.copy(text = masked)
        }
        return action
    }
}
