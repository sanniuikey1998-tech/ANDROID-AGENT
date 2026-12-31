package com.example.proactive.prediction

import android.util.Log
import com.example.proactive.model.PredictionMemoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Calibrates prediction confidence over time. Reduces weights on false positives,
 * increases on user acceptance, and enforces that confidence never hits 1.0.
 */
class PredictionMemory {
    companion object {
        private const val TAG = "PredictionMemory"
        private const val MAX_CONFIDENCE_CEILING = 0.96f
        private const val MIN_CONFIDENCE_FLOOR = 0.35f
    }

    private val _history = MutableStateFlow<List<PredictionMemoryEntry>>(emptyList())
    val history: StateFlow<List<PredictionMemoryEntry>> = _history.asStateFlow()

    fun recordOutcome(
        predictionText: String,
        initialConfidence: Float,
        contextDesc: String,
        accepted: Boolean,
        wasFalsePositive: Boolean
    ) {
        val delta = if (accepted) +0.03f else if (wasFalsePositive) -0.07f else -0.02f
        val entry = PredictionMemoryEntry(
            predictionText = predictionText,
            confidenceAtPrediction = initialConfidence,
            contextDescription = contextDesc,
            userAcceptedOrActed = accepted,
            wasFalsePositive = wasFalsePositive,
            calibrationDelta = delta
        )

        _history.value = (listOf(entry) + _history.value).take(50)
        Log.d(TAG, "Calibrated prediction \"$predictionText\" (Accepted=$accepted, FP=$wasFalsePositive, Delta=$delta)")
    }

    fun getCalibratedConfidence(rawConfidence: Float, contextKeywords: List<String>): Float {
        val relevantEntries = _history.value.filter { entry ->
            contextKeywords.any { kw -> entry.contextDescription.contains(kw, ignoreCase = true) }
        }

        if (relevantEntries.isEmpty()) {
            return rawConfidence.coerceIn(MIN_CONFIDENCE_FLOOR, MAX_CONFIDENCE_CEILING)
        }

        val positiveCount = relevantEntries.count { it.userAcceptedOrActed }
        val negativeCount = relevantEntries.count { it.wasFalsePositive }
        val netAdjustment = (positiveCount * 0.02f) - (negativeCount * 0.05f)

        return (rawConfidence + netAdjustment).coerceIn(MIN_CONFIDENCE_FLOOR, MAX_CONFIDENCE_CEILING)
    }
}
