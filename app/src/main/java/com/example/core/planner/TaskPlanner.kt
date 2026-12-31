package com.example.core.planner

import com.example.data.model.ActionTarget
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import java.util.Locale
import java.util.UUID

data class PlannedStep(
    val id: String = UUID.randomUUID().toString().take(8),
    val actionType: ActionType,
    val description: String,
    val targetText: String? = null,
    val targetPackage: String? = null,
    val inputParam: String? = null,
    val expectedOutcome: String? = null,
    val isCritical: Boolean = true
)

data class TaskPlan(
    val goal: String,
    val domain: String,
    val steps: List<PlannedStep>,
    val estimatedDurationMs: Long = 5000L,
    val requiresConfirmation: Boolean = false,
    val reasoning: String = "Structured execution plan synthesized for goal"
)

class TaskPlanner {

    fun planGoal(goal: String, currentAppPackage: String? = null): TaskPlan {
        val trimmed = goal.trim()
        val lower = trimmed.lowercase(Locale.ROOT)

        val steps = mutableListOf<PlannedStep>()
        var domain = "general"
        var requiresConfirmation = false

        // 1. Multi-Step Research & Search Workflows (e.g. "Chrome kholo, Bitcoin ka price search karo")
        if (lower.contains("chrome") && (lower.contains("search") || lower.contains("price") || lower.contains("dhoondo") || lower.contains("batao"))) {
            domain = "web_research"
            val query = extractSearchQuery(trimmed)
            steps.add(
                PlannedStep(
                    actionType = ActionType.OPEN_APP,
                    description = "Open Google Chrome browser",
                    targetPackage = "com.android.chrome",
                    targetText = "Chrome",
                    expectedOutcome = "Chrome browser visible on foreground"
                )
            )
            steps.add(
                PlannedStep(
                    actionType = ActionType.TYPE,
                    description = "Search query: $query",
                    targetText = "Search or type URL",
                    inputParam = query,
                    expectedOutcome = "Search results loaded for $query"
                )
            )
            steps.add(
                PlannedStep(
                    actionType = ActionType.READ_SCREEN,
                    description = "Read visible search result information",
                    expectedOutcome = "Search result extracted and verified"
                )
            )
        }
        // 2. Autonomous Learning / Skill Acquisition
        else if (lower.startsWith("learn ") || lower.contains("seekho") || lower.contains("skill banao")) {
            domain = "autonomous_learning"
            steps.add(
                PlannedStep(
                    actionType = ActionType.READ_SCREEN,
                    description = "Extract topic knowledge and sources: $trimmed",
                    inputParam = trimmed,
                    expectedOutcome = "Structured knowledge extracted and validated"
                )
            )
            steps.add(
                PlannedStep(
                    actionType = ActionType.READ_SCREEN,
                    description = "Synthesize executable procedural skill",
                    inputParam = trimmed,
                    expectedOutcome = "Skill registered and verified in neural memory"
                )
            )
        }
        // 3. YouTube / Media Playback Workflows
        else if (lower.contains("youtube") && (lower.contains("play") || lower.contains("chalao") || lower.contains("search"))) {
            domain = "media_automation"
            val query = extractMediaSearchQuery(trimmed)
            steps.add(
                PlannedStep(
                    actionType = ActionType.OPEN_APP,
                    description = "Open YouTube",
                    targetPackage = "com.google.android.youtube",
                    targetText = "YouTube",
                    expectedOutcome = "YouTube application opened"
                )
            )
            if (query.isNotBlank()) {
                steps.add(
                    PlannedStep(
                        actionType = ActionType.TAP,
                        description = "Tap Search button",
                        targetText = "Search",
                        expectedOutcome = "Search input opened"
                    )
                )
                steps.add(
                    PlannedStep(
                        actionType = ActionType.TYPE,
                        description = "Type search term: $query",
                        inputParam = query,
                        expectedOutcome = "Video results displayed for $query"
                    )
                )
            }
        }
        // 4. App Launching (e.g. "WhatsApp kholo", "Settings open karo")
        else if (lower.contains("open ") || lower.contains("kholo") || lower.contains("launch ")) {
            domain = "app_navigation"
            val appName = extractAppName(trimmed)
            steps.add(
                PlannedStep(
                    actionType = ActionType.OPEN_APP,
                    description = "Launch $appName application",
                    targetText = appName,
                    expectedOutcome = "$appName application running in foreground"
                )
            )
        }
        // 5. System Navigation (Back / Home / Recents)
        else if (lower.contains("go home") || lower.contains("home screen") || lower.contains("home jao")) {
            domain = "system_navigation"
            steps.add(
                PlannedStep(
                    actionType = ActionType.HOME,
                    description = "Navigate to Android Home screen",
                    expectedOutcome = "Home screen displayed"
                )
            )
        }
        else if (lower.contains("go back") || lower.contains("peeche") || lower.contains("back karo")) {
            domain = "system_navigation"
            steps.add(
                PlannedStep(
                    actionType = ActionType.BACK,
                    description = "Trigger system Back navigation",
                    expectedOutcome = "Previous screen displayed"
                )
            )
        }
        // 6. Generic or Information Task
        else {
            domain = "conversational_ai"
            steps.add(
                PlannedStep(
                    actionType = ActionType.READ_SCREEN,
                    description = "Evaluate goal with reasoning & memory",
                    inputParam = trimmed,
                    expectedOutcome = "Goal resolved with natural conversational response"
                )
            )
        }

        if (domain == "financial" || lower.contains("transfer") || lower.contains("delete all") || lower.contains("payment")) {
            requiresConfirmation = true
        }

        return TaskPlan(
            goal = trimmed,
            domain = domain,
            steps = steps,
            estimatedDurationMs = (steps.size * 2000L).coerceAtLeast(3000L),
            requiresConfirmation = requiresConfirmation
        )
    }

    fun toDomainActions(plan: TaskPlan): List<AgentAction> {
        return plan.steps.map { step ->
            when (step.actionType) {
                ActionType.OPEN_APP -> AgentAction(
                    type = ActionType.OPEN_APP,
                    packageName = step.targetPackage,
                    target = step.targetText?.let { ActionTarget(text = it) }
                )
                ActionType.TYPE -> AgentAction(
                    type = ActionType.TYPE,
                    target = step.targetText?.let { ActionTarget(text = it) },
                    text = step.inputParam
                )
                ActionType.TAP -> AgentAction(
                    type = ActionType.TAP,
                    target = step.targetText?.let { ActionTarget(text = it) }
                )
                ActionType.BACK -> AgentAction(type = ActionType.BACK)
                ActionType.HOME -> AgentAction(type = ActionType.HOME)
                ActionType.RECENTS -> AgentAction(type = ActionType.RECENTS)
                ActionType.SCROLL -> AgentAction(type = ActionType.SCROLL, direction = "down")
                ActionType.READ_SCREEN -> AgentAction(type = ActionType.READ_SCREEN)
                else -> AgentAction(
                    type = step.actionType,
                    target = step.targetText?.let { ActionTarget(text = it) },
                    text = step.inputParam
                )
            }
        }
    }

    private fun extractSearchQuery(text: String): String {
        val lower = text.lowercase(Locale.ROOT)
        return when {
            lower.contains("search ") -> {
                val idx = lower.indexOf("search ")
                val sub = text.substring(idx + 7)
                sub.substringBefore(" aur").substringBefore(" and").trim()
            }
            lower.contains("ka price") -> {
                val pIdx = lower.indexOf("ka price")
                val sub = text.substring(0, pIdx)
                val kholoIdx = sub.indexOf("kholo,")
                val cleaned = if (kholoIdx != -1) sub.substring(kholoIdx + 6) else sub
                val commaIdx = cleaned.indexOf(",")
                val finalSub = if (commaIdx != -1) cleaned.substring(commaIdx + 1) else cleaned
                finalSub.trim() + " price"
            }
            lower.contains("dhoondo") -> {
                val dIdx = lower.indexOf("dhoondo")
                val sub = text.substring(0, dIdx)
                val chromeIdx = sub.indexOf("chrome")
                val cleaned = if (chromeIdx != -1) sub.substring(chromeIdx + 6) else sub
                val commaIdx = cleaned.indexOf(",")
                val finalSub = if (commaIdx != -1) cleaned.substring(commaIdx + 1) else cleaned
                finalSub.trim()
            }
            else -> text.replace(Regex("Chrome kholo", RegexOption.IGNORE_CASE), "").trim()
        }
    }

    private fun extractMediaSearchQuery(text: String): String {
        val lower = text.lowercase(Locale.ROOT)
        return when {
            lower.contains("play ") -> {
                val idx = lower.indexOf("play ")
                text.substring(idx + 5).trim()
            }
            lower.contains("search ") -> {
                val idx = lower.indexOf("search ")
                text.substring(idx + 7).trim()
            }
            lower.contains("chalao") -> {
                val idx = lower.indexOf("chalao")
                val sub = text.substring(0, idx)
                sub.replace(Regex("YouTube", RegexOption.IGNORE_CASE), "").trim()
            }
            else -> ""
        }
    }

    private fun extractAppName(text: String): String {
        val lower = text.lowercase(Locale.ROOT)
        return when {
            lower.contains("open ") -> {
                val idx = lower.indexOf("open ")
                text.substring(idx + 5).substringBefore(" ").trim()
            }
            lower.contains("kholo") -> {
                val idx = lower.indexOf("kholo")
                text.substring(0, idx).trim().split(" ").lastOrNull() ?: text
            }
            lower.contains("launch ") -> {
                val idx = lower.indexOf("launch ")
                text.substring(idx + 7).substringBefore(" ").trim()
            }
            else -> text
        }
    }
}
