package com.example.agents

import com.example.accessibility.AgentAccessibilityService
import com.example.data.model.ScreenState
import com.example.data.model.UIElement

class VisionAgent {

    fun captureCurrentScreen(): ScreenState {
        val service = AgentAccessibilityService.instance
        return service?.captureLiveScreenState() ?: ScreenState(
            packageName = "unknown",
            activityName = "unknown",
            elements = emptyList(),
            timestamp = System.currentTimeMillis()
        )
    }

    fun findElementByText(text: String, screenState: ScreenState = captureCurrentScreen()): UIElement? {
        return screenState.elements.firstOrNull {
            it.text.contains(text, ignoreCase = true) ||
            it.contentDescription.contains(text, ignoreCase = true)
        }
    }

    fun getScreenSummary(screenState: ScreenState = captureCurrentScreen()): String {
        if (screenState.elements.isEmpty()) return "App: ${screenState.packageName} (No interactive nodes visible)"
        val visibleLabels = screenState.elements
            .map { it.displayLabel }
            .filter { it.isNotBlank() }
            .take(15)
            .joinToString(", ")
        return "App: ${screenState.packageName} | Elements: [$visibleLabels]"
    }
}
