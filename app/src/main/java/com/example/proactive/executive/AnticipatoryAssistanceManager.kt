package com.example.proactive.executive

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PreparedContextResource(
    val id: String,
    val resourceType: String, // "Memory", "Document", "Tool", "Model"
    val title: String,
    val summary: String,
    val targetApp: String? = null,
    val isReady: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Anticipates user needs by pre-loading memory, documents, models, and tools
 * in a completely reversible, non-disruptive background state.
 */
class AnticipatoryAssistanceManager {
    companion object {
        private const val TAG = "AnticipatoryAssistance"
    }

    private val _preparedResources = MutableStateFlow<List<PreparedContextResource>>(emptyList())
    val preparedResources: StateFlow<List<PreparedContextResource>> = _preparedResources.asStateFlow()

    fun prepareResource(type: String, title: String, summary: String, targetApp: String? = null) {
        val resource = PreparedContextResource(
            id = "prep_${System.currentTimeMillis()}",
            resourceType = type,
            title = title,
            summary = summary,
            targetApp = targetApp
        )

        _preparedResources.value = (listOf(resource) + _preparedResources.value).take(6)
        Log.i(TAG, "Reversibly prepared resource: $title ($type)")
    }

    fun clearExpiredResources() {
        val now = System.currentTimeMillis()
        _preparedResources.value = _preparedResources.value.filter { now - it.timestamp < 10 * 60 * 1000L }
    }
}
