package com.example.core.agent

enum class AgentBrainState(val displayName: String) {
    IDLE("Idle"),
    LISTENING("Listening"),
    UNDERSTANDING("Understanding Goal"),
    PLANNING("Planning Task Steps"),
    WAITING_FOR_PERMISSION("Awaiting User Confirmation"),
    EXECUTING("Executing Action"),
    VERIFYING("Verifying Screen Result"),
    RECOVERING("Self-Healing / Recovery"),
    COMPLETED("Task Completed"),
    RESPONDING("Responding to User"),
    WAKE_WAITING("Waiting for Wake Word"),
    CANCELLED("Stopped / Cancelled")
}

data class ActiveAgentStatus(
    val activeAgentName: String = "MasterAgent",
    val currentActionDescription: String = "Ready for voice or text prompt",
    val progressPercent: Int = 0,
    val stepCount: Int = 0,
    val totalSteps: Int = 0
)
