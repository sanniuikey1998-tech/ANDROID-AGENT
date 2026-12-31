package com.example.ai

import com.example.data.model.ScreenState
import com.example.discovery.AppDiscoveryManager
import com.example.language.LanguageDetector
import com.example.offline.OfflineCommandInterpreter

interface AIProvider {
    suspend fun reasonStep(prompt: String, screenState: ScreenState): Result<AgentStepDecision>
}

class GeminiAIProvider(
    private val geminiClient: GeminiClient
) : AIProvider {
    override suspend fun reasonStep(prompt: String, screenState: ScreenState): Result<AgentStepDecision> {
        return geminiClient.reasonNextStep(prompt)
    }
}

class LocalFallbackAIProvider(
    private val appDiscoveryManager: AppDiscoveryManager,
    private val languageDetector: LanguageDetector,
    private val offlineInterpreter: OfflineCommandInterpreter = OfflineCommandInterpreter(appDiscoveryManager, languageDetector)
) : AIProvider {
    override suspend fun reasonStep(prompt: String, screenState: ScreenState): Result<AgentStepDecision> {
        val decision = offlineInterpreter.interpret(prompt)
        return if (decision != null) {
            Result.success(decision)
        } else {
            Result.failure(IllegalStateException("No offline rule match for: $prompt"))
        }
    }
}
