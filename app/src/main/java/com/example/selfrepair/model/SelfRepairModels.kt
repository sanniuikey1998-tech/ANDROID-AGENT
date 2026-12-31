package com.example.selfrepair.model

enum class SystemHealthState {
    HEALTHY,
    DEGRADED,
    WARNING,
    ERROR,
    CRITICAL
}

enum class HealthComponent(val displayName: String) {
    CPU("CPU Load"),
    RAM("Memory RAM"),
    STORAGE("Storage"),
    BATTERY("Battery Health"),
    NETWORK("Network Connectivity"),
    MICROPHONE("Microphone & Audio Focus"),
    SPEAKER("TTS & Speaker"),
    SCREEN("Display & Screen Wake"),
    ACCESSIBILITY("Accessibility Service"),
    FOREGROUND_SERVICE("Background Daemon"),
    AI_CONNECTIONS("AI Provider APIs"),
    LOCAL_MODELS("On-Device LLM"),
    DATABASE("Room Database"),
    MEMORY("Cognitive Memory & Embeddings"),
    AGENTS("Autonomous Sub-Agents"),
    TASK_EXECUTION("Task Pipeline")
}

data class ComponentHealth(
    val component: HealthComponent,
    val state: SystemHealthState,
    val metricValue: String,
    val details: String,
    val lastChecked: Long = System.currentTimeMillis()
)

enum class ErrorType {
    TIMEOUT,
    API_FAILURE,
    NETWORK_UNAVAILABLE,
    SERVICE_TERMINATED,
    VERIFICATION_FAILURE,
    UI_ELEMENT_NOT_FOUND,
    MEMORY_CORRUPTION,
    CONFIG_INVALID,
    PROVIDER_UNAVAILABLE,
    CRASH,
    VOICE_RECOGNITION_FAILURE,
    DB_ERROR
}

enum class Severity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class RepairConfidence {
    HIGH,   // Auto execute if safe
    MEDIUM, // Execute only if low risk & reversible
    LOW     // Wait for user approval
}

enum class RepairLevel(val levelNumber: Int, val description: String) {
    LEVEL_1_RETRY(1, "Retry operation with exponential backoff"),
    LEVEL_2_REFRESH_CONN(2, "Refresh network/API connection"),
    LEVEL_3_RESTART_COMPONENT(3, "Restart affected component/service"),
    LEVEL_4_SWITCH_PROVIDER(4, "Switch provider / model / fallback"),
    LEVEL_5_RESTORE_CONFIG(5, "Restore validated configuration defaults"),
    LEVEL_6_RESTORE_LAST_GOOD_STATE(6, "Restore last known good snapshot"),
    LEVEL_7_ROLLBACK(7, "Rollback recent change / task checkpoint"),
    LEVEL_8_USER_INTERVENTION(8, "Request user intervention")
}

data class ErrorDiagnosis(
    val errorId: String,
    val errorType: ErrorType,
    val rootCause: String,
    val severity: Severity,
    val affectedComponent: HealthComponent,
    val isRecoverable: Boolean,
    val recommendedLevel: RepairLevel,
    val confidence: RepairConfidence,
    val traceHierarchy: String, // SYMPTOM -> COMPONENT -> DEPENDENCY -> ROOT CAUSE
    val timestamp: Long = System.currentTimeMillis()
)

data class TaskCheckpoint(
    val checkpointId: String,
    val taskId: String,
    val taskTitle: String,
    val completedSteps: List<String>,
    val remainingSteps: List<String>,
    val snapshotState: Map<String, String>,
    val timestamp: Long = System.currentTimeMillis()
)

data class RepairAuditEntry(
    val auditId: String,
    val errorType: ErrorType,
    val diagnosisSummary: String,
    val repairLevel: RepairLevel,
    val actionTaken: String,
    val isAutoRepaired: Boolean,
    val isSuccess: Boolean,
    val rollbackTriggered: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class DiagnosticTestResult(
    val component: HealthComponent,
    val status: String, // PASS, WARNING, FAIL
    val executionTimeMs: Long,
    val message: String
)

data class ErrorKnowledgeNode(
    val errorPattern: String,
    val component: String,
    val rootCause: String,
    val bestRepairStrategy: String,
    val successRate: Float,
    val timesApplied: Int
)
