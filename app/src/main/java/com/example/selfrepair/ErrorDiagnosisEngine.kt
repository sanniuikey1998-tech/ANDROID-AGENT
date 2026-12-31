package com.example.selfrepair

import com.example.selfrepair.model.*
import java.util.UUID

class ErrorDiagnosisEngine {

    /**
     * Root Cause Analysis:
     * Traces: SYMPTOM -> COMPONENT -> DEPENDENCY -> ROOT CAUSE
     */
    fun diagnose(
        symptom: String,
        componentHint: HealthComponent? = null,
        rawException: Throwable? = null
    ): ErrorDiagnosis {
        val lower = symptom.lowercase()
        val errorId = UUID.randomUUID().toString().take(8)

        return when {
            // 1. API Timeout or Failure
            lower.contains("timeout") || lower.contains("timed out") || lower.contains("deadline") -> {
                ErrorDiagnosis(
                    errorId = errorId,
                    errorType = ErrorType.TIMEOUT,
                    rootCause = "High network latency or remote API throttling",
                    severity = Severity.MEDIUM,
                    affectedComponent = HealthComponent.AI_CONNECTIONS,
                    isRecoverable = true,
                    recommendedLevel = RepairLevel.LEVEL_4_SWITCH_PROVIDER,
                    confidence = RepairConfidence.HIGH,
                    traceHierarchy = "SYMPTOM: Gemini Request Timed Out -> COMPONENT: AI_CONNECTIONS -> DEPENDENCY: Network I/O -> ROOT CAUSE: Upstream Endpoint Congestion"
                )
            }

            // 2. UI Selector / Accessibility Failure
            lower.contains("element not found") || lower.contains("ui failure") || lower.contains("click failed") || lower.contains("selector") -> {
                ErrorDiagnosis(
                    errorId = errorId,
                    errorType = ErrorType.UI_ELEMENT_NOT_FOUND,
                    rootCause = "Dynamic DOM/Accessibility tree mutation or mismatched text label",
                    severity = Severity.MEDIUM,
                    affectedComponent = HealthComponent.ACCESSIBILITY,
                    isRecoverable = true,
                    recommendedLevel = RepairLevel.LEVEL_1_RETRY,
                    confidence = RepairConfidence.HIGH,
                    traceHierarchy = "SYMPTOM: Send button missing -> COMPONENT: AccessibilityService -> DEPENDENCY: Window Node Tree -> ROOT CAUSE: Asynchronous View Mutation"
                )
            }

            // 3. Verification Failure
            lower.contains("verification") || lower.contains("verify failed") || lower.contains("not sent") -> {
                ErrorDiagnosis(
                    errorId = errorId,
                    errorType = ErrorType.VERIFICATION_FAILURE,
                    rootCause = "Observed post-action screen state did not match expected success criteria",
                    severity = Severity.HIGH,
                    affectedComponent = HealthComponent.TASK_EXECUTION,
                    isRecoverable = true,
                    recommendedLevel = RepairLevel.LEVEL_7_ROLLBACK,
                    confidence = RepairConfidence.MEDIUM,
                    traceHierarchy = "SYMPTOM: Action reported complete without validation -> COMPONENT: ScreenInteractionEngine -> DEPENDENCY: Post-State Node Tree -> ROOT CAUSE: Interrupted Transaction"
                )
            }

            // 4. Voice / Microphone Failure
            lower.contains("mic") || lower.contains("audio focus") || lower.contains("speech recognizer") -> {
                ErrorDiagnosis(
                    errorId = errorId,
                    errorType = ErrorType.VOICE_RECOGNITION_FAILURE,
                    rootCause = "Audio focus preempted by another app or system recognizer stopped",
                    severity = Severity.MEDIUM,
                    affectedComponent = HealthComponent.MICROPHONE,
                    isRecoverable = true,
                    recommendedLevel = RepairLevel.LEVEL_3_RESTART_COMPONENT,
                    confidence = RepairConfidence.HIGH,
                    traceHierarchy = "SYMPTOM: Speech input silent -> COMPONENT: Microphone -> DEPENDENCY: Android AudioRecord -> ROOT CAUSE: Audio Focus Preemption"
                )
            }

            // 5. Database / Memory Corruption
            lower.contains("database") || lower.contains("sqlite") || lower.contains("corrupt") -> {
                ErrorDiagnosis(
                    errorId = errorId,
                    errorType = ErrorType.DB_ERROR,
                    rootCause = "Unclosed transaction or disk I/O lock contention",
                    severity = Severity.HIGH,
                    affectedComponent = HealthComponent.DATABASE,
                    isRecoverable = true,
                    recommendedLevel = RepairLevel.LEVEL_6_RESTORE_LAST_GOOD_STATE,
                    confidence = RepairConfidence.MEDIUM,
                    traceHierarchy = "SYMPTOM: SQL read locked -> COMPONENT: Room Database -> DEPENDENCY: SQLite Journal -> ROOT CAUSE: Incomplete Background Transaction"
                )
            }

            // Default Generic Diagnosis
            else -> {
                ErrorDiagnosis(
                    errorId = errorId,
                    errorType = ErrorType.API_FAILURE,
                    rootCause = symptom.ifEmpty { "Unexpected subsystem exception" },
                    severity = Severity.LOW,
                    affectedComponent = componentHint ?: HealthComponent.TASK_EXECUTION,
                    isRecoverable = true,
                    recommendedLevel = RepairLevel.LEVEL_1_RETRY,
                    confidence = RepairConfidence.MEDIUM,
                    traceHierarchy = "SYMPTOM: $symptom -> COMPONENT: ${componentHint?.name ?: "System"} -> DEPENDENCY: Subsystem -> ROOT CAUSE: Transient Execution Glitch"
                )
            }
        }
    }
}
