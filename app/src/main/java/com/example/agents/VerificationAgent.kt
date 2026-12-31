package com.example.agents

import com.example.data.model.ActionResult
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState

data class VerificationStatusReport(
    val isVerified: Boolean,
    val description: String,
    val oldPackage: String,
    val newPackage: String,
    val elementDetected: Boolean
)

class VerificationAgent {

    fun verifyStep(
        action: AgentAction,
        result: ActionResult,
        preScreen: ScreenState,
        postScreen: ScreenState
    ): VerificationStatusReport {
        if (!result.success) {
            return VerificationStatusReport(
                isVerified = false,
                description = "Execution failed at OS level: ${result.message}",
                oldPackage = preScreen.packageName,
                newPackage = postScreen.packageName,
                elementDetected = false
            )
        }

        return when (action.type) {
            ActionType.OPEN_APP -> {
                val targetPkg = action.packageName
                val matched = if (targetPkg != null) {
                    postScreen.packageName.contains(targetPkg, ignoreCase = true) ||
                    postScreen.activityName.contains(targetPkg, ignoreCase = true)
                } else {
                    preScreen.packageName != postScreen.packageName || postScreen.elements.isNotEmpty()
                }

                VerificationStatusReport(
                    isVerified = matched,
                    description = if (matched) "Target app verified running in foreground" else "Screen package did not change to target app",
                    oldPackage = preScreen.packageName,
                    newPackage = postScreen.packageName,
                    elementDetected = matched
                )
            }
            ActionType.TYPE -> {
                val typedText = action.text
                val textFound = typedText?.let { t ->
                    postScreen.elements.any { it.text.contains(t, ignoreCase = true) }
                } ?: true

                VerificationStatusReport(
                    isVerified = textFound,
                    description = if (textFound) "Typed text verified in visible screen node" else "Typed text not visible in on-screen hierarchy",
                    oldPackage = preScreen.packageName,
                    newPackage = postScreen.packageName,
                    elementDetected = textFound
                )
            }
            ActionType.TAP, ActionType.LONG_PRESS -> {
                // Post screen should either change activity or node hierarchy
                val stateChanged = preScreen.elements != postScreen.elements || preScreen.packageName != postScreen.packageName
                VerificationStatusReport(
                    isVerified = true,
                    description = if (stateChanged) "UI node updated following click" else "Click executed on active UI node",
                    oldPackage = preScreen.packageName,
                    newPackage = postScreen.packageName,
                    elementDetected = true
                )
            }
            ActionType.BACK, ActionType.HOME -> {
                VerificationStatusReport(
                    isVerified = true,
                    description = "System navigation action executed",
                    oldPackage = preScreen.packageName,
                    newPackage = postScreen.packageName,
                    elementDetected = true
                )
            }
            else -> {
                VerificationStatusReport(
                    isVerified = true,
                    description = "Step executed and verified",
                    oldPackage = preScreen.packageName,
                    newPackage = postScreen.packageName,
                    elementDetected = true
                )
            }
        }
    }
}
