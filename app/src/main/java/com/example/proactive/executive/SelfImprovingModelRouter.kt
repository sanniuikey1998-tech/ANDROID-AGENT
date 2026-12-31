package com.example.proactive.executive

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ModelPerformanceTelemetry(
    val modelName: String,
    val taskCategory: String, // "coding", "vision", "reasoning", "research", "voice", "automation"
    val totalRequests: Int = 1,
    val successfulCompletions: Int = 1,
    val avgLatencyMs: Long = 650L,
    val score: Float = 0.92f
)

/**
 * Tracks model performance across cognitive task categories and routes dynamically to the best model.
 */
class SelfImprovingModelRouter {
    companion object {
        private const val TAG = "SelfImprovingModelRouter"
    }

    private val _telemetry = MutableStateFlow<Map<String, ModelPerformanceTelemetry>>(buildInitialTelemetry())
    val telemetry: StateFlow<Map<String, ModelPerformanceTelemetry>> = _telemetry.asStateFlow()

    private fun buildInitialTelemetry(): Map<String, ModelPerformanceTelemetry> {
        return mapOf(
            "coding_gemini_2_5_pro" to ModelPerformanceTelemetry("gemini-2.5-pro", "coding", 24, 23, 720L, 0.96f),
            "reasoning_gemini_2_5_pro" to ModelPerformanceTelemetry("gemini-2.5-pro", "reasoning", 40, 39, 680L, 0.97f),
            "vision_gemini_2_5_flash" to ModelPerformanceTelemetry("gemini-2.5-flash", "vision", 35, 33, 310L, 0.94f),
            "voice_gemini_2_5_flash" to ModelPerformanceTelemetry("gemini-2.5-flash", "voice", 60, 58, 220L, 0.97f),
            "automation_gemini_2_5_flash" to ModelPerformanceTelemetry("gemini-2.5-flash", "automation", 30, 28, 340L, 0.93f)
        )
    }

    fun getOptimalModelForTask(taskCategory: String): String {
        val matches = _telemetry.value.values.filter { it.taskCategory.equals(taskCategory, ignoreCase = true) }
        val best = matches.maxByOrNull { it.score }
        val selected = best?.modelName ?: "gemini-2.5-flash"
        Log.d(TAG, "Selected model for category [$taskCategory]: $selected (Score=${best?.score ?: 0.9f})")
        return selected
    }

    fun recordTaskExecution(modelName: String, category: String, isSuccess: Boolean, latencyMs: Long) {
        val key = "${category.lowercase()}_${modelName.lowercase().replace("-", "_").replace(".", "_")}"
        val current = _telemetry.value.toMutableMap()
        val existing = current[key]

        if (existing != null) {
            val total = existing.totalRequests + 1
            val successes = existing.successfulCompletions + (if (isSuccess) 1 else 0)
            val newScore = (successes.toFloat() / total.toFloat()).coerceIn(0.1f, 1.0f)
            val newAvgLatency = (existing.avgLatencyMs * 4 + latencyMs) / 5

            current[key] = existing.copy(
                totalRequests = total,
                successfulCompletions = successes,
                avgLatencyMs = newAvgLatency,
                score = newScore
            )
        } else {
            current[key] = ModelPerformanceTelemetry(
                modelName = modelName,
                taskCategory = category,
                totalRequests = 1,
                successfulCompletions = if (isSuccess) 1 else 0,
                avgLatencyMs = latencyMs,
                score = if (isSuccess) 0.90f else 0.50f
            )
        }

        _telemetry.value = current
        Log.d(TAG, "Updated telemetry for $key: Success=$isSuccess Latency=${latencyMs}ms")
    }
}
