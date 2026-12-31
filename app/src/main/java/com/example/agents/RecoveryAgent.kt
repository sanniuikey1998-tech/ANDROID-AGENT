package com.example.agents

import android.util.Log
import com.example.data.model.ActionTarget
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState

enum class FailureCategory {
    ELEMENT_NOT_FOUND,
    APP_NOT_OPENED,
    KEYBOARD_NOT_VISIBLE,
    NETWORK_TIMEOUT,
    UNEXPECTED_SCREEN_STATE,
    UNKNOWN
}

data class RecoveryAttempt(
    val attemptNumber: Int,
    val failureCategory: FailureCategory,
    val recoveryAction: AgentAction,
    val backoffDelayMs: Long,
    val strategyDescription: String
)

class RecoveryAgent {

    companion object {
        private const val TAG = "RecoveryAgent"
        const val MAX_RETRIES = 3
    }

    fun classifyFailure(failedAction: AgentAction, currentScreen: ScreenState): FailureCategory {
        return when (failedAction.type) {
            ActionType.OPEN_APP -> {
                if (currentScreen.packageName != failedAction.packageName) {
                    FailureCategory.APP_NOT_OPENED
                } else {
                    FailureCategory.UNEXPECTED_SCREEN_STATE
                }
            }
            ActionType.TAP, ActionType.LONG_PRESS, ActionType.TYPE -> {
                val targetText = failedAction.target?.text ?: failedAction.target?.contentDescription
                if (targetText != null && currentScreen.elements.none {
                        it.text.contains(targetText, ignoreCase = true) ||
                        it.contentDescription.contains(targetText, ignoreCase = true)
                    }) {
                    FailureCategory.ELEMENT_NOT_FOUND
                } else {
                    FailureCategory.UNEXPECTED_SCREEN_STATE
                }
            }
            else -> FailureCategory.UNKNOWN
        }
    }

    fun generateRecovery(
        failedAction: AgentAction,
        currentScreen: ScreenState,
        attemptNumber: Int
    ): RecoveryAttempt? {
        if (attemptNumber > MAX_RETRIES) {
            Log.w(TAG, "Exceeded maximum retry attempts ($MAX_RETRIES) for action: ${failedAction.type}")
            return null
        }

        val category = classifyFailure(failedAction, currentScreen)
        val exponentialBackoff = (attemptNumber * 1000L).coerceAtMost(3000L)

        val (recoveryAction, strategy) = when (category) {
            FailureCategory.ELEMENT_NOT_FOUND -> {
                // If element not found, scroll down to bring it into view, or try partial match
                if (attemptNumber == 1) {
                    AgentAction(type = ActionType.SCROLL, direction = "down") to "Scroll down to reveal hidden target element"
                } else {
                    val target = failedAction.target
                    val partialMatch = currentScreen.elements.firstOrNull {
                        target?.text?.let { t -> it.text.contains(t.take(4), ignoreCase = true) } == true
                    }
                    if (partialMatch != null) {
                        AgentAction(
                            type = failedAction.type,
                            target = ActionTarget(text = partialMatch.text, resourceId = partialMatch.resourceId),
                            text = failedAction.text
                        ) to "Fallback to partially matched on-screen node: ${partialMatch.text}"
                    } else {
                        AgentAction(type = ActionType.WAIT) to "Wait for dynamic content to render"
                    }
                }
            }
            FailureCategory.APP_NOT_OPENED -> {
                // Re-launch with explicit home reset
                if (attemptNumber == 1) {
                    AgentAction(type = ActionType.HOME) to "Return to Home screen before relaunching app"
                } else {
                    failedAction to "Relaunch target package"
                }
            }
            FailureCategory.KEYBOARD_NOT_VISIBLE -> {
                // Click on target input field to re-focus keyboard
                val target = failedAction.target
                AgentAction(type = ActionType.TAP, target = target) to "Refocus input field to bring up software keyboard"
            }
            FailureCategory.UNEXPECTED_SCREEN_STATE, FailureCategory.NETWORK_TIMEOUT, FailureCategory.UNKNOWN -> {
                AgentAction(type = ActionType.WAIT) to "Pause and allow screen state to stabilize"
            }
        }

        return RecoveryAttempt(
            attemptNumber = attemptNumber,
            failureCategory = category,
            recoveryAction = recoveryAction,
            backoffDelayMs = exponentialBackoff,
            strategyDescription = strategy
        )
    }
}
