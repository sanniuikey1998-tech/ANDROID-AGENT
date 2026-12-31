package com.example.proactive.prediction

import android.util.Log
import com.example.proactive.model.HabitPattern
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Tracks useful, non-sensitive operational habits and sequences.
 */
class HabitModel {
    companion object {
        private const val TAG = "HabitModel"
    }

    private val _habits = MutableStateFlow<List<HabitPattern>>(buildSeedHabits())
    val habits: StateFlow<List<HabitPattern>> = _habits.asStateFlow()

    private fun buildSeedHabits(): List<HabitPattern> {
        return listOf(
            HabitPattern(
                id = "habit_morning_workspace",
                patternName = "Morning Workspace Preparation",
                sequenceSteps = listOf("Check Weather", "Review Daily Goals", "Open Research Notes"),
                triggerContext = "Morning 09:00",
                occurrenceCount = 8,
                confidence = 0.88f,
                successRate = 0.95f
            ),
            HabitPattern(
                id = "habit_research_workflow",
                patternName = "Research & Obsidian Sync",
                sequenceSteps = listOf("Open Chrome", "Research Topic", "Extract Summary to Obsidian"),
                triggerContext = "Post Browser Activity",
                occurrenceCount = 12,
                confidence = 0.91f,
                successRate = 0.92f
            ),
            HabitPattern(
                id = "habit_video_learning",
                patternName = "Video Tutorial Deep Dive",
                sequenceSteps = listOf("Open YouTube", "Search Tutorial", "Summarize Key Concepts"),
                triggerContext = "Afternoon Study",
                occurrenceCount = 6,
                confidence = 0.82f,
                successRate = 0.88f
            )
        )
    }

    fun recordPatternOccurrence(patternName: String, steps: List<String>, contextDesc: String) {
        val currentList = _habits.value.toMutableList()
        val index = currentList.indexOfFirst { it.patternName.equals(patternName, ignoreCase = true) }

        if (index >= 0) {
            val existing = currentList[index]
            val newCount = existing.occurrenceCount + 1
            // Gradually calibrate confidence without reaching 1.0
            val newConfidence = (existing.confidence + 0.02f).coerceAtMost(0.96f)
            currentList[index] = existing.copy(
                occurrenceCount = newCount,
                confidence = newConfidence,
                lastOccurred = System.currentTimeMillis()
            )
        } else {
            val newHabit = HabitPattern(
                patternName = patternName,
                sequenceSteps = steps,
                triggerContext = contextDesc,
                occurrenceCount = 1,
                confidence = 0.70f,
                successRate = 0.85f
            )
            currentList.add(newHabit)
        }

        _habits.value = currentList
        Log.d(TAG, "Recorded habit occurrence for: $patternName")
    }

    fun findMatchingHabits(contextKeywords: List<String>): List<HabitPattern> {
        return _habits.value.filter { habit ->
            contextKeywords.any { kw ->
                habit.triggerContext.contains(kw, ignoreCase = true) ||
                habit.patternName.contains(kw, ignoreCase = true) ||
                habit.sequenceSteps.any { step -> step.contains(kw, ignoreCase = true) }
            }
        }.sortedByDescending { it.confidence }
    }
}
