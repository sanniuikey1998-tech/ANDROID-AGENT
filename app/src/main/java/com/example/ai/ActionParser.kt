package com.example.ai

import com.example.data.model.ActionTarget
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.RiskLevel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object ActionParser {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(AgentStepDecision::class.java)

    fun parse(rawResponse: String): AgentStepDecision {
        return try {
            val cleaned = cleanJson(rawResponse)
            adapter.fromJson(cleaned) ?: fallbackHeuristic(rawResponse)
        } catch (e: Exception) {
            fallbackHeuristic(rawResponse)
        }
    }

    private fun cleanJson(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.substringAfter("```json")
        }
        if (text.startsWith("```")) {
            text = text.substringAfter("```")
        }
        if (text.endsWith("```")) {
            text = text.substringBeforeLast("```")
        }
        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        return if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            text.substring(firstBrace, lastBrace + 1).trim()
        } else {
            text.trim()
        }
    }

    fun toDomainAction(raw: RawActionPayload): AgentAction {
        val actionType = when (raw.type.lowercase().trim()) {
            "tap", "click" -> ActionType.TAP
            "long_press" -> ActionType.LONG_PRESS
            "swipe" -> ActionType.SWIPE
            "scroll" -> ActionType.SCROLL
            "type", "type_text", "enter_text" -> ActionType.TYPE
            "copy" -> ActionType.COPY
            "paste" -> ActionType.PASTE
            "back", "press_back" -> ActionType.BACK
            "home", "press_home" -> ActionType.HOME
            "recents" -> ActionType.RECENTS
            "press_enter", "enter" -> ActionType.PRESS_ENTER
            "open_app", "launch_app" -> ActionType.OPEN_APP
            "close_app" -> ActionType.CLOSE_APP
            "screenshot", "take_screenshot" -> ActionType.SCREENSHOT
            "read_screen" -> ActionType.READ_SCREEN
            "wait" -> ActionType.WAIT
            "stop", "stop_agent" -> ActionType.STOP
            else -> ActionType.TAP
        }

        val riskLevel = when (raw.riskLevel?.lowercase()?.trim()) {
            "high" -> RiskLevel.HIGH
            "medium" -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        return AgentAction(
            type = actionType,
            target = ActionTarget(
                text = raw.targetText,
                contentDescription = raw.targetDescription,
                resourceId = raw.targetResourceId
            ),
            text = raw.textToType,
            packageName = raw.packageName,
            direction = raw.direction ?: "down",
            durationMs = raw.durationMs ?: 300L,
            riskLevel = riskLevel,
            reason = raw.expectedOutcome?.ifEmpty { "Executing ${raw.type}" } ?: "Executing ${raw.type}",
            expectedOutcome = raw.expectedOutcome ?: ""
        )
    }

    private fun fallbackHeuristic(raw: String): AgentStepDecision {
        val lower = raw.lowercase()
        return when {
            lower.contains("complete") || lower.contains("done") -> {
                AgentStepDecision(
                    status = "complete",
                    reason = "Task inferred complete from text response",
                    speakToUser = "I have completed the task."
                )
            }
            lower.contains("youtube") -> {
                AgentStepDecision(
                    status = "continue",
                    reason = "Heuristic detected YouTube launch request",
                    actions = listOf(
                        RawActionPayload(
                            type = "open_app",
                            packageName = "com.google.android.youtube",
                            expectedOutcome = "YouTube opens"
                        )
                    )
                )
            }
            lower.contains("chrome") -> {
                AgentStepDecision(
                    status = "continue",
                    reason = "Heuristic detected Chrome launch request",
                    actions = listOf(
                        RawActionPayload(
                            type = "open_app",
                            packageName = "com.android.chrome",
                            expectedOutcome = "Chrome opens"
                        )
                    )
                )
            }
            else -> {
                AgentStepDecision(
                    status = "failed",
                    reason = "Could not parse structured action: ${raw.take(100)}",
                    speakToUser = "I encountered an issue understanding the screen action."
                )
            }
        }
    }
}
