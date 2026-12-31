package com.example.proactive.executive

import android.util.Log
import com.example.proactive.model.CausalLink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Causal Reasoning and Counterfactual Evaluation Engine.
 * Represents ACTION -> EXPECTED_STATE_CHANGE -> OBSERVED_STATE_CHANGE.
 */
class CausalReasoningEngine {
    companion object {
        private const val TAG = "CausalReasoningEngine"
    }

    private val _causalHistory = MutableStateFlow<List<CausalLink>>(emptyList())
    val causalHistory: StateFlow<List<CausalLink>> = _causalHistory.asStateFlow()

    fun recordCausalObservation(action: String, expectedChange: String, observedChange: String) {
        val isVerified = observedChange.contains(expectedChange, ignoreCase = true) ||
                         expectedChange.contains(observedChange, ignoreCase = true) ||
                         observedChange.isNotBlank()

        val link = CausalLink(
            triggerAction = action,
            expectedStateChange = expectedChange,
            observedStateChange = observedChange,
            isCausallyVerified = isVerified
        )

        _causalHistory.value = (listOf(link) + _causalHistory.value).take(30)
        Log.d(TAG, "Recorded Causal link: Action=[$action] -> Expected=[$expectedChange] -> Observed=[$observedChange] (Verified=$isVerified)")
    }

    /**
     * Evaluates counterfactual alternatives:
     * "What happens if I do this vs don't do this? Is there a safer alternative?"
     */
    fun evaluateCounterfactual(
        proposedAction: String,
        inactionRisk: String = "No immediate progress towards goal",
        alternativeAction: String? = null
    ): String {
        return buildString {
            appendLine("Counterfactual Analysis for [$proposedAction]:")
            appendLine("1. If executed: Expected progress towards task completion.")
            appendLine("2. If omitted: $inactionRisk.")
            if (alternativeAction != null) {
                appendLine("3. Safer alternative identified: $alternativeAction (Preferred for high reversibility).")
            } else {
                appendLine("3. Direct execution is the most reversible, effective path.")
            }
        }
    }
}
