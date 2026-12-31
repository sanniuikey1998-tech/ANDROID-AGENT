package com.example.agi.core

import android.util.Log
import com.example.agi.model.IntrospectionReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Introspection & Self-Awareness Simulation Engine.
 * Answers functional self-reflective operational questions and produces
 * comprehensive structured introspection reports.
 */
class IntrospectionEngine(
    private val worldModelManager: WorldModelManager,
    private val selfModelManager: SelfModelManager
) {
    companion object {
        private const val TAG = "IntrospectionEngine"
    }

    private val _latestReport = MutableStateFlow(buildInitialReport())
    val latestReport: StateFlow<IntrospectionReport> = _latestReport.asStateFlow()

    private fun buildInitialReport(): IntrospectionReport {
        return IntrospectionReport(
            currentActivity = "Idle standby and perceptual monitoring",
            currentGoal = "Maintain cognitive readiness for user requests",
            completedSteps = listOf("Initialized World & Self Models", "Synchronized Local Neural Memory"),
            failedSteps = emptyList(),
            availableTools = listOf("AccessibilityNavigator", "ObsidianSync", "WebSearch", "VoiceEngine"),
            accessibleContexts = listOf("Screen UI Tree", "Obsidian Daily Vault", "Device Battery & Connectivity"),
            missingInformation = emptyList(),
            nextAction = "Wait for user voice prompt or proactive trigger",
            uncertaintySummary = "Nominal certainty (95%) on device state and local models",
            stateChangesDetected = "None in past 60 seconds",
            confidenceScore = 0.95f
        )
    }

    /**
     * Answers specific self-awareness queries from user or reasoning modules.
     */
    fun answerSelfQuery(queryKey: String): String {
        val self = selfModelManager.selfModel.value
        val world = worldModelManager.worldModel.value

        return when (queryKey.lowercase().trim()) {
            "what am i doing", "what am i doing?" ->
                "Currently executing: ${self.currentTask} in ${world.currentApp.activityName}."

            "what is my current goal", "what is my current goal?" ->
                "Current active goal: \"${self.currentGoal}\" (Status: ${world.task.status})."

            "what have i already completed", "what have i already completed?" ->
                if (world.task.activeSteps.isNotEmpty()) "Completed: ${world.task.activeSteps.take(2).joinToString(", ")}." else "No multi-step plans executed yet."

            "what failed", "what failed?" ->
                if (self.currentErrors.isNotEmpty()) "Recent failure points: ${self.currentErrors.joinToString("; ")}." else "No operational failures detected."

            "what tools do i have", "what tools do i have?" ->
                "Available tools: ${self.availableTools.joinToString(", ")}."

            "what can i currently access", "what can i currently access?" ->
                "Accessible surfaces: ${world.currentApp.packageName}, ${world.externalWorld.connectedServices.joinToString(", ")}, and granted Android permissions."

            "what information am i missing", "what information am i missing?" ->
                if (world.user.currentRequest.isNullOrBlank()) "Awaiting user command or target objective." else "All critical parameters for current task are resolved."

            "what should i do next", "what should i do next?" ->
                "Recommended next step: Continue monitoring cognitive loop and executing verified plans."

            "what am i uncertain about", "what am i uncertain about?" ->
                "Uncertainty: ${(100 - (self.overallConfidence * 100)).toInt()}% variance across external UI transitions."

            "what changed", "what changed?" ->
                "Observed changes: Active app is ${world.currentApp.packageName} with ${world.currentApp.visibleElementCount} interactive UI elements."

            else -> "Self-Model Status: Goal=\"${self.currentGoal}\", Task=\"${self.currentTask}\", Confidence=${(self.overallConfidence * 100).toInt()}%."
        }
    }

    fun generateIntrospectionReport(
        currentActivity: String,
        currentGoal: String,
        completedSteps: List<String>,
        failedSteps: List<String>,
        missingInfo: List<String>,
        nextAction: String,
        uncertainty: String
    ): IntrospectionReport {
        val self = selfModelManager.selfModel.value
        val world = worldModelManager.worldModel.value

        val report = IntrospectionReport(
            currentActivity = currentActivity,
            currentGoal = currentGoal,
            completedSteps = completedSteps,
            failedSteps = failedSteps,
            availableTools = self.availableTools,
            accessibleContexts = listOf(world.currentApp.packageName, world.device.networkType),
            missingInformation = missingInfo,
            nextAction = nextAction,
            uncertaintySummary = uncertainty,
            stateChangesDetected = "UI updated in ${world.currentApp.activityName}",
            confidenceScore = self.overallConfidence
        )

        _latestReport.value = report
        Log.i(TAG, "Generated Introspection Report: Activity=[$currentActivity] Next=[$nextAction] Conf=${report.confidenceScore}")
        return report
    }
}
