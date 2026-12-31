package com.example.handsfree.service

import com.example.handsfree.model.LockScreenSafetyLevel

class ScreenWakePolicy {

    /**
     * Determines whether the screen should be turned on for a command.
     * Rule: Screen stays OFF unless visual presentation or physical interaction/authentication is strictly required.
     */
    fun shouldWakeScreen(
        command: String,
        safetyLevel: LockScreenSafetyLevel,
        targetApp: String?,
        isVisualRequested: Boolean
    ): Pair<Boolean, String> {
        val lower = command.lowercase()

        // 1. Explicit visual request
        if (isVisualRequested || lower.contains("show me") || lower.contains("dikhao") || lower.contains("screen on")) {
            return Pair(true, "User explicitly requested visual output.")
        }

        // 2. Authentication UI required
        if (safetyLevel == LockScreenSafetyLevel.REQUIRES_USER_AUTHENTICATION) {
            return Pair(true, "Android Device Authentication / Biometric prompt requires screen UI.")
        }

        // 3. Launching an interactive app that requires user viewing
        if (targetApp != null && (lower.contains("kholo") || lower.contains("open"))) {
            return Pair(true, "Interactive visual app '$targetApp' requested.")
        }

        // 4. Safe lock-screen utilities: Keep Screen OFF!
        if (safetyLevel == LockScreenSafetyLevel.LOCK_SCREEN_SAFE) {
            return Pair(false, "Audio response is sufficient. Screen preserved in OFF state for battery & privacy.")
        }

        return Pair(false, "Screen kept OFF by default.")
    }
}
