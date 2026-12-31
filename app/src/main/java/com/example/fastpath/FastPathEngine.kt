package com.example.fastpath

import android.content.Context
import com.example.actions.ActionExecutor
import com.example.ai.GeminiClient
import com.example.data.model.ActionTarget
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.discovery.AppDiscoveryManager
import com.example.errorboundary.ErrorBoundary
import com.example.errorboundary.FriendlyErrorTranslator
import com.example.errorboundary.model.SubsystemDomain
import com.example.fastpath.model.ClassifiedRequest
import com.example.fastpath.model.RequestCategory
import com.example.language.LanguageDetector
import com.example.voice.TextToSpeechManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FastPathEngine(
    private val context: Context,
    private val geminiClient: GeminiClient,
    private val actionExecutor: ActionExecutor,
    private val appDiscoveryManager: AppDiscoveryManager,
    private val ttsManager: TextToSpeechManager,
    private val languageDetector: LanguageDetector,
    private val errorBoundary: ErrorBoundary
) {

    /**
     * Executes a fast-path eligible request with ultra-low latency and guaranteed multi-tier fallback.
     */
    suspend fun executeFastPath(
        classified: ClassifiedRequest,
        onDirectSpokenResponse: suspend (String) -> Unit
    ): Boolean = withContext(Dispatchers.Default) {
        val detectedLang = languageDetector.detectLanguage(classified.originalText).language

        when (classified.category) {
            RequestCategory.SIMPLE_CONVERSATION -> {
                val response = generateFastConversationResponse(classified.originalText, detectedLang)
                onDirectSpokenResponse(response)
                ttsManager.speak(response, detectedLang)
                true
            }

            RequestCategory.SIMPLE_QUESTION -> {
                val response = resolveSimpleQuestionWithFallback(classified.originalText, detectedLang)
                onDirectSpokenResponse(response)
                ttsManager.speak(response, detectedLang)
                true
            }

            RequestCategory.COMMAND -> {
                executeDirectCommand(classified, detectedLang, onDirectSpokenResponse)
            }

            else -> false
        }
    }

    /**
     * Resolves simple questions following the 4-tier Response Guarantee:
     * PRIMARY (Cloud Fast LLM) -> FALLBACK (Secondary/Local calculation) -> LOCAL (Knowledge base) -> BASIC (Guaranteed friendly)
     */
    private suspend fun resolveSimpleQuestionWithFallback(
        query: String,
        langCode: String
    ): String {
        // Tier 1: Local Math / Time / Immediate Fast Resolver
        val localImmediate = resolveLocalInstantQuery(query, langCode)
        if (localImmediate != null) {
            return localImmediate
        }

        // Tier 2: Primary Cloud Fast AI inside Error Boundary
        val primaryResult = errorBoundary.runIsolated(
            domain = SubsystemDomain.LLM,
            operationName = "FastPathQuery",
            defaultOnFailure = null
        ) {
            geminiClient.generateDirectChat(
                prompt = query,
                systemInstruction = "You are a fast AI assistant on Android. Answer concisely in 1-2 sentences. Respond in $langCode language if appropriate."
            ).getOrNull()
        }

        if (!primaryResult.isNullOrBlank()) {
            return primaryResult
        }

        // Tier 3: Local Cached Knowledge Fallback
        val localFallback = resolveLocalKnowledgeFallback(query, langCode)
        if (localFallback != null) {
            return localFallback
        }

        // Tier 4: Basic Guaranteed Friendly Fallback (Never show technical errors)
        return when (langCode) {
            "hi" -> "Main is vishay me madad karne ke liye taiyar hoon. Kripya apna prashna dobara poochein."
            else -> "I'm ready to help with that. Could you please specify a bit more details?"
        }
    }

    private fun resolveLocalInstantQuery(query: String, langCode: String): String? {
        val lower = query.lowercase(Locale.getDefault())

        // Time check
        if (lower.contains("time") || lower.contains("kitne baje") || lower.contains("samay")) {
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            return if (langCode == "hi") "Abhi samay $timeFormat hai." else "The current time is $timeFormat."
        }

        // Simple arithmetic evaluation (e.g., "what is 2 + 2", "5 * 10", "100 / 4")
        val mathMatch = Regex("(\\d+(?:\\.\\d+)?)\\s*([+\\-*/x])\\s*(\\d+(?:\\.\\d+)?)").find(lower)
        if (mathMatch != null) {
            try {
                val num1 = mathMatch.groupValues[1].toDouble()
                val op = mathMatch.groupValues[2]
                val num2 = mathMatch.groupValues[3].toDouble()
                val result = when (op) {
                    "+" -> num1 + num2
                    "-" -> num1 - num2
                    "*", "x" -> num1 * num2
                    "/" -> if (num2 != 0.0) num1 / num2 else Double.NaN
                    else -> null
                }
                if (result != null) {
                    val formatted = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
                    return if (langCode == "hi") "$num1 $op $num2 ka uttar $formatted hai." else "$num1 $op $num2 equals $formatted."
                }
            } catch (e: Exception) {
                // Ignore and let LLM answer
            }
        }

        return null
    }

    private fun resolveLocalKnowledgeFallback(query: String, langCode: String): String? {
        val lower = query.lowercase(Locale.getDefault())
        return when {
            lower.contains("what is ai") || lower.contains("ai kya hai") ->
                if (langCode == "hi") "AI yaani Artificial Intelligence machine ki aisi kshamta hai jisse wo insano ki tarah seekh aur soch sakti hai."
                else "Artificial Intelligence (AI) is the simulation of human intelligence by machines to learn, reason, and solve problems."

            lower.contains("who are you") || lower.contains("tum kaun ho") ->
                if (langCode == "hi") "Main aapka autonomous Android AI assistant hoon. Main aapke phone ke kaam aur prashno me madad karta hoon."
                else "I am your autonomous Android AI assistant, designed to help you execute tasks and answer questions seamlessly."

            lower.contains("capital of india") || lower.contains("bharat ki rajdhani") ->
                if (langCode == "hi") "Bharat ki rajdhani New Delhi hai."
                else "The capital of India is New Delhi."

            else -> null
        }
    }

    private suspend fun generateFastConversationResponse(query: String, langCode: String): String {
        val lower = query.lowercase(Locale.getDefault())

        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("namaste") || lower.contains("hey") ->
                if (langCode == "hi") "Namaste! Main aapki kya madad kar sakta hoon?"
                else "Hello! How can I assist you today?"

            lower.contains("how are you") || lower.contains("kese ho") || lower.contains("kaise ho") ->
                if (langCode == "hi") "Main bilkul theek hoon! Aap batayein aaj kya madad karu?"
                else "I'm doing great and ready to help! What would you like to do?"

            lower.contains("who are you") || lower.contains("tum kaun ho") ->
                if (langCode == "hi") "Main aapka personal AI assistant hoon."
                else "I am your autonomous on-device AI assistant."

            lower.contains("thanks") || lower.contains("thank you") || lower.contains("dhanyawad") ->
                if (langCode == "hi") "Aapka swagat hai! Kabhi bhi puchiye."
                else "You're very welcome! Let me know if you need anything else."

            lower.contains("bye") || lower.contains("goodbye") || lower.contains("alvida") ->
                if (langCode == "hi") "Alvida! Apna dhyan rakhein."
                else "Goodbye! Have a wonderful time."

            else ->
                if (langCode == "hi") "Ji, bataiye main aapki kya madad karu?"
                else "I'm listening, how can I help you?"
        }
    }

    private suspend fun executeDirectCommand(
        classified: ClassifiedRequest,
        langCode: String,
        onDirectSpokenResponse: suspend (String) -> Unit
    ): Boolean {
        val lower = classified.originalText.lowercase(Locale.getDefault())

        return when {
            lower.contains("scroll down") || lower.contains("neeche scroll") -> {
                val action = AgentAction(type = ActionType.SCROLL, direction = "down")
                val res = actionExecutor.execute(action)
                val msg = if (langCode == "hi") "Neeche scroll kiya gaya." else "Scrolled down."
                onDirectSpokenResponse(msg)
                res.success
            }

            lower.contains("scroll up") || lower.contains("upar scroll") -> {
                val action = AgentAction(type = ActionType.SCROLL, direction = "up")
                val res = actionExecutor.execute(action)
                val msg = if (langCode == "hi") "Upar scroll kiya gaya." else "Scrolled up."
                onDirectSpokenResponse(msg)
                res.success
            }

            lower.contains("go back") || lower.contains("wapas jao") || lower == "back" -> {
                val action = AgentAction(type = ActionType.BACK)
                val res = actionExecutor.execute(action)
                val msg = if (langCode == "hi") "Wapas aa gaye." else "Went back."
                onDirectSpokenResponse(msg)
                res.success
            }

            lower.contains("home") -> {
                val action = AgentAction(type = ActionType.HOME)
                val res = actionExecutor.execute(action)
                val msg = if (langCode == "hi") "Home screen par aa gaye." else "Returned to Home screen."
                onDirectSpokenResponse(msg)
                res.success
            }

            lower.contains("open settings") || lower.contains("settings kholo") -> {
                val pkg = appDiscoveryManager.findPackageForQuery("Settings")
                val action = AgentAction(
                    type = ActionType.OPEN_APP,
                    target = ActionTarget(text = "Settings"),
                    packageName = pkg
                )
                val res = actionExecutor.execute(action)
                val msg = if (langCode == "hi") "Settings khol raha hoon." else "Opening Settings."
                onDirectSpokenResponse(msg)
                res.success
            }

            classified.targetApp != null -> {
                val pkg = appDiscoveryManager.findPackageForQuery(classified.targetApp)
                val action = AgentAction(
                    type = ActionType.OPEN_APP,
                    target = ActionTarget(text = classified.targetApp),
                    packageName = pkg
                )
                val res = actionExecutor.execute(action)
                val msg = if (langCode == "hi") "${classified.targetApp} khol raha hoon." else "Opening ${classified.targetApp}."
                onDirectSpokenResponse(msg)
                res.success
            }

            else -> false
        }
    }
}
