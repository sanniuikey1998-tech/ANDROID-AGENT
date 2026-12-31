package com.example.proactive.prediction

import android.util.Log
import com.example.proactive.model.RoutineDefinition
import com.example.proactive.model.RoutineStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Discovers repeated sequences from user interactions and constructs structured Routines.
 */
class RoutineDiscoveryEngine {
    companion object {
        private const val TAG = "RoutineDiscoveryEngine"
    }

    private val _routines = MutableStateFlow<List<RoutineDefinition>>(buildInitialRoutines())
    val routines: StateFlow<List<RoutineDefinition>> = _routines.asStateFlow()

    private fun buildInitialRoutines(): List<RoutineDefinition> {
        return listOf(
            RoutineDefinition(
                id = "routine_morning_brief",
                name = "Morning Launch Routine",
                description = "Prepares active project summary, memory links, and daily goals",
                triggerPattern = "Morning / First App Open",
                steps = listOf(
                    RoutineStep(1, "Check Goals", null, "Recall pending milestones from Knowledge Graph"),
                    RoutineStep(2, "Index Notes", "Obsidian", "Verify markdown notes synchronization"),
                    RoutineStep(3, "Prepare Workspace", "Assistant OS", "Generate morning summary card")
                ),
                isEnabled = true,
                runCount = 5
            ),
            RoutineDefinition(
                id = "routine_research_pack",
                name = "Deep Research Prep",
                description = "Opens browser, fetches related Obsidian references, and readies speech summaries",
                triggerPattern = "When opening Research project or Chrome",
                steps = listOf(
                    RoutineStep(1, "Retrieve Memory", null, "Load recent research context from Neural Memory"),
                    RoutineStep(2, "Open Browser", "Chrome", "Launch web workspace"),
                    RoutineStep(3, "Draft Notes", "Obsidian", "Prepare topic outline")
                ),
                isEnabled = true,
                runCount = 11
            )
        )
    }

    fun addDiscoveredRoutine(name: String, description: String, trigger: String, steps: List<RoutineStep>) {
        val newRoutine = RoutineDefinition(
            name = name,
            description = description,
            triggerPattern = trigger,
            steps = steps,
            isEnabled = true,
            runCount = 1,
            lastRun = System.currentTimeMillis()
        )
        _routines.value = _routines.value + newRoutine
        Log.i(TAG, "Discovered and added new routine: $name")
    }

    fun toggleRoutine(id: String, enabled: Boolean) {
        _routines.value = _routines.value.map {
            if (it.id == id) it.copy(isEnabled = enabled) else it
        }
    }
}
