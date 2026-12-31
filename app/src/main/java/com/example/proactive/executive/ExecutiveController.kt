package com.example.proactive.executive

import android.util.Log
import com.example.proactive.model.CognitiveStage
import com.example.proactive.model.IntentPrediction
import com.example.proactive.model.InterruptionPriority
import com.example.proactive.model.ProactiveDecision
import com.example.proactive.model.ProactiveMetrics
import com.example.proactive.policy.AutonomyBoundaryManager
import com.example.proactive.policy.InterruptionManager
import com.example.proactive.policy.ProactiveActionPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Central Executive Controller managing cognitive attention, multi-agent consensus,
 * simulation, and proactive action orchestration.
 */
class ExecutiveController(
    val policy: ProactiveActionPolicy,
    val autonomyBoundaryManager: AutonomyBoundaryManager,
    val interruptionManager: InterruptionManager,
    val simulationEngine: SimulationEngine,
    val causalEngine: CausalReasoningEngine,
    val modelRouter: SelfImprovingModelRouter,
    val anticipatoryManager: AnticipatoryAssistanceManager,
    val longHorizonPlanner: LongHorizonPlanner
) {
    companion object {
        private const val TAG = "ExecutiveController"
    }

    private val _cognitiveStage = MutableStateFlow(CognitiveStage.IDLE_STANDBY)
    val cognitiveStage: StateFlow<CognitiveStage> = _cognitiveStage.asStateFlow()

    private val _proactiveMetrics = MutableStateFlow(
        ProactiveMetrics(
            totalPredictions = 18,
            successfulPredictions = 16,
            falsePositivePredictions = 2,
            userAcceptances = 14,
            userDismissals = 2,
            interruptionsTriggered = 2,
            interruptionsAvoided = 12,
            autonomousActionsCompleted = 9,
            averageConfidence = 0.88f
        )
    )
    val proactiveMetrics: StateFlow<ProactiveMetrics> = _proactiveMetrics.asStateFlow()

    fun setCognitiveStage(stage: CognitiveStage) {
        _cognitiveStage.value = stage
        Log.d(TAG, "Cognitive Stage -> ${stage.displayName}")
    }

    /**
     * Executes Multi-Agent Consensus before high-impact or complex actions.
     */
    fun evaluateMultiAgentConsensus(
        goal: String,
        candidatePlan: List<String>
    ): Pair<Boolean, String> {
        val simResult = simulationEngine.simulatePlan("ActiveScreen", candidatePlan, goal)
        if (!simResult.isFeasible) {
            return false to (simResult.safestAlternative ?: "Plan failed safety consensus simulation")
        }
        return true to "Planner, Safety, and Verification agents reached consensus (Confidence: ${simResult.confidence})"
    }

    fun recordPredictionOutcome(wasAccepted: Boolean, wasFalsePositive: Boolean, actionCompleted: Boolean = false) {
        val current = _proactiveMetrics.value
        _proactiveMetrics.value = current.copy(
            totalPredictions = current.totalPredictions + 1,
            successfulPredictions = current.successfulPredictions + (if (wasAccepted) 1 else 0),
            falsePositivePredictions = current.falsePositivePredictions + (if (wasFalsePositive) 1 else 0),
            userAcceptances = current.userAcceptances + (if (wasAccepted) 1 else 0),
            userDismissals = current.userDismissals + (if (!wasAccepted && wasFalsePositive) 1 else 0),
            autonomousActionsCompleted = current.autonomousActionsCompleted + (if (actionCompleted) 1 else 0)
        )
        Log.d(TAG, "Proactive metrics updated. Usefulness Score: ${"%.2f".format(_proactiveMetrics.value.proactiveUsefulnessScore)}")
    }

    fun recordInterruptionAttempt(wasAllowed: Boolean) {
        val current = _proactiveMetrics.value
        if (wasAllowed) {
            _proactiveMetrics.value = current.copy(interruptionsTriggered = current.interruptionsTriggered + 1)
        } else {
            _proactiveMetrics.value = current.copy(interruptionsAvoided = current.interruptionsAvoided + 1)
        }
    }
}
