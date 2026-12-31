package com.example.proactive.policy

import android.util.Log

/**
 * Common-Sense reasoning rules ensuring safe, practical, and rational agent behavior.
 */
class CommonSenseEngine {
    companion object {
        private const val TAG = "CommonSenseEngine"
    }

    fun isActionReasonable(
        actionType: String,
        targetDesc: String,
        isConfirmedByUser: Boolean
    ): Pair<Boolean, String> {
        val lowerAction = actionType.lowercase()
        val lowerTarget = targetDesc.lowercase()

        // 1. Message without recipient check
        if ((lowerAction.contains("message") || lowerAction.contains("email") || lowerAction.contains("send")) &&
            (lowerTarget.contains("unknown") || lowerTarget.isBlank())) {
            return false to "Cannot send message before recipient is clearly identified."
        }

        // 2. Destructive actions require user confirmation
        if ((lowerAction.contains("delete") || lowerAction.contains("remove") || lowerAction.contains("erase")) &&
            !isConfirmedByUser) {
            return false to "Destructive file or data deletion requires explicit user confirmation."
        }

        // 3. Financial actions strictly forbidden without explicit authorization
        if (lowerAction.contains("pay") || lowerAction.contains("buy") || lowerAction.contains("checkout") ||
            lowerAction.contains("purchase") || lowerAction.contains("order")) {
            if (!isConfirmedByUser) {
                return false to "Financial orders or payments strictly require explicit user confirmation."
            }
        }

        // 4. Infinite retry prevention
        if (lowerAction.contains("retry") && lowerTarget.contains("failed_5_times")) {
            return false to "Plan terminated after repeated failure; pausing to prevent infinite loop."
        }

        return true to "Action satisfies common-sense safety boundaries."
    }
}
