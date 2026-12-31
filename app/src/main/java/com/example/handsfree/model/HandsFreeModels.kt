package com.example.handsfree.model

enum class HandsFreeMicState {
    MIC_OFF,
    MIC_STANDBY,
    WAKE_DETECTION,
    LISTENING,
    PROCESSING,
    SPEAKING
}

enum class LockScreenSafetyLevel {
    LOCK_SCREEN_SAFE,
    REQUIRES_UNLOCK,
    REQUIRES_USER_AUTHENTICATION,
    NOT_ALLOWED_WHILE_LOCKED
}

enum class VoiceIdentityStatus {
    UNKNOWN_VOICE,
    RECOGNIZED_USER,
    LOW_CONFIDENCE,
    HIGH_CONFIDENCE
}

enum class HandsFreePreset {
    MAXIMUM_HANDS_FREE,
    BALANCED,
    BATTERY_SAVER,
    PRIVACY_FIRST
}

data class HandsFreeSettings(
    val isHandsFreeEnabled: Boolean = true,
    val wakeWord: String = "Hey Assistant",
    val isVoiceIdentityEnabled: Boolean = true,
    val isScreenOffListeningAllowed: Boolean = true,
    val isLockScreenCommandsAllowed: Boolean = true,
    val isBackgroundVoiceAllowed: Boolean = true,
    val voiceTimeoutSeconds: Int = 10,
    val wakeSensitivity: Float = 0.85f, // 0.0 to 1.0
    val noiseThreshold: Float = 0.35f,
    val privacyLevel: String = "High",
    val requireConfirmationForSensitiveActions: Boolean = true,
    val farFieldOptimizationEnabled: Boolean = true,
    val activePreset: HandsFreePreset = HandsFreePreset.BALANCED
)

data class HandsFreeTaskSession(
    val sessionId: String,
    val activeApp: String? = null,
    val lastCommand: String? = null,
    val lastResponse: String? = null,
    val activeGoal: String? = null,
    val stepIndex: Int = 0,
    val contextVariables: Map<String, String> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis()
)

data class ScreenInteractionPlan(
    val targetApp: String,
    val actionType: String,
    val semanticQuery: String,
    val executionMethod: String, // ACCESSIBILITY_TREE, SEMANTIC_UI, OCR, VISION, GESTURE_COORDINATES
    val requiredLockSafety: LockScreenSafetyLevel,
    val requiresScreenWake: Boolean
)
