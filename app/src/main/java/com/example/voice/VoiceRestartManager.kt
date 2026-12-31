package com.example.voice

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

/**
 * Manages reliable, storm-protected scheduling of SpeechRecognizer sessions.
 * Provides debounce, exponential backoff on transient errors, and verification of VoiceMode.ON.
 */
class VoiceRestartManager(
    private val scope: CoroutineScope,
    private val isVoiceModeActive: () -> Boolean,
    private val onExecuteRestart: () -> Unit
) {

    private var restartJob: Job? = null
    private val consecutiveFailures = AtomicInteger(0)

    fun scheduleRestart(delayMs: Long = DEFAULT_RESTART_DELAY_MS, reason: String) {
        if (!isVoiceModeActive()) {
            Log.d(TAG, "VOICE_DEBUG: LISTENER_RESTART_SKIPPED voiceMode=OFF reason=$reason")
            return
        }

        Log.d(TAG, "VOICE_DEBUG: LISTENER_RESTART_REQUESTED delay=${delayMs}ms reason=$reason")

        // Cancel existing pending restart to prevent restart storms
        restartJob?.cancel()

        restartJob = scope.launch {
            if (delayMs > 0) {
                delay(delayMs)
            }

            if (!isVoiceModeActive()) {
                Log.d(TAG, "VOICE_DEBUG: LISTENER_RESTART_ABORTED voiceMode changed to OFF during delay")
                return@launch
            }

            Log.i(TAG, "VOICE_DEBUG: LISTENER_RESTARTED reason=$reason")
            consecutiveFailures.set(0)
            onExecuteRestart()
        }
    }

    fun scheduleErrorRecovery(errorCode: Int, errorName: String) {
        if (!isVoiceModeActive()) {
            Log.d(TAG, "VOICE_DEBUG: ERROR_RECOVERY_SKIPPED voiceMode=OFF error=$errorName")
            return
        }

        val failures = consecutiveFailures.incrementAndGet()
        // Calculate backoff: 400ms, 800ms, 1600ms, up to 3000ms max
        val backoffDelay = (400L * (1L shl (failures - 1).coerceAtMost(3))).coerceAtMost(3000L)

        Log.w(TAG, "VOICE_DEBUG: ERROR_RECOVERY_SCHEDULED error=$errorName ($errorCode) attempt=$failures delay=${backoffDelay}ms")

        restartJob?.cancel()
        restartJob = scope.launch {
            delay(backoffDelay)
            if (isVoiceModeActive()) {
                Log.i(TAG, "VOICE_DEBUG: ERROR_RECOVERY_EXECUTING after $errorName")
                onExecuteRestart()
            }
        }
    }

    fun cancelPendingRestart() {
        if (restartJob?.isActive == true) {
            Log.d(TAG, "VOICE_DEBUG: PENDING_RESTART_CANCELLED")
            restartJob?.cancel()
        }
        restartJob = null
    }

    fun hasPendingRestart(): Boolean = restartJob?.isActive == true

    fun resetFailureCount() {
        consecutiveFailures.set(0)
    }

    companion object {
        private const val TAG = "VoiceRestartMgr"
        const val DEFAULT_RESTART_DELAY_MS = 350L
        const val TTS_SETTLE_DELAY_MS = 450L
    }
}
