package com.example.proactive.world

import com.example.proactive.model.AttentionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

/**
 * Estimates user attention and focus level using privacy-preserving, non-invasive local signals.
 */
class UserAttentionModel {

    private val _attentionState = MutableStateFlow(AttentionState.AVAILABLE)
    val attentionState: StateFlow<AttentionState> = _attentionState.asStateFlow()

    private var lastUserInteractionTime = System.currentTimeMillis()
    private var isUserInProductiveApp = false
    private var isQuietHoursEnabled = false

    fun recordInteraction() {
        lastUserInteractionTime = System.currentTimeMillis()
        recomputeAttention()
    }

    fun setAppFocus(isProductive: Boolean) {
        isUserInProductiveApp = isProductive
        recomputeAttention()
    }

    fun setQuietHours(enabled: Boolean) {
        isQuietHoursEnabled = enabled
        recomputeAttention()
    }

    private fun recomputeAttention() {
        val now = System.currentTimeMillis()
        val idleDuration = now - lastUserInteractionTime

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isLateNight = hour in 23..24 || hour in 0..5

        val state = when {
            isQuietHoursEnabled || isLateNight -> AttentionState.QUIET_MODE
            idleDuration > 15 * 60 * 1000L -> AttentionState.AWAY
            idleDuration > 3 * 60 * 1000L -> AttentionState.IDLE
            isUserInProductiveApp -> AttentionState.FOCUSED
            else -> AttentionState.AVAILABLE
        }

        _attentionState.value = state
    }

    fun isInterruptionPermitted(priorityWeight: Int): Boolean {
        return when (_attentionState.value) {
            AttentionState.QUIET_MODE -> priorityWeight >= 5 // URGENT only
            AttentionState.FOCUSED -> priorityWeight >= 4 // IMPORTANT & URGENT only
            AttentionState.BUSY -> priorityWeight >= 3
            AttentionState.AVAILABLE -> priorityWeight >= 2
            AttentionState.IDLE -> priorityWeight >= 2
            AttentionState.AWAY -> false
        }
    }
}
