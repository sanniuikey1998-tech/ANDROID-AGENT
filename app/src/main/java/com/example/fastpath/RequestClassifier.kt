package com.example.fastpath

import com.example.discovery.AppDiscoveryManager
import com.example.fastpath.model.ClassifiedRequest
import com.example.fastpath.model.ComplexityLevel
import com.example.fastpath.model.RequestCategory
import java.util.Locale

class RequestClassifier(
    private val appDiscoveryManager: AppDiscoveryManager? = null
) {
    private val simpleGreetings = setOf(
        "hello", "hi", "hey", "namaste", "how are you", "kese ho", "kaise ho",
        "who are you", "tum kaun ho", "good morning", "good evening", "good night",
        "what's up", "whats up", "sup", "thanks", "thank you", "dhanyawad", "bye", "goodbye"
    )

    private val simpleDirectCommands = listOf(
        "open settings", "settings kholo", "scroll down", "scroll up", "neeche scroll karo",
        "upar scroll karo", "go back", "wapas jao", "take screenshot", "screenshot lo",
        "home", "home screen", "turn on wifi", "turn off wifi", "turn on bluetooth",
        "turn off bluetooth", "flashlight on", "flashlight off", "volume up", "volume down"
    )

    private val highRiskKeywords = listOf(
        "delete all", "wipe", "factory reset", "send money", "transfer money",
        "pay ", "buy bitcoin", "buy btc", "format disk", "uninstall all", "clear credentials"
    )

    private val researchKeywords = listOf(
        "compare sources", "research", "find today's news and compare", "deep search",
        "investigate", "comprehensive analysis", "compare between"
    )

    private val complexCognitiveKeywords = listOf(
        "learn how to", "create workflow", "autonomous research", "synthesize theory",
        "long term goal", "plan a 30 day", "architect a system"
    )

    /**
     * Classifies every input request to determine the appropriate execution pipeline.
     */
    fun classify(rawInput: String): ClassifiedRequest {
        val trimmed = rawInput.trim()
        val lower = trimmed.lowercase(Locale.getDefault())

        // 1. High Risk Check
        if (highRiskKeywords.any { lower.contains(it) }) {
            return ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.HIGH_RISK_ACTION,
                confidence = 0.98f,
                isFastPathEligible = false,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_6_FULL_COGNITIVE.level,
                explanation = "Requires strict user confirmation and multi-modal safety check."
            )
        }

        // 2. Complex Cognitive / Long-Horizon
        if (complexCognitiveKeywords.any { lower.contains(it) }) {
            return ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.COMPLEX_REASONING,
                confidence = 0.95f,
                isFastPathEligible = false,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_6_FULL_COGNITIVE.level,
                explanation = "Requires autonomous learning engine and long-horizon planner."
            )
        }

        // 3. Deep Research
        if (researchKeywords.any { lower.contains(it) }) {
            return ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.RESEARCH,
                confidence = 0.94f,
                isFastPathEligible = false,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_5_RESEARCH.level,
                explanation = "Requires multi-source web search, fact cross-referencing and synthesis."
            )
        }

        // 4. Simple Greetings / Conversational Chit-chat
        val isGreeting = simpleGreetings.any { greeting ->
            lower == greeting || lower.startsWith("$greeting ") || lower.endsWith(" $greeting")
        }
        if (isGreeting || lower.length <= 15 && (lower.contains("hi") || lower.contains("hello") || lower.contains("namaste"))) {
            return ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.SIMPLE_CONVERSATION,
                confidence = 0.99f,
                isFastPathEligible = true,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_1_SIMPLE_RESPONSE.level,
                explanation = "Fast conversational greeting. Fast Path directly invoked."
            )
        }

        // 5. Direct System Command (Scroll, Back, Settings, Direct App Launch)
        val isDirectCommand = simpleDirectCommands.any { lower.contains(it) } ||
                (lower.startsWith("open ") || lower.startsWith("launch ") || lower.endsWith(" kholo")) && lower.split(" ").size <= 3

        if (isDirectCommand) {
            val targetApp = extractTargetAppName(lower)
            return ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.COMMAND,
                confidence = 0.96f,
                isFastPathEligible = true,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_3_TOOL_EXECUTION.level,
                suggestedTool = "SYSTEM_DIRECT_ACTION",
                targetApp = targetApp,
                explanation = "Single direct device command. Fast Path directly dispatches tool."
            )
        }

        // 6. Simple Factual Questions ("What is 2 + 2?", "What is AI?", "What time is it?", "Who is...", "Translate hello into Hindi")
        val isSimpleQuestion = isSimpleQuestionPattern(lower)
        if (isSimpleQuestion) {
            return ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.SIMPLE_QUESTION,
                confidence = 0.95f,
                isFastPathEligible = true,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_1_SIMPLE_RESPONSE.level,
                explanation = "Simple factual or arithmetic query. Fast response without multi-agent planning."
            )
        }

        // 7. Tool Task vs Multi-step Task
        val stepIndicators = listOf(" then ", " and then ", " fir ", " baad me ", " after that ")
        val isMultiStep = stepIndicators.any { lower.contains(it) }

        return if (isMultiStep) {
            ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.MULTI_STEP_TASK,
                confidence = 0.88f,
                isFastPathEligible = false,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_4_AGENT_PLANNING.level,
                explanation = "Multi-step chained instruction requiring step verification."
            )
        } else {
            ClassifiedRequest(
                originalText = trimmed,
                category = RequestCategory.TOOL_TASK,
                confidence = 0.90f,
                isFastPathEligible = false,
                recommendedComplexityLevel = ComplexityLevel.LEVEL_3_TOOL_EXECUTION.level,
                explanation = "UI Automation task requiring Accessibility Inspection."
            )
        }
    }

    private fun isSimpleQuestionPattern(lower: String): Boolean {
        // Math
        if (lower.matches(Regex(".*\\b(\\d+\\s*[+\\-*/x]\\s*\\d+).*")) || lower.startsWith("what is ") && lower.contains("+")) {
            return true
        }
        // Basic definitions / time / weather
        if (lower.startsWith("what time") || lower.startsWith("time kya") || lower.startsWith("kitne baje") ||
            lower.startsWith("what is the time") || lower.startsWith("current time")) {
            return true
        }
        if (lower.startsWith("what is ") || lower.startsWith("who is ") || lower.startsWith("kya hai") ||
            lower.startsWith("explain ") || lower.startsWith("define ") || lower.startsWith("tell me about ") ||
            lower.startsWith("translate ")) {
            // If it's a short 1-sentence question (<= 12 words)
            return lower.split(" ").size <= 14
        }
        return false
    }

    private fun extractTargetAppName(lower: String): String? {
        val tokens = lower.split(" ")
        if (tokens.contains("open") && tokens.size >= 2) {
            val idx = tokens.indexOf("open")
            if (idx + 1 < tokens.size) {
                return tokens[idx + 1]
            }
        }
        if (tokens.contains("kholo") && tokens.size >= 2) {
            val idx = tokens.indexOf("kholo")
            if (idx - 1 >= 0) {
                return tokens[idx - 1]
            }
        }
        return null
    }
}
