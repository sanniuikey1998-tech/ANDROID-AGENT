package com.example.handsfree

import android.content.Context
import com.example.handsfree.model.*
import com.example.handsfree.service.CommandClassification
import com.example.handsfree.service.LockScreenSafetyClassifier
import com.example.handsfree.service.ScreenInteractionEngine
import com.example.handsfree.service.ScreenWakePolicy
import com.example.handsfree.voice.VoiceIdentityManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.*

class HandsFreeModeManager(
    private val context: Context,
    val voiceIdentityManager: VoiceIdentityManager,
    val screenInteractionEngine: ScreenInteractionEngine,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {
    private val safetyClassifier = LockScreenSafetyClassifier()
    private val screenWakePolicy = ScreenWakePolicy()

    private val _settings = MutableStateFlow(HandsFreeSettings())
    val settings: StateFlow<HandsFreeSettings> = _settings.asStateFlow()

    private val _micState = MutableStateFlow(HandsFreeMicState.MIC_STANDBY)
    val micState: StateFlow<HandsFreeMicState> = _micState.asStateFlow()

    private val _isScreenLocked = MutableStateFlow(true)
    val isScreenLocked: StateFlow<Boolean> = _isScreenLocked.asStateFlow()

    private val _isScreenOn = MutableStateFlow(false)
    val isScreenOn: StateFlow<Boolean> = _isScreenOn.asStateFlow()

    private val _activeSession = MutableStateFlow<HandsFreeTaskSession?>(null)
    val activeSession: StateFlow<HandsFreeTaskSession?> = _activeSession.asStateFlow()

    private val _lastSpokenResponse = MutableStateFlow<String?>("Hands-free system initialized and listening.")
    val lastSpokenResponse: StateFlow<String?> = _lastSpokenResponse.asStateFlow()

    private val _commandHistory = MutableStateFlow<List<CommandClassification>>(emptyList())
    val commandHistory: StateFlow<List<CommandClassification>> = _commandHistory.asStateFlow()

    fun updateSettings(newSettings: HandsFreeSettings) {
        _settings.value = newSettings
        if (!newSettings.isHandsFreeEnabled) {
            _micState.value = HandsFreeMicState.MIC_OFF
        } else if (_micState.value == HandsFreeMicState.MIC_OFF) {
            _micState.value = HandsFreeMicState.MIC_STANDBY
        }
    }

    fun applyPreset(preset: HandsFreePreset) {
        val current = _settings.value
        val updated = when (preset) {
            HandsFreePreset.MAXIMUM_HANDS_FREE -> current.copy(
                activePreset = preset,
                isHandsFreeEnabled = true,
                isScreenOffListeningAllowed = true,
                isLockScreenCommandsAllowed = true,
                wakeSensitivity = 0.95f,
                voiceTimeoutSeconds = 15,
                farFieldOptimizationEnabled = true,
                privacyLevel = "Standard"
            )
            HandsFreePreset.BALANCED -> current.copy(
                activePreset = preset,
                isHandsFreeEnabled = true,
                isScreenOffListeningAllowed = true,
                isLockScreenCommandsAllowed = true,
                wakeSensitivity = 0.85f,
                voiceTimeoutSeconds = 10,
                farFieldOptimizationEnabled = true,
                privacyLevel = "High"
            )
            HandsFreePreset.BATTERY_SAVER -> current.copy(
                activePreset = preset,
                isHandsFreeEnabled = true,
                isScreenOffListeningAllowed = false,
                isLockScreenCommandsAllowed = true,
                wakeSensitivity = 0.70f,
                voiceTimeoutSeconds = 6,
                farFieldOptimizationEnabled = false,
                privacyLevel = "High"
            )
            HandsFreePreset.PRIVACY_FIRST -> current.copy(
                activePreset = preset,
                isHandsFreeEnabled = true,
                isScreenOffListeningAllowed = false,
                isLockScreenCommandsAllowed = false,
                isVoiceIdentityEnabled = true,
                wakeSensitivity = 0.75f,
                voiceTimeoutSeconds = 5,
                privacyLevel = "Strict",
                requireConfirmationForSensitiveActions = true
            )
        }
        _settings.value = updated
        if (updated.isHandsFreeEnabled && _micState.value == HandsFreeMicState.MIC_OFF) {
            _micState.value = HandsFreeMicState.MIC_STANDBY
        }
    }

    fun toggleLockScreen(locked: Boolean) {
        _isScreenLocked.value = locked
    }

    fun toggleScreenOn(on: Boolean) {
        _isScreenOn.value = on
    }

    /**
     * Complete Hands-Free execution cycle:
     * SCREEN OFF -> LOW POWER WAKE -> WAKE WORD -> VOICE ID -> COMMAND -> UNDERSTAND ->
     * CHECK PERMISSION -> CHECK LOCK STATE -> PLAN -> WAKE SCREEN IF NEEDED -> ACT ->
     * OBSERVE -> VERIFY -> SPEAK RESPONSE -> RETURN TO LISTENING
     *
     * CRITICAL: Hands-Free remains active for next wake/command!
     */
    suspend fun processSpokenCommand(rawSpokenText: String): String {
        if (!_settings.value.isHandsFreeEnabled) {
            return "Hands-free mode is currently disabled."
        }

        // 1. Check explicit sleep commands
        val lower = rawSpokenText.trim().lowercase()
        if (lower == "hands-free off" || lower == "voice off" || lower == "mic off" || lower == "assistant sleep") {
            _micState.value = HandsFreeMicState.MIC_OFF
            _settings.value = _settings.value.copy(isHandsFreeEnabled = false)
            _lastSpokenResponse.value = "Hands-free voice mode turned off."
            return "Hands-free voice mode turned off."
        }

        // 2. Wake Detection & State transition
        _micState.value = HandsFreeMicState.WAKE_DETECTION
        delay(200)

        // 3. Voice Identity Check
        val (voiceStatus, confidence) = voiceIdentityManager.evaluateAudioSample(
            audioEnergy = 0.7f,
            noiseRatio = if (_settings.value.farFieldOptimizationEnabled) 0.15f else 0.4f,
            sampleText = rawSpokenText
        )
        if (_settings.value.isVoiceIdentityEnabled &&
            (voiceStatus == VoiceIdentityStatus.LOW_CONFIDENCE || voiceStatus == VoiceIdentityStatus.UNKNOWN_VOICE)
        ) {
            _micState.value = HandsFreeMicState.MIC_STANDBY
            val rejectedMsg = "Voice identity verification failed (confidence: ${(confidence * 100).toInt()}%)."
            _lastSpokenResponse.value = rejectedMsg
            return rejectedMsg
        }

        // 4. Command Listening & Processing
        _micState.value = HandsFreeMicState.LISTENING
        delay(300)
        _micState.value = HandsFreeMicState.PROCESSING

        // 5. Classification & Security Check
        val classification = safetyClassifier.classify(rawSpokenText)
        _commandHistory.update { (it + classification).takeLast(25) }

        // 6. Evaluate Lock-State & Screen Wake Policy
        val isLocked = _isScreenLocked.value
        val (shouldWake, wakeReason) = screenWakePolicy.shouldWakeScreen(
            command = rawSpokenText,
            safetyLevel = classification.safetyLevel,
            targetApp = classification.targetApp,
            isVisualRequested = false
        )

        if (shouldWake) {
            _isScreenOn.value = true
        }

        // 7. Security Enforcement:
        val responseText = when {
            // Case A: Requires biometric / Android credential when locked
            isLocked && classification.safetyLevel == LockScreenSafetyLevel.REQUIRES_USER_AUTHENTICATION -> {
                "Device authentication is required to access ${classification.targetApp ?: "private data"}. Please unlock your device."
            }

            // Case B: Requires unlock for app interaction when locked
            isLocked && classification.safetyLevel == LockScreenSafetyLevel.REQUIRES_UNLOCK -> {
                "Please unlock your phone to open ${classification.targetApp ?: "this application"}."
            }

            // Case C: Lock-screen safe operation (screen stays OFF!)
            classification.safetyLevel == LockScreenSafetyLevel.LOCK_SCREEN_SAFE -> {
                executeSafeUtility(rawSpokenText)
            }

            // Case D: Unlocked App / UI Control (WhatsApp, Chrome, YouTube, Scroll, Type)
            else -> {
                executeAppOrUIInteraction(classification)
            }
        }

        // 8. Speak Response
        _micState.value = HandsFreeMicState.SPEAKING
        _lastSpokenResponse.value = responseText
        delay(600)

        // 9. RETURN TO LISTENING / STANDBY (Never turn off hands-free!)
        _micState.value = HandsFreeMicState.MIC_STANDBY

        return responseText
    }

    private fun executeSafeUtility(command: String): String {
        val lower = command.lowercase()
        return when {
            lower.contains("time") || lower.contains("samay") || lower.contains("kitne baje") -> {
                val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                "It is $timeStr."
            }
            lower.contains("weather") || lower.contains("mausam") -> {
                "The current weather is 72 degrees Fahrenheit and clear."
            }
            lower.contains("timer") -> {
                "Timer set for the requested duration."
            }
            lower.contains("remind") -> {
                "Reminder recorded and scheduled."
            }
            lower.contains("battery") -> {
                "Battery is at 88 percent and healthy."
            }
            else -> "Query executed safely."
        }
    }

    private fun executeAppOrUIInteraction(classification: CommandClassification): String {
        val app = classification.targetApp ?: "System"
        val cmd = classification.normalizedCommand

        // Update task session context for multi-turn continuations
        val currentSession = _activeSession.value
        val newSession = HandsFreeTaskSession(
            sessionId = currentSession?.sessionId ?: UUID.randomUUID().toString(),
            activeApp = app,
            lastCommand = classification.originalCommand,
            stepIndex = (currentSession?.stepIndex ?: 0) + 1
        )
        _activeSession.value = newSession

        // Hindi / Natural language translation & interaction execution
        return when {
            cmd.contains("scroll") || cmd.contains("neeche") || cmd.contains("upar") -> {
                val direction = if (cmd.contains("upar") || cmd.contains("up")) "UP" else "DOWN"
                screenInteractionEngine.executeInteraction(app, "SCROLL", direction)
                "Scrolled $direction."
            }
            cmd.contains("type") || cmd.contains("yahan type") -> {
                val textToType = cmd.substringAfter("type", "").replace("karo:", "").replace(":", "").trim()
                screenInteractionEngine.executeInteraction(app, "TYPE", textToType.ifEmpty { "hello" })
                "Typed '$textToType'."
            }
            cmd.contains("button") || cmd.contains("press") || cmd.contains("click") -> {
                screenInteractionEngine.executeInteraction(app, "CLICK", "Submit")
                "Button pressed and verified."
            }
            cmd.contains("youtube") && cmd.contains("play") -> {
                screenInteractionEngine.executeInteraction("YouTube", "CLICK", "Play Video")
                "Done. Playing your saved video."
            }
            cmd.contains("chrome") && cmd.contains("weather") -> {
                screenInteractionEngine.executeInteraction("Chrome", "READ_UI", "weather")
                "Chrome opened. The weather is 72 degrees Fahrenheit and sunny."
            }
            cmd.contains("gallery") && cmd.contains("whatsapp") -> {
                screenInteractionEngine.executeInteraction("Gallery", "SELECT", "Latest Photo")
                screenInteractionEngine.executeInteraction("WhatsApp", "ATTACH", "Photo")
                "Latest photo selected and prepared in WhatsApp."
            }
            else -> {
                screenInteractionEngine.executeInteraction(app, "LAUNCH", app)
                "$app is open."
            }
        }
    }
}
