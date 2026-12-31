package com.example.agi.core

import android.util.Log
import com.example.agi.model.CognitiveLoopStageAGI
import com.example.agi.model.ComputationalEmotionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WorkspaceMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sourceModule: String, // "Perception", "SelfModel", "GoalManager", "Metacognition", "Planner"
    val content: String,
    val priorityWeight: Float = 0.5f,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Global Workspace Architecture.
 * Acts as the central informational broadcast blackboard unifying Perception,
 * Memory, Self Model, Goals, Knowledge, Reasoning, Planning, Action, and Metacognition.
 */
class GlobalWorkspace {
    companion object {
        private const val TAG = "GlobalWorkspace"
    }

    private val _currentStage = MutableStateFlow(CognitiveLoopStageAGI.WAIT_NEXT_EVENT)
    val currentStage: StateFlow<CognitiveLoopStageAGI> = _currentStage.asStateFlow()

    private val _emotionState = MutableStateFlow(ComputationalEmotionState.CALM)
    val emotionState: StateFlow<ComputationalEmotionState> = _emotionState.asStateFlow()

    private val _workspaceBroadcasts = MutableStateFlow<List<WorkspaceMessage>>(emptyList())
    val workspaceBroadcasts: StateFlow<List<WorkspaceMessage>> = _workspaceBroadcasts.asStateFlow()

    private val _activeThoughtFocus = MutableStateFlow("System standby — all cognitive modules synchronized.")
    val activeThoughtFocus: StateFlow<String> = _activeThoughtFocus.asStateFlow()

    fun transitionStage(stage: CognitiveLoopStageAGI, focusSummary: String? = null) {
        _currentStage.value = stage
        if (focusSummary != null) {
            _activeThoughtFocus.value = focusSummary
        }
        Log.d(TAG, "Global Workspace Stage -> [${stage.stageIndex}] ${stage.label}: ${focusSummary ?: stage.description}")
    }

    fun setEmotionState(state: ComputationalEmotionState) {
        _emotionState.value = state
        Log.d(TAG, "Computational Interaction State -> ${state.displayName} (${state.description})")
    }

    fun broadcast(sourceModule: String, message: String, priority: Float = 0.5f) {
        val entry = WorkspaceMessage(sourceModule = sourceModule, content = message, priorityWeight = priority)
        _workspaceBroadcasts.value = (listOf(entry) + _workspaceBroadcasts.value).take(20)
        Log.i(TAG, "[$sourceModule] BROADCAST: $message")
    }

    fun clearHistory() {
        _workspaceBroadcasts.value = emptyList()
    }
}
