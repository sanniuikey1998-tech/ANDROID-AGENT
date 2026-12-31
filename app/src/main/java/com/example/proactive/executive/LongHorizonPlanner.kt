package com.example.proactive.executive

import android.util.Log
import com.example.proactive.model.LongHorizonGoal
import com.example.proactive.model.Milestone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Long-Horizon Planning across minutes, hours, days, and weeks.
 * Breaks high-level goals into Projects -> Milestones -> Tasks -> Actions.
 */
class LongHorizonPlanner {
    companion object {
        private const val TAG = "LongHorizonPlanner"
    }

    private val _longHorizonGoals = MutableStateFlow<List<LongHorizonGoal>>(buildInitialGoals())
    val longHorizonGoals: StateFlow<List<LongHorizonGoal>> = _longHorizonGoals.asStateFlow()

    private fun buildInitialGoals(): List<LongHorizonGoal> {
        return listOf(
            LongHorizonGoal(
                id = "goal_ai_skills",
                goalTitle = "Master Multi-Agent Autonomous Automation",
                overallObjective = "Build robust local skills for research, video summarizing, and notes sync",
                timeframeType = "Weeks",
                milestones = listOf(
                    Milestone(title = "Local Neural Memory & Embeddings", description = "On-device indexing", isCompleted = true),
                    Milestone(title = "Obsidian Bidirectional Sync", description = "Markdown file sync", isCompleted = true),
                    Milestone(title = "Autonomous Proactive Intelligence Loop", description = "Cognitive 18-stage architecture", isCompleted = false)
                ),
                progressPercent = 67
            ),
            LongHorizonGoal(
                id = "goal_content_pipeline",
                goalTitle = "Daily Video Research Pipeline",
                overallObjective = "Automate daily topic discovery, summary generation, and script outlines",
                timeframeType = "Days",
                milestones = listOf(
                    Milestone(title = "Morning Topic Retrieval", description = "Query top tech news", isCompleted = false),
                    Milestone(title = "Generate Script Outline", description = "Format structured Markdown note", isCompleted = false),
                    Milestone(title = "Archive to Daily Vault", description = "Store in Obsidian", isCompleted = false)
                ),
                progressPercent = 30
            )
        )
    }

    fun addGoal(title: String, objective: String, timeframe: String, milestones: List<String>) {
        val newMilestones = milestones.map {
            Milestone(title = it, description = "Planned milestone for $title")
        }

        val goal = LongHorizonGoal(
            goalTitle = title,
            overallObjective = objective,
            timeframeType = timeframe,
            milestones = newMilestones,
            progressPercent = 0
        )

        _longHorizonGoals.value = _longHorizonGoals.value + goal
        Log.i(TAG, "Added long-horizon goal: $title ($timeframe)")
    }

    fun markMilestoneCompleted(goalId: String, milestoneTitle: String) {
        _longHorizonGoals.value = _longHorizonGoals.value.map { goal ->
            if (goal.id == goalId) {
                val updatedMilestones = goal.milestones.map { ms ->
                    if (ms.title.equals(milestoneTitle, ignoreCase = true)) ms.copy(isCompleted = true) else ms
                }
                val completedCount = updatedMilestones.count { it.isCompleted }
                val progress = ((completedCount.toFloat() / updatedMilestones.size.coerceAtLeast(1).toFloat()) * 100).toInt()
                goal.copy(milestones = updatedMilestones, progressPercent = progress)
            } else goal
        }
    }
}
