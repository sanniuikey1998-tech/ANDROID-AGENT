package com.example.handsfree.service

import com.example.handsfree.model.LockScreenSafetyLevel

data class CommandClassification(
    val originalCommand: String,
    val normalizedCommand: String,
    val targetApp: String?,
    val intentAction: String,
    val safetyLevel: LockScreenSafetyLevel,
    val requiresScreenWake: Boolean,
    val requiresBiometricOrPin: Boolean,
    val isHindi: Boolean,
    val explanation: String
)

class LockScreenSafetyClassifier {

    fun classify(command: String): CommandClassification {
        val lower = command.trim().lowercase()

        val isHindi = lower.contains("kholo") || lower.contains("karo") || 
                      lower.contains("bhejo") || lower.contains("batao") || 
                      lower.contains("neeche") || lower.contains("upar") ||
                      lower.contains("yahan") || lower.contains("par")

        // 1. High Sensitivity: Banking, Trading, Password Managers, Direct Payments
        if (lower.contains("bank") || lower.contains("trading") || lower.contains("btc buy") || 
            lower.contains("delta exchange") || lower.contains("payment") || lower.contains("password") ||
            lower.contains("credential") || lower.contains("delete account")) {
            return CommandClassification(
                originalCommand = command,
                normalizedCommand = lower,
                targetApp = extractApp(lower),
                intentAction = "FINANCIAL_TRANSACTION_OR_CREDENTIAL",
                safetyLevel = LockScreenSafetyLevel.REQUIRES_USER_AUTHENTICATION,
                requiresScreenWake = true,
                requiresBiometricOrPin = true,
                isHindi = isHindi,
                explanation = "Financial or credential actions strictly require Android Device Authentication."
            )
        }

        // 2. Private data: Private notes, WhatsApp chats, Private messages, protected files
        if (lower.contains("private notes") || lower.contains("private message") || 
            lower.contains("whatsapp message") || lower.contains("read my messages") ||
            lower.contains("read messages") || lower.contains("protected file")) {
            return CommandClassification(
                originalCommand = command,
                normalizedCommand = lower,
                targetApp = "WhatsApp",
                intentAction = "READ_PRIVATE_DATA",
                safetyLevel = LockScreenSafetyLevel.REQUIRES_USER_AUTHENTICATION,
                requiresScreenWake = true,
                requiresBiometricOrPin = true,
                isHindi = isHindi,
                explanation = "Accessing private messages requires user authentication."
            )
        }

        // 3. Lock-screen safe operations: time, weather, timer, alarms, public device controls
        if (lower.contains("time") || lower.contains("samay") || lower.contains("kitne baje") ||
            lower.contains("weather") || lower.contains("mausam") || 
            lower.contains("timer") || lower.contains("remind me") || lower.contains("alarm") ||
            lower.contains("battery") || lower.contains("volume")) {
            return CommandClassification(
                originalCommand = command,
                normalizedCommand = lower,
                targetApp = null,
                intentAction = "QUERY_SAFE_UTILITY",
                safetyLevel = LockScreenSafetyLevel.LOCK_SCREEN_SAFE,
                requiresScreenWake = false, // Voice response is sufficient, screen stays OFF!
                requiresBiometricOrPin = false,
                isHindi = isHindi,
                explanation = "Safe utility query executable directly on lock-screen with screen OFF."
            )
        }

        // 4. App Launch / Screen interactions requiring Unlock (Chrome, YouTube, Gallery, Settings)
        val targetApp = extractApp(lower)
        if (targetApp != null || lower.contains("scroll") || lower.contains("type") || lower.contains("click") || lower.contains("press")) {
            return CommandClassification(
                originalCommand = command,
                normalizedCommand = lower,
                targetApp = targetApp,
                intentAction = "APP_OR_UI_INTERACTION",
                safetyLevel = LockScreenSafetyLevel.REQUIRES_UNLOCK,
                requiresScreenWake = true,
                requiresBiometricOrPin = false,
                isHindi = isHindi,
                explanation = "Launching apps or navigating UI requires device to be unlocked."
            )
        }

        // Default: requires unlock for general safety
        return CommandClassification(
            originalCommand = command,
            normalizedCommand = lower,
            targetApp = null,
            intentAction = "GENERAL_COMMAND",
            safetyLevel = LockScreenSafetyLevel.REQUIRES_UNLOCK,
            requiresScreenWake = false,
            requiresBiometricOrPin = false,
            isHindi = isHindi,
            explanation = "General command evaluated with safe unlock policy."
        )
    }

    private fun extractApp(cmd: String): String? {
        return when {
            cmd.contains("whatsapp") -> "WhatsApp"
            cmd.contains("chrome") || cmd.contains("browser") -> "Chrome"
            cmd.contains("youtube") -> "YouTube"
            cmd.contains("gallery") || cmd.contains("photos") || cmd.contains("photo") -> "Gallery"
            cmd.contains("notepad") || cmd.contains("notes") || cmd.contains("obsidian") -> "Notes"
            cmd.contains("settings") -> "Settings"
            cmd.contains("delta exchange") || cmd.contains("trading") -> "Delta Exchange"
            else -> null
        }
    }
}
