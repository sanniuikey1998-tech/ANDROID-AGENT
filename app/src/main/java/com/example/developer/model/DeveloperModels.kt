package com.example.developer.model

data class DeveloperSystemMetrics(
    val heapUsedMb: Long = 0L,
    val heapMaxMb: Long = 0L,
    val heapPercent: Float = 0f,
    val activeThreads: Int = 0,
    val totalDbRecords: Int = 0,
    val apiLatencyMs: Long = 0L,
    val systemUptimeSeconds: Long = 0L,
    val isAccessibilityActive: Boolean = false,
    val isMicActive: Boolean = false
)

data class CapturedCrashLog(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val source: String,
    val errorMessage: String,
    val stackTraceSnippet: String,
    val severity: CrashSeverity = CrashSeverity.WARNING,
    val isAutoResolved: Boolean = false,
    val resolutionAction: String? = null
)

enum class CrashSeverity {
    INFO,
    WARNING,
    ERROR,
    CRITICAL
}

enum class SubsystemType(val displayName: String) {
    VOICE_AUDIO("Voice & Audio Subsystem"),
    HANDS_FREE("Hands-Free & Lock-Screen Service"),
    AUTONOMOUS_AGENT("Autonomous Agent Task Engine"),
    PROACTIVE_AI("Proactive Intelligence"),
    AGI_CORE("AGI Cognitive Core"),
    ROOM_DATABASE("Room Database & Persistence"),
    GEMINI_API("Gemini API Network Client")
}

enum class SimulatedFaultType(val displayName: String, val description: String) {
    API_TIMEOUT("API Network Timeout", "Simulate 15s latency spike on Gemini API"),
    DB_LOCK("SQLite Database Lock", "Simulate table transaction collision"),
    UI_SELECTOR_MISSING("UI Selector Not Found", "Simulate missing Accessibility Node"),
    MIC_BUFFER_STARVE("Microphone Buffer Underrun", "Simulate audio focus preemption"),
    MEMORY_PRESSURE("Memory Pressure Warning", "Simulate low available RAM condition")
}
