package com.example.proactive.model

import java.util.UUID

enum class CognitiveStage(val displayName: String, val shortDesc: String) {
    PERCEIVE("Perceive Context", "Observing screen, device signals, and user state"),
    UNDERSTAND("Understand Situation", "Semantic evaluation of intent and task progress"),
    REMEMBER("Recall Neural Memory", "Connecting relevant project knowledge and experiences"),
    PREDICT("Predict Intent", "Calculating high-confidence next actions"),
    SIMULATE("Simulate Consequences", "Evaluating expected state changes and failure modes"),
    EVALUATE("Evaluate Policy", "Calculating benefit vs risk and disruption"),
    DECIDE("Executive Decision", "Choosing between Act, Prepare, Suggest, or Wait"),
    EXECUTE_ACTION("Execute / Prepare", "Dispatching authorized autonomous steps"),
    OBSERVE_RESULT("Observe Reality", "Capturing UI and system state transitions"),
    VERIFY_OUTCOME("Verify Outcome", "Confirming expected state matches observed state"),
    REFLECT("Reflect & Self-Assess", "Assessing efficiency, correctness, and interruption"),
    LEARN_EXPERIENCE("Learn Experience", "Extracting reusable workflows and habits"),
    GENERALIZE_PATTERN("Generalize Pattern", "Forming broad cross-app semantic heuristics"),
    UPDATE_WORLD_MODEL("Update World Model", "Synchronizing personal twin and knowledge graph"),
    CALIBRATE_PREDICTIONS("Calibrate Predictions", "Adjusting confidence weights based on accuracy"),
    IDLE_STANDBY("Proactive Standby", "Monitoring events in energy-efficient ambient mode")
}

data class CausalLink(
    val id: String = UUID.randomUUID().toString(),
    val triggerAction: String,
    val expectedStateChange: String,
    val observedStateChange: String,
    val isCausallyVerified: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class SimulationPlan(
    val planId: String = UUID.randomUUID().toString(),
    val candidateActions: List<String>,
    val expectedOutcome: String,
    val potentialFailureModes: List<String>,
    val recoveryStrategy: String,
    val estimatedSafetyScore: Float = 0.95f
)

data class SimulationOutcome(
    val planId: String,
    val isFeasible: Boolean,
    val safestAlternative: String?,
    val confidence: Float
)

data class ProactiveMetrics(
    val totalPredictions: Int = 0,
    val successfulPredictions: Int = 0,
    val falsePositivePredictions: Int = 0,
    val userAcceptances: Int = 0,
    val userDismissals: Int = 0,
    val interruptionsTriggered: Int = 0,
    val interruptionsAvoided: Int = 0,
    val autonomousActionsCompleted: Int = 0,
    val averageConfidence: Float = 0.82f
) {
    val predictionAccuracy: Float
        get() = if (totalPredictions == 0) 0.85f else (successfulPredictions.toFloat() / totalPredictions.toFloat()).coerceIn(0f, 1f)

    val userAcceptanceRate: Float
        get() = if (userAcceptances + userDismissals == 0) 0.90f else (userAcceptances.toFloat() / (userAcceptances + userDismissals).toFloat()).coerceIn(0f, 1f)

    val interruptionRatio: Float
        get() = if (interruptionsTriggered + interruptionsAvoided == 0) 0.05f else (interruptionsTriggered.toFloat() / (interruptionsTriggered + interruptionsAvoided).toFloat()).coerceIn(0f, 1f)

    val proactiveUsefulnessScore: Float
        get() = ((predictionAccuracy * 0.4f) + (userAcceptanceRate * 0.4f) + ((1f - interruptionRatio) * 0.2f)).coerceIn(0f, 1f)
}

data class Milestone(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val deadlineTimestamp: Long? = null,
    val requiredTasks: List<String> = emptyList()
)

data class LongHorizonGoal(
    val id: String = UUID.randomUUID().toString(),
    val goalTitle: String,
    val overallObjective: String,
    val timeframeType: String = "Days", // "Hours", "Days", "Weeks"
    val milestones: List<Milestone> = emptyList(),
    val progressPercent: Int = 0,
    val isBlocked: Boolean = false,
    val blockerReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class TaskGraphNode(
    val id: String = UUID.randomUUID().toString(),
    val taskTitle: String,
    val assignedAgent: String = "MasterAgent",
    val prerequisiteNodeIds: List<String> = emptyList(),
    val isCompleted: Boolean = false,
    val outputArtifact: String? = null
)
