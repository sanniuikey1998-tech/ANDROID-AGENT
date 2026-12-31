package com.example.security

import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.RiskLevel

object ActionPermissionPolicy {

    private val highRiskKeywords = listOf(
        "pay", "buy", "purchase", "transfer", "checkout", "send money", "order", "bank",
        "delete account", "format", "factory reset", "uninstall", "credit card", "cvv", "pin", "otp"
    )

    private val mediumRiskKeywords = listOf(
        "delete", "remove", "send message", "post", "submit", "change password", "clear data"
    )

    fun evaluateRisk(action: AgentAction): RiskLevel {
        if (action.riskLevel == RiskLevel.HIGH) return RiskLevel.HIGH

        val targetStr = "${action.target?.text} ${action.target?.contentDescription} ${action.text} ${action.reason}".lowercase()

        for (kw in highRiskKeywords) {
            if (targetStr.contains(kw)) return RiskLevel.HIGH
        }

        for (kw in mediumRiskKeywords) {
            if (targetStr.contains(kw)) return RiskLevel.MEDIUM
        }

        return when (action.type) {
            ActionType.CLOSE_APP -> RiskLevel.MEDIUM
            ActionType.TYPE -> if (targetStr.contains("password") || targetStr.contains("pin")) RiskLevel.HIGH else RiskLevel.LOW
            else -> RiskLevel.LOW
        }
    }

    fun requiresExplicitConfirmation(action: AgentAction, confirmMediumRisk: Boolean = true): Boolean {
        val risk = evaluateRisk(action)
        return when (risk) {
            RiskLevel.HIGH -> true
            RiskLevel.MEDIUM -> confirmMediumRisk
            RiskLevel.LOW -> false
        }
    }

    fun requiresConfirmation(action: AgentAction): Boolean = requiresExplicitConfirmation(action)
}
