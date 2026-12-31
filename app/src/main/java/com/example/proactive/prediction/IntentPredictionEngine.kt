package com.example.proactive.prediction

import android.util.Log
import com.example.proactive.model.ActionRiskLevel
import com.example.proactive.model.IntentPrediction
import com.example.proactive.model.PredictionEvidence
import com.example.proactive.model.UserContextSnapshot
import com.example.proactive.world.KnowledgeGraphManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Predicts the user's likely next intents based on the Personal World Model,
 * Habits, Knowledge Graph, and recent interactions.
 */
class IntentPredictionEngine(
    private val habitModel: HabitModel,
    private val predictionMemory: PredictionMemory,
    private val knowledgeGraphManager: KnowledgeGraphManager
) {
    companion object {
        private const val TAG = "IntentPredictionEngine"
    }

    private val _currentPredictions = MutableStateFlow<List<IntentPrediction>>(emptyList())
    val currentPredictions: StateFlow<List<IntentPrediction>> = _currentPredictions.asStateFlow()

    fun evaluatePredictions(snapshot: UserContextSnapshot): List<IntentPrediction> {
        val candidatePredictions = mutableListOf<IntentPrediction>()
        val currentApp = snapshot.currentApp.lowercase()
        val timeOfDay = snapshot.timeOfDayDesc

        // 1. Check Matching Habits
        val matchingHabits = habitModel.findMatchingHabits(listOf(currentApp, timeOfDay, snapshot.activeProject))
        for (habit in matchingHabits) {
            val calibrated = predictionMemory.getCalibratedConfidence(
                habit.confidence,
                listOf(currentApp, habit.patternName)
            )

            candidatePredictions.add(
                IntentPrediction(
                    intentSummary = "Resume workflow: ${habit.patternName}",
                    suggestedGoalOrCommand = habit.sequenceSteps.firstOrNull() ?: "Prepare ${habit.patternName}",
                    confidence = calibrated,
                    evidence = listOf(
                        PredictionEvidence("HabitModel", "Repeated ${habit.occurrenceCount} times in similar context", 0.9f),
                        PredictionEvidence("TimeContext", "Matches typical $timeOfDay routine", 0.8f)
                    ),
                    risk = ActionRiskLevel.LOW,
                    isReversible = true,
                    expectedBenefit = 0.90f,
                    requiresExplicitUserApproval = false,
                    preparedContextSummary = "Relevant memory and notes ready for ${habit.patternName}"
                )
            )
        }

        // 2. Context-Driven Browser / YouTube / Obsidian Predictions
        if (currentApp.contains("chrome") || currentApp.contains("browser")) {
            candidatePredictions.add(
                IntentPrediction(
                    intentSummary = "Summarize active web research to Obsidian",
                    suggestedGoalOrCommand = "Summarize this page and save to Daily Notes in Obsidian",
                    confidence = 0.86f,
                    evidence = listOf(
                        PredictionEvidence("AppFocus", "Active browser session with technical content", 0.85f)
                    ),
                    risk = ActionRiskLevel.LOW,
                    isReversible = true,
                    expectedBenefit = 0.88f,
                    requiresExplicitUserApproval = false,
                    preparedContextSummary = "Obsidian markdown sync link active"
                )
            )
        } else if (currentApp.contains("youtube")) {
            candidatePredictions.add(
                IntentPrediction(
                    intentSummary = "Capture tutorial highlights to Neural Memory",
                    suggestedGoalOrCommand = "Extract key takeaway notes from this video",
                    confidence = 0.83f,
                    evidence = listOf(
                        PredictionEvidence("AppFocus", "Video playback in progress", 0.8f)
                    ),
                    risk = ActionRiskLevel.LOW,
                    isReversible = true,
                    expectedBenefit = 0.82f
                )
            )
        } else if (snapshot.timeOfDayDesc == "Morning") {
            candidatePredictions.add(
                IntentPrediction(
                    intentSummary = "Review today's active goals and project status",
                    suggestedGoalOrCommand = "Show me today's active milestones and goals",
                    confidence = 0.89f,
                    evidence = listOf(
                        PredictionEvidence("TimeSchedule", "Morning briefing window", 0.9f),
                        PredictionEvidence("KnowledgeGraph", "Project 'Research & Learning' has pending milestones", 0.85f)
                    ),
                    risk = ActionRiskLevel.NEGLIGIBLE,
                    isReversible = true,
                    expectedBenefit = 0.92f
                )
            )
        }

        val sorted = candidatePredictions.sortedByDescending { it.confidence }
        _currentPredictions.value = sorted
        Log.d(TAG, "Generated ${sorted.size} intent predictions. Top: ${sorted.firstOrNull()?.intentSummary ?: "None"}")
        return sorted
    }
}
