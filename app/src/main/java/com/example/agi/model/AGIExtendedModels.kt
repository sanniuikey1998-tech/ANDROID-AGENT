package com.example.agi.model

import java.util.UUID

/**
 * Represents abstract concepts and cross-domain relationships for transfer learning.
 */
data class AbstractConceptNode(
    val id: String = UUID.randomUUID().toString(),
    val conceptName: String,
    val description: String,
    val domain: String, // "Android UI", "Language", "File Storage", "Networking", "Reasoning"
    val generalizedRule: String,
    val concreteApplications: List<String> = emptyList(), // e.g. "WhatsApp", "Settings", "Obsidian"
    val relatedConceptIds: List<String> = emptyList(),
    val confidence: Float = 0.9f
)

/**
 * Structured introspection report answering self-awareness questions.
 */
data class IntrospectionReport(
    val currentActivity: String,
    val currentGoal: String,
    val completedSteps: List<String>,
    val failedSteps: List<String>,
    val availableTools: List<String>,
    val accessibleContexts: List<String>,
    val missingInformation: List<String>,
    val nextAction: String,
    val uncertaintySummary: String,
    val stateChangesDetected: String,
    val confidenceScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * 8-point Pre-action Metacognition & 5-point Post-action Verification.
 */
data class MetaCognitionTrace(
    val id: String = UUID.randomUUID().toString(),
    val actionName: String,
    val goal: String,
    val availableInformation: String,
    val missingInformation: String,
    val selectedTool: String,
    val potentialRisks: List<String>,
    val verificationStrategy: String,
    val isSafestPath: Boolean,
    val expectedOutcome: String,
    // Post-action verification
    val didSucceed: Boolean = false,
    val observedStateChange: String = "",
    val wasResultAccurate: Boolean = false,
    val strategyRevisionNeeded: Boolean = false,
    val distilledSkillOrMemory: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Represents a self-improvement proposal tested safely in sandbox.
 */
data class CandidateSelfImprovement(
    val id: String = UUID.randomUUID().toString(),
    val targetComponent: String, // "PromptStrategy", "ToolSelection", "ModelRouting", "ErrorRecovery"
    val changeDescription: String,
    val baselineScore: Float,
    val sandboxEvaluatedScore: Float,
    val status: ImprovementStatus = ImprovementStatus.EVALUATED_PENDING_APPROVAL,
    val patchDiffSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ImprovementStatus(val label: String) {
    CANDIDATE_GENERATED("Generated"),
    SANDBOX_TESTING("Testing in Sandbox"),
    EVALUATED_PENDING_APPROVAL("Pending Approval"),
    APPLIED("Applied & Active"),
    ROLLED_BACK("Rolled Back")
}

/**
 * Comprehensive Goal representation.
 */
data class AGIGoal(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val parentGoalId: String? = null,
    val goalType: AGIGoalType = AGIGoalType.USER_GOAL,
    val priority: GoalPriority = GoalPriority.HIGH,
    val deadlineMs: Long? = null,
    val requiredResources: List<String> = listOf("Gemini API", "Local Knowledge Graph"),
    val successCriteria: String,
    val safetyLevel: GoalSafetyLevel = GoalSafetyLevel.STANDARD_SAFE,
    val status: GoalStatus = GoalStatus.ACTIVE,
    val subGoals: List<String> = emptyList(),
    val progressPercent: Int = 0
)

enum class AGIGoalType(val label: String) {
    USER_GOAL("User Goal"),
    SUB_GOAL("Sub-Goal"),
    LONG_TERM_GOAL("Long-Term Project"),
    TEMPORARY_GOAL("Ephemeral Task"),
    BACKGROUND_LEARNING_GOAL("Explicit Background Learning")
}

enum class GoalPriority { LOW, MEDIUM, HIGH, CRITICAL }
enum class GoalSafetyLevel { READ_ONLY, STANDARD_SAFE, ELEVATED_APPROVAL, STRICT_NEVER_AUTONOMOUS }
enum class GoalStatus { PLANNED, ACTIVE, PAUSED, COMPLETED, FAILED }

/**
 * Benchmark test score in the AGI test suite.
 */
data class AGIBenchmarkResult(
    val benchmarkName: String,
    val category: String,
    val taskSuccess: Boolean,
    val stepsRequired: Int,
    val retriesCount: Int,
    val executionTimeMs: Long,
    val toolEfficiencyPercent: Int,
    val verificationAccuracyPercent: Int,
    val memoryReuseScore: Float,
    val adaptationScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)
