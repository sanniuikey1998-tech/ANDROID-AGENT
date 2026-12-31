package com.example.errorboundary.model

enum class SubsystemDomain(val displayName: String) {
    VOICE("Voice Audio Pipeline"),
    WAKE("Wake Word Detection"),
    LLM("AI LLM Model Provider"),
    MEMORY("Memory & Semantic Vectors"),
    TOOLS("Action Tools & Handlers"),
    ANDROID("Android System Services"),
    ACCESSIBILITY("Accessibility UI Automation"),
    NETWORK("Network Sockets & Connectivity"),
    DATABASE("Room SQLite Database"),
    AGENTS("Multi-Agent Orchestration"),
    UI("Compose UI Layer")
}

enum class ErrorSeverity {
    INFO,
    WARNING,
    RECOVERABLE,
    TASK_FAILURE,
    CRITICAL
}

enum class SubsystemStatus {
    ONLINE,
    DEGRADED,
    OFFLINE
}

data class UserLogEntry(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val isActionItem: Boolean = false,
    val category: String = "General"
)

data class DeveloperDiagnosticLogEntry(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val domain: SubsystemDomain,
    val technicalError: String,
    val stackTrace: String,
    val severity: ErrorSeverity,
    val recoveryAttempted: String,
    val wasSilentRecovery: Boolean,
    val latencyMs: Long = 0L
)

data class SubsystemHealthState(
    val domain: SubsystemDomain,
    val status: SubsystemStatus = SubsystemStatus.ONLINE,
    val lastError: String? = null,
    val lastRecoveryTime: Long = 0L,
    val consecutiveFailures: Int = 0
)
