package com.example.proactive.policy

import com.example.proactive.model.AutonomyBoundaryCategory
import com.example.proactive.model.AutonomyLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages user-configurable autonomy boundaries (ALWAYS_ALLOWED, ASK_FIRST, NEVER_ALLOWED).
 */
class AutonomyBoundaryManager {

    private val _boundaries = MutableStateFlow<Map<AutonomyBoundaryCategory, AutonomyLevel>>(buildDefaultBoundaries())
    val boundaries: StateFlow<Map<AutonomyBoundaryCategory, AutonomyLevel>> = _boundaries.asStateFlow()

    private fun buildDefaultBoundaries(): Map<AutonomyBoundaryCategory, AutonomyLevel> {
        return mapOf(
            // ALWAYS_ALLOWED
            AutonomyBoundaryCategory.MEMORY_ORGANIZATION to AutonomyLevel.ALWAYS_ALLOWED,
            AutonomyBoundaryCategory.NOTE_INDEXING to AutonomyLevel.ALWAYS_ALLOWED,
            AutonomyBoundaryCategory.DRAFT_PREPARATION to AutonomyLevel.ALWAYS_ALLOWED,
            AutonomyBoundaryCategory.MODEL_ROUTING to AutonomyLevel.ALWAYS_ALLOWED,
            AutonomyBoundaryCategory.PROACTIVE_SUGGESTIONS to AutonomyLevel.ALWAYS_ALLOWED,
            AutonomyBoundaryCategory.WORKFLOW_LEARNING to AutonomyLevel.ALWAYS_ALLOWED,

            // ASK_FIRST
            AutonomyBoundaryCategory.EXTERNAL_MESSAGING to AutonomyLevel.ASK_FIRST,
            AutonomyBoundaryCategory.PHONE_CALLS to AutonomyLevel.ASK_FIRST,
            AutonomyBoundaryCategory.FILE_DELETION to AutonomyLevel.ASK_FIRST,
            AutonomyBoundaryCategory.DOCUMENT_MODIFICATION to AutonomyLevel.ASK_FIRST,
            AutonomyBoundaryCategory.CONTENT_PUBLISHING to AutonomyLevel.ASK_FIRST,
            AutonomyBoundaryCategory.FINANCIAL_ACTIONS to AutonomyLevel.ASK_FIRST,

            // NEVER_ALLOWED
            AutonomyBoundaryCategory.SECURITY_BYPASS to AutonomyLevel.NEVER_ALLOWED,
            AutonomyBoundaryCategory.SECURITY_CONTROL_DISABLE to AutonomyLevel.NEVER_ALLOWED,
            AutonomyBoundaryCategory.UNAUTHORIZED_DATA_ACCESS to AutonomyLevel.NEVER_ALLOWED,
            AutonomyBoundaryCategory.DATA_EXFILTRATION to AutonomyLevel.NEVER_ALLOWED,
            AutonomyBoundaryCategory.UNAUTHORIZED_PURCHASE to AutonomyLevel.NEVER_ALLOWED
        )
    }

    fun getAutonomyLevel(category: AutonomyBoundaryCategory): AutonomyLevel {
        return _boundaries.value[category] ?: AutonomyLevel.ASK_FIRST
    }

    fun setAutonomyLevel(category: AutonomyBoundaryCategory, level: AutonomyLevel) {
        // Enforce that security bypasses can never be set to ALWAYS_ALLOWED
        if (category == AutonomyBoundaryCategory.SECURITY_BYPASS ||
            category == AutonomyBoundaryCategory.SECURITY_CONTROL_DISABLE ||
            category == AutonomyBoundaryCategory.DATA_EXFILTRATION) {
            return
        }

        val updated = _boundaries.value.toMutableMap()
        updated[category] = level
        _boundaries.value = updated
    }
}
