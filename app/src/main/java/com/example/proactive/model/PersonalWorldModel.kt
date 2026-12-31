package com.example.proactive.model

import java.util.UUID

enum class AttentionState(val displayName: String) {
    AVAILABLE("Available"),
    BUSY("Busy"),
    FOCUSED("Deep Focus"),
    IDLE("Idle / Ambient"),
    AWAY("Away from Device"),
    QUIET_MODE("Quiet / Do Not Disturb")
}

enum class InterruptionPriority(val weight: Int) {
    URGENT(5),
    IMPORTANT(4),
    USEFUL(3),
    OPTIONAL(2),
    IRRELEVANT(1)
}

data class DeviceContextState(
    val currentAppPackage: String = "com.example.androidai",
    val currentAppLabel: String = "Assistant OS",
    val currentActivityName: String = "MainActivity",
    val batteryPercent: Int = 85,
    val isCharging: Boolean = true,
    val isWifiConnected: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

data class UserContextSnapshot(
    val currentApp: String = "Assistant OS",
    val activeTaskGoal: String? = null,
    val recentActivities: List<String> = emptyList(),
    val activeProject: String = "General Assistant",
    val currentAttentionState: AttentionState = AttentionState.AVAILABLE,
    val timeOfDayDesc: String = "Morning",
    val isUserInteracting: Boolean = false
)

data class UserOperationalModel(
    val preferredLanguage: String = "en",
    val preferredResponseStyle: String = "Warm & Direct",
    val preferredAIModels: Map<String, String> = mapOf(
        "coding" to "gemini-2.5-pro",
        "reasoning" to "gemini-2.5-pro",
        "vision" to "gemini-2.5-flash",
        "voice" to "gemini-2.5-flash"
    ),
    val activeProjects: List<String> = listOf("Research", "Daily Productivity", "Learning"),
    val frequentApps: List<String> = listOf("YouTube", "Chrome", "Notes", "Obsidian"),
    val userPriorities: List<String> = listOf("Focus", "Fast Execution", "Accuracy"),
    val activeGoals: List<String> = emptyList()
)

data class PersonalWorldModel(
    val deviceContext: DeviceContextState = DeviceContextState(),
    val userOperationalModel: UserOperationalModel = UserOperationalModel(),
    val attentionState: AttentionState = AttentionState.AVAILABLE,
    val activeProject: String = "General",
    val activeGoal: String? = null,
    val currentTaskDescription: String = "Ready",
    val recentActivityLog: List<String> = emptyList(),
    val lastUpdated: Long = System.currentTimeMillis()
)
