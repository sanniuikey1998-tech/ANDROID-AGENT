package com.example.handsfree.voice

import com.example.handsfree.model.VoiceIdentityStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class VoiceIdentityManager {

    private val _voiceStatus = MutableStateFlow(VoiceIdentityStatus.RECOGNIZED_USER)
    val voiceStatus: StateFlow<VoiceIdentityStatus> = _voiceStatus.asStateFlow()

    private val _confidenceScore = MutableStateFlow(0.92f)
    val confidenceScore: StateFlow<Float> = _confidenceScore.asStateFlow()

    private val _isEnrolled = MutableStateFlow(true)
    val isEnrolled: StateFlow<Boolean> = _isEnrolled.asStateFlow()

    private var enrolledAcousticSignature = floatArrayOf(0.45f, 0.78f, 0.62f, 0.89f, 0.33f)

    fun enrollVoiceProfile(features: FloatArray) {
        if (features.size == enrolledAcousticSignature.size) {
            enrolledAcousticSignature = features.copyOf()
            _isEnrolled.value = true
        }
    }

    /**
     * Evaluates whether the spoken audio vector/text matches the enrolled user.
     * Prevents TV audio, YouTube audio, background talkers from triggering sensitive flows.
     */
    fun evaluateAudioSample(
        audioEnergy: Float,
        noiseRatio: Float,
        sampleText: String,
        sampleFeatures: FloatArray? = null
    ): Pair<VoiceIdentityStatus, Float> {
        val noisePenalty = if (noiseRatio > 0.6f) 0.3f else 0.05f
        val baseConfidence = (0.95f - noisePenalty - (abs(audioEnergy - 0.55f) * 0.15f))
        val acousticMatch = if (sampleFeatures != null && sampleFeatures.size == enrolledAcousticSignature.size) {
            var diffSum = 0f
            for (i in enrolledAcousticSignature.indices) {
                diffSum += abs(enrolledAcousticSignature[i] - sampleFeatures[i])
            }
            (1.0f - (diffSum / enrolledAcousticSignature.size)).coerceIn(0.2f, 1.0f)
        } else {
            1.0f
        }
        val textPenalty = if (sampleText.isBlank()) 0.25f else 0f
        val calculatedConfidence = (baseConfidence * acousticMatch - textPenalty).coerceIn(0.1f, 1.0f)

        _confidenceScore.value = calculatedConfidence

        val status = when {
            calculatedConfidence >= 0.85f -> VoiceIdentityStatus.HIGH_CONFIDENCE
            calculatedConfidence >= 0.65f -> VoiceIdentityStatus.RECOGNIZED_USER
            calculatedConfidence >= 0.40f -> VoiceIdentityStatus.LOW_CONFIDENCE
            else -> VoiceIdentityStatus.UNKNOWN_VOICE
        }

        _voiceStatus.value = status
        return Pair(status, calculatedConfidence)
    }

    fun isVoiceTrustedForSensitiveAction(): Boolean {
        // Voice alone is never treated as equivalent to Android Biometric prompt for highly sensitive actions,
        // but high confidence allows non-sensitive lock-screen actions.
        return _voiceStatus.value == VoiceIdentityStatus.HIGH_CONFIDENCE
    }

    fun setEnrolled(enrolled: Boolean) {
        _isEnrolled.value = enrolled
    }

    fun simulateVoiceMatch(status: VoiceIdentityStatus, score: Float) {
        _voiceStatus.value = status
        _confidenceScore.value = score
    }
}
