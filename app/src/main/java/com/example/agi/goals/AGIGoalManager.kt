package com.example.agi.goals

import android.util.Log
import com.example.agi.model.AGIGoal
import com.example.agi.model.AGIGoalType
import com.example.agi.model.GoalPriority
import com.example.agi.model.GoalSafetyLevel
import com.example.agi.model.GoalStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Robust Goal Manager supporting hierarchical user goals, sub-goals,
 * long-term objectives, and explicit background learning goals.
 */
class AGIGoalManager {
    companion object {
        private const val TAG = "AGIGoalManager"
    }

    private val _goals = MutableStateFlow<List<AGIGoal>>(buildInitialGoals())
    val goals: StateFlow<List<AGIGoal>> = _goals.asStateFlow()

    private fun buildInitialGoals(): List<AGIGoal> {
        return listOf(
            AGIGoal(
                id = "goal_obsidian_sync",
                title = "Maintain Obsidian Daily Vault Synchronization",
                goalType = AGIGoalType.LONG_TERM_GOAL,
                priority = GoalPriority.HIGH,
                successCriteria = "All voice notes and agent reflection logs successfully appended to Markdown files",
                safetyLevel = GoalSafetyLevel.STANDARD_SAFE,
                status = GoalStatus.ACTIVE,
                subGoals = listOf("Check vault path", "Read daily note", "Append new insights"),
                progressPercent = 85
            ),
            AGIGoal(
                id = "goal_research_agi",
                title = "General-Purpose Cognitive Architecture Optimization",
                goalType = AGIGoalType.BACKGROUND_LEARNING_GOAL,
                priority = GoalPriority.MEDIUM,
                successCriteria = "Evaluate cross-domain transfer learning benchmarks and minimize latency",
                safetyLevel = GoalSafetyLevel.READ_ONLY,
                status = GoalStatus.ACTIVE,
                subGoals = listOf("Benchmark reasoning modules", "Prune redundant episodic traces"),
                progressPercent = 70
            )
        )
    }

    fun addUserGoal(
        title: String,
        priority: GoalPriority = GoalPriority.HIGH,
        successCriteria: String,
        subGoals: List<String> = emptyList()
    ): AGIGoal {
        val goal = AGIGoal(
            title = title,
            goalType = AGIGoalType.USER_GOAL,
            priority = priority,
            successCriteria = successCriteria,
            safetyLevel = GoalSafetyLevel.STANDARD_SAFE,
            subGoals = subGoals,
            progressPercent = 0
        )
        _goals.value = listOf(goal) + _goals.value
        Log.i(TAG, "Created user goal: $title ($priority)")
        return goal
    }

    fun updateGoalProgress(goalId: String, progress: Int, status: GoalStatus = GoalStatus.ACTIVE) {
        _goals.value = _goals.value.map {
            if (it.id == goalId) it.copy(progressPercent = progress.coerceIn(0, 100), status = status) else it
        }
        Log.d(TAG, "Updated goal progress: $goalId -> $progress% ($status)")
    }

    fun removeGoal(goalId: String) {
        _goals.value = _goals.value.filterNot { it.id == goalId }
    }
}
