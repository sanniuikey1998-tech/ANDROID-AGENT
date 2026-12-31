package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Centralized Single Controller for Voice Recognition & Synthesis.
 * Single owner of SpeechRecognizer instance, Wake Word state machine, and continuous lifecycle.
 */
class VoiceController(
    private val context: Context,
    private val onCommandReceived: (String) -> Unit
) {

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private val mainHandler = Handler(Looper.getMainLooper())

    private var speechRecognizer: SpeechRecognizer? = null
    private var isRecognizerCreating = false

    // State flows
    private val _voiceMode = MutableStateFlow(VoiceMode.CONTINUOUS)
    val voiceMode: StateFlow<VoiceMode> = _voiceMode.asStateFlow()

    private val _wakeState = MutableStateFlow(WakeState.WAITING)
    val wakeState: StateFlow<WakeState> = _wakeState.asStateFlow()

    private val _wakePhrase = MutableStateFlow("Hey Assistant")
    val wakePhrase: StateFlow<String> = _wakePhrase.asStateFlow()

    private val _micState = MutableStateFlow(MicState.OFF)
    val micState: StateFlow<MicState> = _micState.asStateFlow()

    private val _lastRecognizedText = MutableStateFlow("")
    val lastRecognizedText: StateFlow<String> = _lastRecognizedText.asStateFlow()

    private val _rmsDb = MutableStateFlow(0f)
    val rmsDb: StateFlow<Float> = _rmsDb.asStateFlow()

    private var currentLanguageCode: String = "en-US"

    // Restart Manager
    private val restartManager = VoiceRestartManager(
        scope = scope,
        isVoiceModeActive = { _voiceMode.value != VoiceMode.OFF },
        onExecuteRestart = { startRecognitionSession(currentLanguageCode) }
    )

    // TTS Manager coordinated with this controller
    val ttsManager: TextToSpeechManager = TextToSpeechManager(
        context = context,
        onTtsStarted = { utteranceId ->
            Log.d(TAG, "VOICE_DEBUG: TTS_STARTED utteranceId=$utteranceId")
            if (_voiceMode.value != VoiceMode.OFF) {
                _micState.value = MicState.SPEAKING
                cancelCurrentRecognitionSession("TTS_SPEAKING")
            }
        },
        onTtsFinished = { utteranceId, success ->
            Log.d(TAG, "VOICE_DEBUG: TTS_FINISHED success=$success utteranceId=$utteranceId voiceMode=${_voiceMode.value}")
            if (_voiceMode.value != VoiceMode.OFF) {
                _micState.value = MicState.RESTARTING
                if (_voiceMode.value == VoiceMode.WAKE_WORD) {
                    _wakeState.value = WakeState.WAITING
                }
                // Schedule restart with TTS settle delay to let audio focus and buffer clear
                restartManager.scheduleRestart(
                    delayMs = VoiceRestartManager.TTS_SETTLE_DELAY_MS,
                    reason = "TTS_FINISHED"
                )
            } else {
                _micState.value = MicState.OFF
                _wakeState.value = WakeState.DISABLED
            }
        }
    )

    init {
        Log.i(TAG, "VOICE_DEBUG: VOICE_CONTROLLER_CREATED")
    }

    fun isAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun setWakePhrase(phrase: String) {
        _wakePhrase.value = phrase.trim()
    }

    /**
     * User or System explicitly turns Voice Mode ON in Continuous or Wake Word mode.
     */
    fun enableVoiceMode(mode: VoiceMode = VoiceMode.CONTINUOUS, languageCode: String = "en-US") {
        currentLanguageCode = languageCode
        _voiceMode.value = if (mode == VoiceMode.OFF) VoiceMode.CONTINUOUS else mode
        if (_voiceMode.value == VoiceMode.WAKE_WORD) {
            _wakeState.value = WakeState.WAITING
        }
        Log.i(TAG, "VOICE_DEBUG: VOICE_MODE_CHANGED: ${_voiceMode.value} (language=$languageCode)")
        startRecognitionSession(languageCode)
    }

    /**
     * User or System explicitly turns Voice Mode OFF.
     */
    fun disableVoiceMode(reason: String = "USER_COMMAND") {
        Log.i(TAG, "VOICE_DEBUG: VOICE_MODE_CHANGED: OFF reason=$reason")
        _voiceMode.value = VoiceMode.OFF
        _micState.value = MicState.OFF
        _wakeState.value = WakeState.DISABLED
        restartManager.cancelPendingRestart()
        cancelCurrentRecognitionSession(reason)
        ttsManager.stop()
    }

    fun toggleVoiceMode(languageCode: String = "en-US") {
        if (_voiceMode.value != VoiceMode.OFF) {
            disableVoiceMode("USER_TOGGLE_OFF")
        } else {
            enableVoiceMode(VoiceMode.CONTINUOUS, languageCode)
        }
    }

    fun toggleManualMic() {
        toggleVoiceMode(currentLanguageCode)
    }

    fun setMode(mode: VoiceMode) {
        if (mode != VoiceMode.OFF) {
            enableVoiceMode(mode, currentLanguageCode)
        } else {
            disableVoiceMode("USER_COMMAND")
        }
    }

    /**
     * Starts a single SpeechRecognizer recognition session.
     * Persistent Voice Mode remains active across multiple sessions.
     */
    private fun startRecognitionSession(languageCode: String) {
        if (!isAvailable()) {
            Log.w(TAG, "VOICE_DEBUG: Speech recognition unavailable on device.")
            _micState.value = MicState.ERROR
            return
        }

        if (_voiceMode.value == VoiceMode.OFF) {
            Log.d(TAG, "VOICE_DEBUG: startRecognitionSession skipped: voiceMode is OFF")
            _micState.value = MicState.OFF
            return
        }

        if (ttsManager.isSpeaking.value) {
            Log.d(TAG, "VOICE_DEBUG: startRecognitionSession delayed: TTS currently speaking")
            _micState.value = MicState.SPEAKING
            return
        }

        mainHandler.post {
            try {
                _micState.value = MicState.STARTING
                ensureSpeechRecognizerInitialized()

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                }

                Log.d(TAG, "VOICE_DEBUG: LISTENER_STARTED language=$languageCode mode=${_voiceMode.value}")
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                Log.e(TAG, "VOICE_DEBUG: Failed to start SpeechRecognizer session", e)
                _micState.value = MicState.ERROR
                if (_voiceMode.value != VoiceMode.OFF) {
                    restartManager.scheduleErrorRecovery(-1, "START_EXCEPTION")
                }
            }
        }
    }

    private fun ensureSpeechRecognizerInitialized() {
        if (speechRecognizer == null && !isRecognizerCreating) {
            isRecognizerCreating = true
            Log.d(TAG, "VOICE_DEBUG: SPEECH_RECOGNIZER_CREATED")
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(createRecognitionListener())
            }
            isRecognizerCreating = false
        }
    }

    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.d(TAG, "VOICE_DEBUG: READY_FOR_SPEECH")
                _micState.value = MicState.LISTENING
                restartManager.resetFailureCount()
            }

            override fun onBeginningOfSpeech() {
                Log.d(TAG, "VOICE_DEBUG: SPEECH_STARTED")
                _micState.value = MicState.LISTENING
            }

            override fun onRmsChanged(rmsdB: Float) {
                _rmsDb.value = (rmsdB.coerceAtLeast(0f) / 10f).coerceIn(0f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                Log.d(TAG, "VOICE_DEBUG: ON_END_OF_SPEECH")
                _micState.value = MicState.PROCESSING
            }

            override fun onError(error: Int) {
                val errorName = getErrorName(error)
                Log.w(TAG, "VOICE_DEBUG: ON_ERROR error=$errorName ($error) voiceMode=${_voiceMode.value}")

                _rmsDb.value = 0f
                _micState.value = MicState.ERROR

                if (_voiceMode.value != VoiceMode.OFF) {
                    when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                        SpeechRecognizer.ERROR_CLIENT,
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                            _micState.value = MicState.RESTARTING
                            restartManager.scheduleErrorRecovery(error, errorName)
                        }
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                            Log.e(TAG, "VOICE_DEBUG: Permission missing, disabling voice mode")
                            disableVoiceMode("PERMISSION_MISSING")
                        }
                        else -> {
                            _micState.value = MicState.RESTARTING
                            restartManager.scheduleErrorRecovery(error, errorName)
                        }
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                Log.d(TAG, "VOICE_DEBUG: ON_RESULTS")
                _rmsDb.value = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()?.trim() ?: ""

                if (text.isNotBlank()) {
                    Log.i(TAG, "VOICE_DEBUG: FINAL_RESULT text=\"$text\"")
                    _lastRecognizedText.value = text

                    // Check for explicit "Turn assistant off" command (with false positive guard)
                    if (isExplicitTurnOffCommand(text)) {
                        Log.i(TAG, "VOICE_DEBUG: EXPLICIT_TURN_OFF_COMMAND detected: \"$text\"")
                        disableVoiceMode("USER_EXPLICIT_OFF_COMMAND")
                        ttsManager.speak("Voice assistant turned off. Tap the microphone anytime to restart.", "en")
                        return
                    }

                    // Handle Wake-Word Mode vs Continuous Mode
                    if (_voiceMode.value == VoiceMode.WAKE_WORD) {
                        handleWakeWordResult(text)
                    } else {
                        // Continuous or Push-To-Talk mode: process command directly
                        _micState.value = MicState.PROCESSING
                        Log.d(TAG, "VOICE_DEBUG: COMMAND_STARTED text=\"$text\"")
                        onCommandReceived(text)
                    }
                } else {
                    Log.d(TAG, "VOICE_DEBUG: ON_RESULTS empty transcript")
                    if (_voiceMode.value != VoiceMode.OFF) {
                        _micState.value = MicState.RESTARTING
                        restartManager.scheduleRestart(reason = "EMPTY_RESULT")
                    } else {
                        _micState.value = MicState.OFF
                    }
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()?.trim() ?: ""
                if (text.isNotBlank()) {
                    Log.v(TAG, "VOICE_DEBUG: PARTIAL_RESULT text=\"$text\"")
                    _lastRecognizedText.value = text
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    /**
     * Handles wake word matching and command extraction.
     */
    private fun handleWakeWordResult(rawText: String) {
        val lower = rawText.lowercase().trim()
        val configured = _wakePhrase.value.lowercase().trim()

        val wakeKeywords = listOf(
            configured,
            "hey assistant",
            "hey gemini",
            "ok assistant",
            "ok gemini",
            "hello assistant",
            "hello gemini",
            "assistant",
            "gemini",
            "hey ai",
            "suno assistant",
            "sunie"
        ).distinct()

        val matchedKeyword = wakeKeywords.firstOrNull { kw ->
            lower.startsWith(kw) || lower.contains(kw)
        }

        if (matchedKeyword != null || _wakeState.value == WakeState.CAPTURING_COMMAND) {
            _wakeState.value = WakeState.DETECTED
            Log.i(TAG, "VOICE_DEBUG: WAKE_DETECTED phrase=\"$matchedKeyword\" in transcript=\"$rawText\"")

            // Extract command following the wake keyword
            val extractedCommand = if (matchedKeyword != null && lower.startsWith(matchedKeyword)) {
                rawText.substring(matchedKeyword.length).trim().removePrefix(",").removePrefix(":").trim()
            } else if (matchedKeyword != null && lower.contains(matchedKeyword)) {
                val index = lower.indexOf(matchedKeyword) + matchedKeyword.length
                rawText.substring(index).trim().removePrefix(",").removePrefix(":").trim()
            } else {
                rawText.trim()
            }

            if (extractedCommand.isNotBlank()) {
                _wakeState.value = WakeState.PROCESSING
                _micState.value = MicState.PROCESSING
                Log.d(TAG, "VOICE_DEBUG: WAKE_COMMAND_STARTED text=\"$extractedCommand\"")
                onCommandReceived(extractedCommand)
            } else {
                // Wake word alone detected ("Hey Assistant") -> Acknowledge and prompt for command
                _wakeState.value = WakeState.CAPTURING_COMMAND
                _micState.value = MicState.LISTENING
                ttsManager.speak("I'm listening, go ahead.", "en")
            }
        } else {
            // Wake word not matched; continue waiting
            _wakeState.value = WakeState.WAITING
            _micState.value = MicState.RESTARTING
            restartManager.scheduleRestart(reason = "WAKE_PHRASE_NOT_MATCHED")
        }
    }

    /**
     * Checks if the user explicitly commanded to turn the voice assistant off.
     * Prevents false positives like "Don't turn it off" or "Why did it turn off".
     */
    private fun isExplicitTurnOffCommand(rawText: String): Boolean {
        val lower = rawText.lowercase().trim()

        // Guard against negative/inquiry false positives
        if (lower.contains("don't") || lower.contains("dont") || lower.contains("do not") ||
            lower.contains("why") || lower.contains("how") || lower.contains("should not") ||
            lower.contains("karna nahi") || lower.contains("mat karo")) {
            return false
        }

        val exactOffPhrases = listOf(
            "turn assistant off",
            "turn off assistant",
            "turn voice off",
            "turn off voice",
            "turn voice mode off",
            "turn off voice mode",
            "disable voice mode",
            "disable assistant",
            "stop listening completely",
            "assistant off",
            "voice mode band karo",
            "assistant band karo",
            "voice band karo",
            "awaz band karo",
            "mute assistant"
        )

        return exactOffPhrases.any { lower == it || lower.startsWith(it) }
    }

    fun notifyProcessingStarted() {
        Log.d(TAG, "VOICE_DEBUG: GEMINI_STARTED")
        _micState.value = MicState.PROCESSING
        cancelCurrentRecognitionSession("PROCESSING_COMMAND")
    }

    private fun cancelCurrentRecognitionSession(reason: String) {
        Log.d(TAG, "VOICE_DEBUG: CANCEL_RECOGNIZER reason=$reason")
        mainHandler.post {
            try {
                speechRecognizer?.cancel()
            } catch (e: Exception) {
                Log.w(TAG, "Error cancelling recognizer: $e")
            }
        }
    }

    fun destroy() {
        Log.d(TAG, "VOICE_DEBUG: DESTROY_RECOGNIZER")
        restartManager.cancelPendingRestart()
        scope.cancel()
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (e: Exception) {
                Log.e(TAG, "Error destroying SpeechRecognizer", e)
            }
        }
        ttsManager.shutdown()
    }

    private fun getErrorName(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "ERROR_AUDIO"
            SpeechRecognizer.ERROR_CLIENT -> "ERROR_CLIENT"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "ERROR_INSUFFICIENT_PERMISSIONS"
            SpeechRecognizer.ERROR_NETWORK -> "ERROR_NETWORK"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "ERROR_NETWORK_TIMEOUT"
            SpeechRecognizer.ERROR_NO_MATCH -> "ERROR_NO_MATCH"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "ERROR_RECOGNIZER_BUSY"
            SpeechRecognizer.ERROR_SERVER -> "ERROR_SERVER"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "ERROR_SPEECH_TIMEOUT"
            else -> "ERROR_UNKNOWN($errorCode)"
        }
    }

    companion object {
        private const val TAG = "VoiceController"
    }
}

