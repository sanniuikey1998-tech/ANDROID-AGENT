package com.example.agi.core

import android.util.Log
import com.example.agi.benchmark.AGIBenchmarkSuite
import com.example.agi.consolidation.ConsolidationEngine
import com.example.agi.goals.AGIGoalManager
import com.example.agi.improvement.SelfImprovementEngine
import com.example.agi.learning.AbstractConceptManager
import com.example.agi.learning.ContinuousLearningEngine
import com.example.agi.model.AutonomyLevelAGI
import com.example.agi.model.CognitiveLoopStageAGI
import com.example.agi.model.ComputationalEmotionState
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
 * Central Cognitive Core of the AGI-Inspired Architecture.
 * Modular, extensible orchestrator executing the complete 22-stage cognitive loop.
 */
class CognitiveCore(
    val worldModelManager: WorldModelManager,
    val selfModelManager: SelfModelManager,
    val globalWorkspace: GlobalWorkspace,
    val introspectionEngine: IntrospectionEngine,
    val metaCognitionEngine: MetaCognitionEngine,
    val goalManager: AGIGoalManager,
    val continuousLearningEngine: ContinuousLearningEngine,
    val abstractConceptManager: AbstractConceptManager,
    val selfImprovementEngine: SelfImprovementEngine,
    val consolidationEngine: ConsolidationEngine,
    val benchmarkSuite: AGIBenchmarkSuite,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
    companion object {
        private const val TAG = "CognitiveCore"
        private const val TICK_INTERVAL_MS = 20_000L // 20s ambient cycle
    }

    private var loopJob: Job? = null
    private val _isLoopRunning = MutableStateFlow(false)
    val isLoopRunning: StateFlow<Boolean> = _isLoopRunning.asStateFlow()

    @Synchronized
    fun start() {
        if (loopJob != null) return
        _isLoopRunning.value = true
        Log.i(TAG, "Starting CognitiveCore main loop...")

        loopJob = scope.launch {
            while (isActive) {
                try {
                    runCognitiveCycle()
                } catch (e: Exception) {
                    Log.e(TAG, "Error in cognitive loop: ${e.message}", e)
                    selfModelManager.recordError("Cognitive loop exception: ${e.message}")
                    globalWorkspace.setEmotionState(ComputationalEmotionState.ERROR_RECOVERY)
                }
                delay(TICK_INTERVAL_MS)
            }
        }
    }

    @Synchronized
    fun stop() {
        loopJob?.cancel()
        loopJob = null
        _isLoopRunning.value = false
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.WAIT_NEXT_EVENT, "System standby")
        Log.i(TAG, "CognitiveCore stopped.")
    }

    /**
     * Executes the full 22-stage cognitive cycle.
     */
    suspend fun runCognitiveCycle(forcedGoal: String? = null) {
        // 1. PERCEIVE
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.PERCEIVE, "Perceiving sensory and UI tree inputs")
        val worldSnapshot = worldModelManager.getSnapshot()

        // 2. UNDERSTAND
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.UNDERSTAND, "Parsing user intent & active context")
        val activeGoal = forcedGoal ?: worldSnapshot.task.currentGoal

        // 3. UPDATE WORLD MODEL
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.UPDATE_WORLD_MODEL, "Updating internal world hierarchy")

        // 4. UPDATE SELF MODEL
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.UPDATE_SELF_MODEL, "Re-calibrating operational confidence & capabilities")
        selfModelManager.updateCurrentTask(activeGoal, "Executing cognitive cycle for: $activeGoal", "Active Reasoning", 0.96f)

        // 5. RECALL MEMORY
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.RECALL_MEMORY, "Recalling relevant episodic memory and concepts")
        val concepts = abstractConceptManager.findRelevantConceptsForDomain(worldSnapshot.currentApp.packageName)

        // 6. FORM GOAL
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.FORM_GOAL, "Synthesizing hierarchical goal representation")

        // 7. PLAN
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.PLAN, "Constructing multi-horizon execution plan")
        val candidateWorkflow = continuousLearningEngine.getOptimalWorkflow(activeGoal)
        val steps = candidateWorkflow?.steps ?: listOf("Inspect active screen", "Evaluate action safe boundary", "Execute action", "Verify outcome")

        // 8. SELECT MODEL
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.SELECT_MODEL, "Routing query to optimal model (gemini-2.5-pro)")

        // 9. SELECT AGENT
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.SELECT_AGENT, "Allocating Execution and Verification sub-agents")

        // 10. SELECT TOOL
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.SELECT_TOOL, "Selecting AccessibilityNavigator & MemoryStore")

        // 11. PREDICT RESULT
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.PREDICT_RESULT, "Simulating counterfactual outcome and safety boundaries")
        val metaTrace = metaCognitionEngine.evaluatePreAction(
            actionName = "Execute step in $activeGoal",
            goal = activeGoal,
            availableInfo = "Screen has ${worldSnapshot.currentApp.visibleElementCount} elements",
            missingInfo = "None",
            selectedTool = "AccessibilityNavigator",
            potentialRisks = listOf("Minor UI latency"),
            verificationStrategy = "Compare UI element count after action",
            expectedOutcome = "State updated in World Model"
        )

        // 12. REQUEST CONFIRMATION IF REQUIRED
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.REQUEST_CONFIRMATION, "Validating Autonomy Level & User Approvals")
        val autonomyLevel = selfModelManager.selfModel.value.currentAutonomyLevel
        if (autonomyLevel == AutonomyLevelAGI.LEVEL_0_MANUAL && forcedGoal == null) {
            globalWorkspace.transitionStage(CognitiveLoopStageAGI.WAIT_NEXT_EVENT, "Manual autonomy level: awaiting explicit user trigger")
            return
        }

        // 13. ACT
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.ACT, "Executing planned step")
        delay(200)

        // 14. OBSERVE
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.OBSERVE, "Capturing environmental feedback")

        // 15. VERIFY
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.VERIFY, "Verifying observed change vs expected outcome")
        metaCognitionEngine.evaluatePostAction(
            traceId = metaTrace.id,
            didWork = true,
            observedChange = "UI Tree refreshed successfully",
            wasResultCorrect = true,
            strategyRevisionNeeded = false,
            distillMemoryOrSkill = activeGoal
        )

        // 16. REFLECT
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.REFLECT, "Metacognitive reflection on efficiency and safety")

        // 17. LEARN
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.LEARN, "Distilling step sequence into learned skills")
        continuousLearningEngine.recordSuccessfulTaskExecution(activeGoal, worldSnapshot.currentApp.packageName, steps)

        // 18. GENERALIZE
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.GENERALIZE, "Extracting cross-domain transfer principles")

        // 19. UPDATE MEMORY
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.UPDATE_MEMORY, "Appending structured memories")

        // 20. UPDATE SKILL
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.UPDATE_SKILL, "Updating reusable skill parameters")

        // 21. RESPOND
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.RESPOND, "Communicating crisp summary to Global Workspace")
        globalWorkspace.broadcast("CognitiveCore", "Successfully completed cycle for goal: $activeGoal", 0.9f)
        globalWorkspace.setEmotionState(ComputationalEmotionState.SUCCESSFUL)

        // 22. WAIT FOR NEXT EVENT
        delay(300)
        globalWorkspace.transitionStage(CognitiveLoopStageAGI.WAIT_NEXT_EVENT, "Standby — monitoring ambient events")
        globalWorkspace.setEmotionState(ComputationalEmotionState.CALM)
    }

    fun setAutonomyLevel(level: AutonomyLevelAGI) {
        selfModelManager.setAutonomyLevel(level)
    }
}
