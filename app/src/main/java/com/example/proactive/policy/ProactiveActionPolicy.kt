package com.example.proactive.policy

import android.util.Log
import com.example.proactive.model.AutonomyBoundaryCategory
import com.example.proactive.model.AutonomyLevel
import com.example.proactive.model.IntentPrediction
import com.example.proactive.model.ProactiveActionEvaluation
import com.example.proactive.model.ProactiveDecision

/**
 * Evaluates candidate proactive actions using the formula:
 * (ExpectedBenefit × Confidence × Reversibility) vs (Risk × PrivacyImpact × Disruption)
 */
class ProactiveActionPolicy(
    private val boundaryManager: AutonomyBoundaryManager,
    private val commonSenseEngine: CommonSenseEngine
) {
    companion object {
        private const val TAG = "ProactiveActionPolicy"
        private const val AUTONOMOUS_ACTION_THRESHOLD = 2.2f
        private const val PROACTIVE_SUGGEST_THRESHOLD = 0.9f
    }

    fun evaluateAction(
        prediction: IntentPrediction,
        category: AutonomyBoundaryCategory,
        privacyImpact: Float = 0.1f,
        disruptionScore: Float = 0.15f
    ): ProactiveActionEvaluation {
        val autonomyLevel = boundaryManager.getAutonomyLevel(category)

        // 1. Strict Never-Allowed Check
        if (autonomyLevel == AutonomyLevel.NEVER_ALLOWED) {
            return ProactiveActionEvaluation(
                actionName = prediction.intentSummary,
                category = category,
                autonomyLevel = autonomyLevel,
                expectedBenefit = prediction.expectedBenefit,
                confidence = prediction.confidence,
                reversibility = if (prediction.isReversible) 1.0f else 0.2f,
                riskScore = 1.0f,
                privacyImpact = 1.0f,
                disruptionScore = 1.0f,
                calculatedScore = 0f,
                decision = ProactiveDecision.SUPPRESS,
                explanation = "Action falls under NEVER_ALLOWED security boundary."
            )
        }

        // 2. Common Sense Guard
        val (isReasonable, reasonMsg) = commonSenseEngine.isActionReasonable(
            actionType = prediction.suggestedGoalOrCommand,
            targetDesc = prediction.intentSummary,
            isConfirmedByUser = false
        )

        if (!isReasonable) {
            return ProactiveActionEvaluation(
                actionName = prediction.intentSummary,
                category = category,
                autonomyLevel = autonomyLevel,
                expectedBenefit = prediction.expectedBenefit,
                confidence = prediction.confidence,
                reversibility = 0.3f,
                riskScore = 0.8f,
                privacyImpact = 0.5f,
                disruptionScore = 0.5f,
                calculatedScore = 0.2f,
                decision = ProactiveDecision.SUGGEST,
                explanation = "Common sense guard: $reasonMsg"
            )
        }

        // 3. Compute Value Function
        val benefit = prediction.expectedBenefit.coerceIn(0.1f, 1.0f)
        val confidence = prediction.confidence.coerceIn(0.1f, 1.0f)
        val reversibility = (if (prediction.isReversible) 0.95f else 0.25f).coerceIn(0.1f, 1.0f)

        val risk = when (prediction.risk) {
            com.example.proactive.model.ActionRiskLevel.NEGLIGIBLE -> 0.1f
            com.example.proactive.model.ActionRiskLevel.LOW -> 0.25f
            com.example.proactive.model.ActionRiskLevel.MEDIUM -> 0.6f
            com.example.proactive.model.ActionRiskLevel.HIGH -> 0.95f
        }

        val numerator = benefit * confidence * reversibility
        val denominator = (risk * privacyImpact.coerceAtLeast(0.1f) * disruptionScore.coerceAtLeast(0.1f)).coerceAtLeast(0.01f)
        val score = numerator / denominator

        val decision = when {
            autonomyLevel == AutonomyLevel.ALWAYS_ALLOWED && score >= AUTONOMOUS_ACTION_THRESHOLD && prediction.isReversible -> {
                if (prediction.preparedContextSummary != null) ProactiveDecision.PREPARE else ProactiveDecision.ACT
            }
            score >= PROACTIVE_SUGGEST_THRESHOLD || autonomyLevel == AutonomyLevel.ASK_FIRST -> {
                ProactiveDecision.SUGGEST
            }
            else -> {
                ProactiveDecision.WAIT
            }
        }

        val explanation = "Score: ${"%.2f".format(score)} (Benefit=${"%.2f".format(benefit)}, Conf=${"%.2f".format(confidence)}, Rev=${"%.2f".format(reversibility)} vs Risk=${"%.2f".format(risk)}) -> Decision: ${decision.label}"
        Log.d(TAG, "Evaluation for [${prediction.intentSummary}]: $explanation")

        return ProactiveActionEvaluation(
            actionName = prediction.intentSummary,
            category = category,
            autonomyLevel = autonomyLevel,
            expectedBenefit = benefit,
            confidence = confidence,
            reversibility = reversibility,
            riskScore = risk,
            privacyImpact = privacyImpact,
            disruptionScore = disruptionScore,
            calculatedScore = score,
            decision = decision,
            explanation = explanation
        )
    }
}
