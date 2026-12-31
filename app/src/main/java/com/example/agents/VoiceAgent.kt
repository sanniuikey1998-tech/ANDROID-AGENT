package com.example.agents

import android.util.Log
import com.example.language.LanguageDetector
import com.example.personality.ConversationContextManager
import com.example.voice.MicState
import com.example.voice.TextToSpeechManager
import com.example.voice.VoiceController
import com.example.voice.VoiceMode
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

class VoiceAgent(
    val voiceController: VoiceController,
    val ttsManager: TextToSpeechManager,
    private val languageDetector: LanguageDetector,
    private val contextManager: ConversationContextManager
) {
    companion object {
        private const val TAG = "VoiceAgent"
        val WAKE_WORDS = listOf(
            "hey assistant", "assistant", "hey gemini", "gemini",
            "assistant suno", "suno", "namaste assistant", "hello assistant"
        )
    }

    val voiceMode: StateFlow<VoiceMode> = voiceController.voiceMode
    val micState: StateFlow<MicState> = voiceController.micState
    val rmsDb: StateFlow<Float> = voiceController.rmsDb
    val lastRecognizedText: StateFlow<String> = voiceController.lastRecognizedText

    fun enableVoice(languageCode: String = "en-US") {
        voiceController.enableVoiceMode(VoiceMode.CONTINUOUS, languageCode)
    }

    fun disableVoice(reason: String = "USER_COMMAND") {
        voiceController.disableVoiceMode(reason)
    }

    fun toggleVoice() {
        voiceController.toggleManualMic()
    }

    fun speak(text: String, languageCode: String = "en") {
        ttsManager.speak(text, languageCode)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun isInterruption(input: String): Boolean {
        return contextManager.isInterruption(input)
    }

    fun containsWakeWord(input: String): Boolean {
        val lower = input.trim().lowercase(Locale.ROOT)
        return WAKE_WORDS.any { lower.startsWith(it) || lower.contains(it) }
    }

    fun stripWakeWord(input: String): String {
        val lower = input.trim().lowercase(Locale.ROOT)
        for (wake in WAKE_WORDS) {
            if (lower.startsWith(wake)) {
                return input.substring(wake.length).trim().trimStart(',', ' ', ':')
            }
        }
        return input.trim()
    }
}
