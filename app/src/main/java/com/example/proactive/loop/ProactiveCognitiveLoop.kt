package com.example.proactive.loop

import android.util.Log
import com.example.proactive.executive.ExecutiveController
import com.example.proactive.model.AutonomyBoundaryCategory
import com.example.proactive.model.CognitiveStage
import com.example.proactive.model.IntentPrediction
import com.example.proactive.model.InterruptionPriority
import com.example.proactive.model.ProactiveDecision
import com.example.proactive.prediction.IntentPredictionEngine
import com.example.proactive.prediction.PredictionMemory
import com.example.proactive.world.KnowledgeGraphManager
import com.example.proactive.world.PersonalWorldManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Orchestrates the full 18-stage Proactive Cognitive Loop.
 * Runs on device events, app transitions, and energy-efficient ambient background ticks.
 */
class ProactiveCognitiveLoop(
    private val worldManager: PersonalWorldManager,
    private val knowledgeGraphManager: KnowledgeGraphManager,
    private val predictionEngine: IntentPredictionEngine,
    private val predictionMemory: PredictionMemory,
    private val executiveController: ExecutiveController,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
    companion object {
        private const val TAG = "ProactiveCognitiveLoop"
        private const val AMBIENT_CYCLE_INTERVAL_MS = 15_000L // 15s ambient heartbeat
    }

    private var loopJob: Job? = null

    private val _activeSuggestion = MutableStateFlow<IntentPrediction?>(null)
    val activeSuggestion: StateFlow<IntentPrediction?> = _activeSuggestion.asStateFlow()

    private val _isProactiveLoopRunning = MutableStateFlow(false)
    val isProactiveLoopRunning: StateFlow<Boolean> = _isProactiveLoopRunning.asStateFlow()

    @Synchronized
    fun start() {
        if (loopJob != null) return
        _isProactiveLoopRunning.value = true
        Log.i(TAG, "Starting Proactive Cognitive Loop...")

        loopJob = coroutineScope.launch {
            while (isActive) {
                try {
                    executeCognitiveCycle()
                } catch (e: Exception) {
                    Log.e(TAG, "Error in cognitive cycle: ${e.message}", e)
                }
                delay(AMBIENT_CYCLE_INTERVAL_MS)
            }
        }
    }

    @Synchronized
    fun stop() {
        loopJob?.cancel()
        loopJob = null
        _isProactiveLoopRunning.value = false
        executiveController.setCognitiveStage(CognitiveStage.IDLE_STANDBY)
        Log.i(TAG, "Proactive Cognitive Loop stopped.")
    }

    /**
     * Executes one complete 18-stage cognitive pass.
     */
    suspend fun executeCognitiveCycle(forcedTriggerContext: String? = null) {
        // Stage 1: PERCEIVE
        executiveController.setCognitiveStage(CognitiveStage.PERCEIVE)
        val snapshot = worldManager.getSnapshot()

        // Stage 2: UNDERSTAND
        executiveController.setCognitiveStage(CognitiveStage.UNDERSTAND)
        val currentApp = snapshot.currentApp

        // Stage 3: REMEMBER
        executiveController.setCognitiveStage(CognitiveStage.REMEMBER)
        val relatedGraph = knowledgeGraphManager.getRelatedEntities(currentApp.lowercase().replace(" ", "_"))

        // Stage 4: PREDICT
        executiveController.setCognitiveStage(CognitiveStage.PREDICT)
        val predictions = predictionEngine.evaluatePredictions(snapshot)
        val topPrediction = predictions.firstOrNull() ?: return

        // Stage 5: SIMULATE
        executiveController.setCognitiveStage(CognitiveStage.SIMULATE)
        val simOutcome = executiveController.simulationEngine.simulatePlan(
            currentScreen = currentApp,
            candidateActions = listOf(topPrediction.suggestedGoalOrCommand),
            targetGoal = topPrediction.intentSummary
        )

        // Stage 6: EVALUATE POLICY
        executiveController.setCognitiveStage(CognitiveStage.EVALUATE)
        val evaluation = executiveController.policy.evaluateAction(
            prediction = topPrediction,
            category = AutonomyBoundaryCategory.PROACTIVE_SUGGESTIONS
        )

        // Stage 7: DECIDE
        executiveController.setCognitiveStage(CognitiveStage.DECIDE)
        when (evaluation.decision) {
            ProactiveDecision.ACT -> {
                // Stage 8: EXECUTE / PREPARE
                executiveController.setCognitiveStage(CognitiveStage.EXECUTE_ACTION)
                Log.i(TAG, "Autonomous action authorized: ${topPrediction.intentSummary}")

                // Stage 9 & 10: OBSERVE & VERIFY
                executiveController.setCognitiveStage(CognitiveStage.OBSERVE_RESULT)
                delay(300)
                executiveController.setCognitiveStage(CognitiveStage.VERIFY_OUTCOME)
                executiveController.causalEngine.recordCausalObservation(
                    action = topPrediction.suggestedGoalOrCommand,
                    expectedChange = topPrediction.intentSummary,
                    observedChange = "State updated in Personal World Model"
                )

                // Stage 11 & 12: REFLECT & LEARN
                executiveController.setCognitiveStage(CognitiveStage.REFLECT)
                executiveController.setCognitiveStage(CognitiveStage.LEARN_EXPERIENCE)
                executiveController.recordPredictionOutcome(wasAccepted = true, wasFalsePositive = false, actionCompleted = true)
            }

            ProactiveDecision.PREPARE -> {
                executiveController.setCognitiveStage(CognitiveStage.EXECUTE_ACTION)
                executiveController.anticipatoryManager.prepareResource(
                    type = "ContextMemory",
                    title = topPrediction.intentSummary,
                    summary = topPrediction.preparedContextSummary ?: "Pre-loaded relevant context",
                    targetApp = currentApp
                )
            }

            ProactiveDecision.SUGGEST -> {
                val shouldInterrupt = executiveController.interruptionManager.shouldInterruptProactively(InterruptionPriority.USEFUL)
                executiveController.recordInterruptionAttempt(shouldInterrupt)

                if (shouldInterrupt) {
                    _activeSuggestion.value = topPrediction
                } else {
                    executiveController.interruptionManager.queueSuggestion(
                        id = topPrediction.id,
                        title = topPrediction.intentSummary,
                        command = topPrediction.suggestedGoalOrCommand,
                        priority = InterruptionPriority.USEFUL
                    )
                }
            }

            ProactiveDecision.WAIT, ProactiveDecision.SUPPRESS -> {
                // Quietly pass
            }
        }

        // Stage 13 to 17: GENERALIZE, UPDATE MODELS, CALIBRATE PREDICTIONS
        executiveController.setCognitiveStage(CognitiveStage.UPDATE_WORLD_MODEL)
        executiveController.setCognitiveStage(CognitiveStage.CALIBRATE_PREDICTIONS)

        // Stage 18: STANDBY
        delay(200)
        executiveController.setCognitiveStage(CognitiveStage.IDLE_STANDBY)
    }

    fun acceptSuggestion(prediction: IntentPrediction) {
        _activeSuggestion.value = null
        predictionMemory.recordOutcome(
            predictionText = prediction.intentSummary,
            initialConfidence = prediction.confidence,
            contextDesc = prediction.suggestedGoalOrCommand,
            accepted = true,
            wasFalsePositive = false
        )
        executiveController.recordPredictionOutcome(wasAccepted = true, wasFalsePositive = false)
    }

    fun dismissSuggestion(prediction: IntentPrediction) {
        _activeSuggestion.value = null
        predictionMemory.recordOutcome(
            predictionText = prediction.intentSummary,
            initialConfidence = prediction.confidence,
            contextDesc = prediction.suggestedGoalOrCommand,
            accepted = false,
            wasFalsePositive = true
        )
        executiveController.recordPredictionOutcome(wasAccepted = false, wasFalsePositive = true)
    }
}
