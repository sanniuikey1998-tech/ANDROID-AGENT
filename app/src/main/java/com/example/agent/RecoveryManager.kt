package com.example.agent

import com.example.accessibility.UIElementFinder
import com.example.data.model.ActionTarget
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState

class RecoveryManager {

    fun generateRecoveryAction(
        failedAction: AgentAction,
        screenState: ScreenState,
        attemptNumber: Int
    ): AgentAction? {
        if (attemptNumber > failedAction.retryCount) {
            return null
        }

        return when (failedAction.type) {
            ActionType.TAP -> {
                // Recovery 1: Try finding alternative element by partial text / description
                val search = failedAction.target?.text ?: failedAction.target?.contentDescription
                if (!search.isNullOrBlank()) {
                    val alternative = screenState.elements.firstOrNull {
                        it.isClickable && (it.text.contains(search, true) || it.contentDescription.contains(search, true))
                    }
                    if (alternative != null) {
                        return failedAction.copy(
                            id = "act_rec_${System.currentTimeMillis()}",
                            target = ActionTarget(
                                text = alternative.text.ifBlank { null },
                                contentDescription = alternative.contentDescription.ifBlank { null },
                                resourceId = alternative.resourceId.ifBlank { null },
                                x = alternative.bounds.centerX.toFloat(),
                                y = alternative.bounds.centerY.toFloat()
                            ),
                            reason = "Recovery: Tapping best alternative element '${alternative.displayLabel}'"
                        )
                    }
                }
                // Recovery 2: Scroll down to reveal target
                AgentAction(
                    id = "act_rec_scroll_${System.currentTimeMillis()}",
                    type = ActionType.SCROLL,
                    direction = "down",
                    durationMs = 400,
                    reason = "Recovery: Scrolling down to bring target into viewport"
                )
            }

            ActionType.TYPE -> {
                // First tap center of screen or editable field
                val editable = screenState.elements.firstOrNull { it.isEditable }
                if (editable != null) {
                    failedAction.copy(
                        id = "act_rec_type_${System.currentTimeMillis()}",
                        target = ActionTarget(
                            resourceId = editable.resourceId,
                            x = editable.bounds.centerX.toFloat(),
                            y = editable.bounds.centerY.toFloat()
                        ),
                        reason = "Recovery: Targeting first active editable field"
                    )
                } else {
                    null
                }
            }

            else -> null
        }
    }

    fun attemptRecovery(
        failedAction: AgentAction,
        attemptNumber: Int,
        screenState: ScreenState = ScreenState()
    ): AgentAction? {
        return generateRecoveryAction(failedAction, screenState, attemptNumber)
    }
}
