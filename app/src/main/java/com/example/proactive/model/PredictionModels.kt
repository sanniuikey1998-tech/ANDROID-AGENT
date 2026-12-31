package com.example.proactive.model

import java.util.UUID

enum class ActionRiskLevel(val label: String) {
    NEGLIGIBLE("Negligible Risk"),
    LOW("Low Risk (Reversible)"),
    MEDIUM("Medium Risk (Prompt First)"),
    HIGH("High Risk (Irreversible/Financial)")
}

data class PredictionEvidence(
    val signalSource: String, // "TimePattern", "AppSequence", "RecentGoal", "HabitMatch"
    val description: String,
    val weight: Float = 0.8f
)

data class IntentPrediction(
    val id: String = UUID.randomUUID().toString(),
    val intentSummary: String,
    val suggestedGoalOrCommand: String,
    val confidence: Float, // 0.0 to 1.0 (never 1.0)
    val evidence: List<PredictionEvidence> = emptyList(),
    val risk: ActionRiskLevel = ActionRiskLevel.LOW,
    val isReversible: Boolean = true,
    val expectedBenefit: Float = 0.85f, // 0.0 to 1.0
    val requiresExplicitUserApproval: Boolean = false,
    val preparedContextSummary: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class PredictionMemoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val predictionText: String,
    val confidenceAtPrediction: Float,
    val contextDescription: String,
    val userAcceptedOrActed: Boolean,
    val wasFalsePositive: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val calibrationDelta: Float = 0f
)

data class HabitPattern(
    val id: String = UUID.randomUUID().toString(),
    val patternName: String,
    val sequenceSteps: List<String>,
    val triggerContext: String, // e.g. "Morning 09:00", "After Chrome open", "Post Research"
    val occurrenceCount: Int = 1,
    val confidence: Float = 0.75f,
    val successRate: Float = 0.90f,
    val lastOccurred: Long = System.currentTimeMillis()
)

data class RoutineStep(
    val stepIndex: Int,
    val stepLabel: String,
    val targetApp: String? = null,
    val actionDescription: String,
    val isAutomated: Boolean = true
)

data class RoutineDefinition(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val triggerPattern: String,
    val steps: List<RoutineStep>,
    val isEnabled: Boolean = true,
    val runCount: Int = 0,
    val lastRun: Long? = null
)
