package com.example.agent

import com.example.data.model.ActionResult
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState

data class VerificationResult(
    val success: Boolean,
    val message: String
)

class VerificationEngine {

    fun verify(action: AgentAction, result: ActionResult, newScreen: ScreenState): Boolean {
        return verify(action, result, ScreenState(), newScreen).success
    }

    fun verify(
        action: AgentAction,
        result: ActionResult,
        oldScreen: ScreenState,
        newScreen: ScreenState
    ): VerificationResult {
        if (!result.success) return VerificationResult(false, result.message)

        val verified = when (action.type) {
            com.example.data.model.ActionType.OPEN_APP -> {
                val targetPkg = action.packageName
                if (targetPkg != null) {
                    newScreen.packageName.contains(targetPkg, ignoreCase = true) ||
                    newScreen.elements.any { it.packageName.contains(targetPkg, ignoreCase = true) }
                } else {
                    true
                }
            }
            com.example.data.model.ActionType.TYPE -> {
                val typed = action.text
                if (!typed.isNullOrBlank()) {
                    newScreen.elements.any { it.text.contains(typed, ignoreCase = true) }
                } else {
                    true
                }
            }
            else -> true
        }

        return if (verified) {
            VerificationResult(true, "Action verified on screen")
        } else {
            VerificationResult(false, "Screen state did not reflect expected change")
        }
    }
}
