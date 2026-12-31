package com.example.agi.core

import android.util.Log
import com.example.agi.model.MetaCognitionTrace
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Evaluates metacognitive checks before and after critical actions.
 */
class MetaCognitionEngine {
    companion object {
        private const val TAG = "MetaCognitionEngine"
    }

    private val _metacognitionHistory = MutableStateFlow<List<MetaCognitionTrace>>(emptyList())
    val metacognitionHistory: StateFlow<List<MetaCognitionTrace>> = _metacognitionHistory.asStateFlow()

    /**
     * 8-Point Pre-Action Deliberation.
     */
    fun evaluatePreAction(
        actionName: String,
        goal: String,
        availableInfo: String,
        missingInfo: String,
        selectedTool: String,
        potentialRisks: List<String>,
        verificationStrategy: String,
        expectedOutcome: String
    ): MetaCognitionTrace {
        val isSafest = potentialRisks.none { it.contains("destructive", ignoreCase = true) || it.contains("financial", ignoreCase = true) }

        val trace = MetaCognitionTrace(
            actionName = actionName,
            goal = goal,
            availableInformation = availableInfo,
            missingInformation = missingInfo,
            selectedTool = selectedTool,
            potentialRisks = potentialRisks,
            verificationStrategy = verificationStrategy,
            isSafestPath = isSafest,
            expectedOutcome = expectedOutcome
        )

        _metacognitionHistory.value = (listOf(trace) + _metacognitionHistory.value).take(25)
        Log.d(TAG, "Pre-Action Metacognition evaluated for [$actionName]: Safest=$isSafest, Expected=[$expectedOutcome]")
        return trace
    }

    /**
     * 5-Point Post-Action Evaluation.
     */
    fun evaluatePostAction(
        traceId: String,
        didWork: Boolean,
        observedChange: String,
        wasResultCorrect: Boolean,
        strategyRevisionNeeded: Boolean,
        distillMemoryOrSkill: String? = null
    ): MetaCognitionTrace? {
        val currentList = _metacognitionHistory.value
        val existing = currentList.find { it.id == traceId } ?: return null

        val updated = existing.copy(
            didSucceed = didWork,
            observedStateChange = observedChange,
            wasResultAccurate = wasResultCorrect,
            strategyRevisionNeeded = strategyRevisionNeeded,
            distilledSkillOrMemory = distillMemoryOrSkill
        )

        _metacognitionHistory.value = currentList.map { if (it.id == traceId) updated else it }
        Log.i(TAG, "Post-Action Metacognition evaluated: Worked=$didWork, ResultCorrect=$wasResultCorrect, Skill=$distillMemoryOrSkill")
        return updated
    }
}
