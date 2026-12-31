package com.example.proactive.executive

import android.util.Log
import com.example.proactive.model.SimulationOutcome
import com.example.proactive.model.SimulationPlan

/**
 * Internal Mental Simulator. Runs prospective rollouts before executing complex actions:
 * CURRENT STATE -> PROPOSED ACTIONS -> EXPECTED STATES -> FAILURE CONDITIONS -> RECOVERY OPTIONS.
 */
class SimulationEngine {
    companion object {
        private const val TAG = "SimulationEngine"
    }

    fun simulatePlan(
        currentScreen: String,
        candidateActions: List<String>,
        targetGoal: String
    ): SimulationOutcome {
        val planId = "sim_${System.currentTimeMillis()}"
        val failureModes = mutableListOf<String>()

        if (currentScreen.isBlank()) {
            failureModes.add("Screen context ambiguous or accessibility tree empty")
        }

        val hasDestructiveAction = candidateActions.any {
            it.contains("delete", ignoreCase = true) || it.contains("pay", ignoreCase = true)
        }

        if (hasDestructiveAction) {
            failureModes.add("Contains high-impact irreversible step requiring authorization")
        }

        val plan = SimulationPlan(
            planId = planId,
            candidateActions = candidateActions,
            expectedOutcome = "Successfully navigate and fulfill goal: $targetGoal",
            potentialFailureModes = failureModes,
            recoveryStrategy = "Fallback to dynamic UI discovery and local voice clarification",
            estimatedSafetyScore = if (hasDestructiveAction) 0.4f else 0.94f
        )

        Log.d(TAG, "Simulation finished for plan $planId: Safety=${plan.estimatedSafetyScore}, FailureModes=${failureModes.size}")

        return SimulationOutcome(
            planId = planId,
            isFeasible = plan.estimatedSafetyScore >= 0.7f,
            safestAlternative = if (hasDestructiveAction) "Request explicit user tap/confirmation first" else null,
            confidence = plan.estimatedSafetyScore
        )
    }
}
