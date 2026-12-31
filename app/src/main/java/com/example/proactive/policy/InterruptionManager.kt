package com.example.proactive.policy

import android.util.Log
import com.example.proactive.model.AttentionState
import com.example.proactive.model.InterruptionPriority
import com.example.proactive.world.UserAttentionModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QueuedProactiveSuggestion(
    val id: String,
    val title: String,
    val actionCommand: String,
    val priority: InterruptionPriority,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Intelligent Interruption Controller that queues non-urgent suggestions when user is focused,
 * and delivers timely alerts when appropriate.
 */
class InterruptionManager(
    private val attentionModel: UserAttentionModel
) {
    companion object {
        private const val TAG = "InterruptionManager"
    }

    private val _queuedSuggestions = MutableStateFlow<List<QueuedProactiveSuggestion>>(emptyList())
    val queuedSuggestions: StateFlow<List<QueuedProactiveSuggestion>> = _queuedSuggestions.asStateFlow()

    fun shouldInterruptProactively(priority: InterruptionPriority): Boolean {
        val attention = attentionModel.attentionState.value
        val allowed = attentionModel.isInterruptionPermitted(priority.weight)

        Log.d(TAG, "Interruption check: Priority=$priority, Attention=$attention -> Allowed=$allowed")
        return allowed
    }

    fun queueSuggestion(id: String, title: String, command: String, priority: InterruptionPriority) {
        val suggestion = QueuedProactiveSuggestion(id, title, command, priority)
        _queuedSuggestions.value = (_queuedSuggestions.value.filterNot { it.id == id } + suggestion).takeLast(10)
        Log.d(TAG, "Queued non-urgent suggestion: $title (Total queued: ${_queuedSuggestions.value.size})")
    }

    fun popNextSuggestion(): QueuedProactiveSuggestion? {
        val current = _queuedSuggestions.value
        if (current.isEmpty()) return null
        val next = current.maxByOrNull { it.priority.weight } ?: current.first()
        _queuedSuggestions.value = current.filterNot { it.id == next.id }
        return next
    }

    fun dismissSuggestion(id: String) {
        _queuedSuggestions.value = _queuedSuggestions.value.filterNot { it.id == id }
    }
}
