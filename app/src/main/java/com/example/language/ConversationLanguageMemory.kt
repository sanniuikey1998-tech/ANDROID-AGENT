package com.example.language

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConversationLanguageMemory {

    private val _currentLanguageState = MutableStateFlow(LanguageDetectionResult.default())
    val currentLanguageState: StateFlow<LanguageDetectionResult> = _currentLanguageState.asStateFlow()

    private val _preferredMode = MutableStateFlow(ResponseLanguageMode.AUTO)
    val preferredMode: StateFlow<ResponseLanguageMode> = _preferredMode.asStateFlow()

    private var previousLanguageResult: LanguageDetectionResult? = null
    private val recentHistory = ArrayDeque<LanguageDetectionResult>(10)

    fun updateLanguage(result: LanguageDetectionResult) {
        synchronized(recentHistory) {
            previousLanguageResult = _currentLanguageState.value
            _currentLanguageState.value = result
            recentHistory.addLast(result)
            if (recentHistory.size > 10) {
                recentHistory.removeFirst()
            }
        }
    }

    fun setPreferredMode(mode: ResponseLanguageMode) {
        _preferredMode.value = mode
    }

    fun getEffectiveLanguage(detection: LanguageDetectionResult): LanguageDetectionResult {
        val mode = _preferredMode.value
        if (mode != ResponseLanguageMode.AUTO) {
            val supported = SupportedLanguage.fromCode(mode.languageCode)
            return LanguageDetectionResult(
                language = supported.code,
                languageName = supported.displayName,
                script = supported.scriptName,
                confidence = 1.0f,
                mixedLanguage = (supported == SupportedLanguage.HINGLISH)
            )
        }

        // If confidence is high (>= 0.70), trust current detection
        if (detection.confidence >= 0.70f) {
            return detection
        }

        // If confidence is low (< 0.70), infer from recent conversation history
        val prev = previousLanguageResult
        if (prev != null && prev.confidence >= 0.80f) {
            return detection.copy(
                language = prev.language,
                languageName = prev.languageName,
                script = prev.script,
                confidence = (detection.confidence + prev.confidence) / 2f
            )
        }

        return detection
    }

    fun getPreviousLanguage(): LanguageDetectionResult? = synchronized(recentHistory) { previousLanguageResult }

    fun getRecentLanguages(): List<LanguageDetectionResult> = synchronized(recentHistory) { recentHistory.toList() }

    fun reset() {
        synchronized(recentHistory) {
            _currentLanguageState.value = LanguageDetectionResult.default()
            previousLanguageResult = null
            recentHistory.clear()
        }
    }
}
