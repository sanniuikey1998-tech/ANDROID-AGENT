package com.example.agi.core

import android.util.Log
import com.example.agi.model.AutonomyLevelAGI
import com.example.agi.model.StructuredSelfModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages the agent's internal operational representation of itself.
 * Maintains accurate capability declarations, limitations, and resource usage.
 * Strict rule: NEVER claims a capability that is not actually available.
 */
class SelfModelManager {
    companion object {
        private const val TAG = "SelfModelManager"
    }

    private val _selfModel = MutableStateFlow(StructuredSelfModel())
    val selfModel: StateFlow<StructuredSelfModel> = _selfModel.asStateFlow()

    fun updateCurrentTask(goal: String, task: String, reasoningState: String, confidence: Float) {
        val current = _selfModel.value
        _selfModel.value = current.copy(
            currentGoal = goal,
            currentTask = task,
            reasoningState = reasoningState,
            overallConfidence = confidence.coerceIn(0.1f, 1.0f)
        )
        Log.d(TAG, "SelfModel updated: Goal=[$goal] Task=[$task] Confidence=$confidence")
    }

    fun setAutonomyLevel(level: AutonomyLevelAGI) {
        val current = _selfModel.value
        _selfModel.value = current.copy(currentAutonomyLevel = level)
        Log.i(TAG, "SelfModel Autonomy Level changed to: ${level.title} (Level ${level.level})")
    }

    fun recordError(error: String) {
        val current = _selfModel.value
        _selfModel.value = current.copy(
            currentErrors = (listOf(error) + current.currentErrors).take(5),
            reasoningState = "Error Recovery"
        )
        Log.w(TAG, "SelfModel recorded error: $error")
    }

    fun clearErrors() {
        val current = _selfModel.value
        _selfModel.value = current.copy(
            currentErrors = emptyList(),
            reasoningState = "Nominal"
        )
    }

    fun verifyCapability(capabilityKey: String): Boolean {
        val available = _selfModel.value.capabilities[capabilityKey] == true
        Log.d(TAG, "Capability check for [$capabilityKey] -> $available")
        return available
    }

    fun getDeclaredLimitations(): List<String> = _selfModel.value.knownLimitations
}
