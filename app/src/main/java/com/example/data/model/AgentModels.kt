package com.example.data.model

enum class AgentState {
    IDLE,
    LISTENING,
    THINKING,
    PLANNING,
    OBSERVING,
    EXECUTING,
    VERIFYING,
    RECOVERING,
    WAITING_FOR_USER,
    COMPLETED,
    FAILED,
    CANCELLED
}

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

enum class ActionType {
    TAP,
    LONG_PRESS,
    SWIPE,
    SCROLL,
    TYPE,
    COPY,
    PASTE,
    BACK,
    HOME,
    RECENTS,
    PRESS_ENTER,
    OPEN_APP,
    CLOSE_APP,
    SCREENSHOT,
    READ_SCREEN,
    WAIT,
    SELECT_TEXT,
    NOTIFY_USER,
    ASK_CONFIRMATION,
    STOP
}

data class ActionTarget(
    val text: String? = null,
    val contentDescription: String? = null,
    val resourceId: String? = null,
    val className: String? = null,
    val x: Float? = null,
    val y: Float? = null,
    val index: Int = 0
)

data class AgentAction(
    val id: String = "act_${System.currentTimeMillis()}",
    val type: ActionType,
    val target: ActionTarget? = null,
    val text: String? = null,
    val packageName: String? = null,
    val direction: String? = null, // "up", "down", "left", "right"
    val durationMs: Long = 300,
    val timeoutMs: Long = 4000,
    val retryCount: Int = 2,
    val confidence: Float = 0.9f,
    val riskLevel: RiskLevel = RiskLevel.LOW,
    val reason: String = "",
    val expectedOutcome: String = ""
)

data class ActionResult(
    val actionId: String = "act_${System.currentTimeMillis()}",
    val success: Boolean,
    val message: String,
    val durationMs: Long = 0,
    val updatedPackage: String? = null
)

data class UIElement(
    val id: String = "",
    val text: String = "",
    val contentDescription: String = "",
    val resourceId: String = "",
    val className: String = "",
    val packageName: String = "",
    val bounds: Bounds = Bounds(0, 0, 0, 0),
    val isClickable: Boolean = false,
    val isEditable: Boolean = false,
    val isScrollable: Boolean = false,
    val isFocused: Boolean = false,
    val isSelected: Boolean = false,
    val isEnabled: Boolean = true
) {
    val displayLabel: String
        get() = when {
            text.isNotBlank() -> text
            contentDescription.isNotBlank() -> contentDescription
            resourceId.isNotBlank() -> resourceId.substringAfterLast("/")
            else -> className.substringAfterLast(".")
        }
}

data class Bounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val centerX: Int get() = (left + right) / 2
    val centerY: Int get() = (top + bottom) / 2
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

data class ScreenState(
    val packageName: String = "",
    val activityName: String = "",
    val screenTitle: String = "",
    val elements: List<UIElement> = emptyList(),
    val screenWidth: Int = 1080,
    val screenHeight: Int = 2400,
    val timestamp: Long = System.currentTimeMillis(),
    val screenshotBase64: String? = null
)

data class TaskStep(
    val id: String = "step_${System.currentTimeMillis()}",
    val description: String,
    val action: AgentAction,
    val status: StepStatus = StepStatus.PENDING,
    val result: String? = null,
    val retryAttempts: Int = 0
)

enum class StepStatus {
    PENDING,
    RUNNING,
    SUCCESS,
    FAILED,
    SKIPPED
}

data class AgentTask(
    val id: String = "task_${System.currentTimeMillis()}",
    val goal: String,
    val language: String = "en",
    val state: AgentState = AgentState.IDLE,
    val steps: List<TaskStep> = emptyList(),
    val currentStepIndex: Int = 0,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val completionSummary: String? = null
) {
    val progress: Int
        get() = if (steps.isEmpty()) 0 else ((currentStepIndex.toFloat() / steps.size.coerceAtLeast(1).toFloat()) * 100).toInt()
}

