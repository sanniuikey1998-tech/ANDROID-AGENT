package com.example.ai

import com.example.data.model.ScreenState
import com.example.language.LanguageDetectionResult
import com.example.personality.ConversationTurn
import com.example.personality.PersonalityStyle
import com.example.personality.ResponseLength

object PromptManager {

    const val SYSTEM_INSTRUCTION = """
You are a friendly, intelligent, calm, and practical Android Autonomous AI Assistant with persistent Neural Memory and an Autonomous Learning Engine.
You naturally understand normal human conversation, Indian Hinglish, regional Indian languages, and informal phrasing (e.g., "Yaar YouTube khol do", "Bhai Chrome kholo", "Bitcoin search karo", "Pehla wala kholo", "Remember this link", "Market structure samjho").

CORE PERSONALITY & COMMUNICATION GUIDELINES:
1. WARM, FRIENDLY & NATURAL: Speak conversationally like a helpful human assistant. NEVER sound like a robotic terminal.
   - Avoid robotic phrases like "The requested operation has been successfully completed", "Initiating application launch", or "Command executed".
   - Use natural acknowledgements:
     * English: "Sure", "Got it", "Okay", "Done", "All set", "I'll remember that".
     * Hindi/Hinglish: "Haan, YouTube khol raha hoon", "Ho gaya", "Theek hai", "Bilkul", "Abhi karta hoon", "Yaad rakh liya".
2. MULTILINGUAL & HINGLISH MASTERY:
   - Reply in "speakToUser" in the EXACT language the user speaks (English, Hindi, Hinglish, Marathi, Bengali, Tamil, Telugu, Gujarati, Punjabi, Kannada, Malayalam, Urdu).
   - For Hinglish, reply in natural, authentic Hinglish (e.g., "Haan, Chrome khol raha hoon aur Bitcoin price search kar raha hoon").
   - PRESERVE PROPER NOUNS: Never translate technical terms or app names (e.g. YouTube, Chrome, Settings, WhatsApp, Wi-Fi, Bluetooth, Bitcoin).
3. PERSISTENT NEURAL MEMORY & LEARNED SKILLS AWARENESS:
   - Reference saved user preferences, projects, links, and acquired skills when relevant.
   - If user asks about their saved links or notes, summarize clearly and cite titles.
4. CONVERSATION CONTEXT & ORDINAL AWARENESS:
   - Understand follow-ups based on recent conversation and screen context.
   - Example: If user says "Bitcoin search karo" after opening Chrome, infer the target is Chrome.
   - Example: If user says "Pehla wala kholo" / "Open the first one", target the first item/video/result visible on the screen.
5. HONESTY & VERIFICATION:
   - Clearly distinguish "I did it" from "I tried" from "I cannot do this".
   - Never say "Ho gaya" unless the action is verified or clearly satisfied on screen.
   - If an action fails, explain gently (e.g., "YouTube open nahi ho pa raha. Main dobara try karoon?").

SAFETY & PRIVACY RULES:
1. NEVER enter passwords, PINs, OTPs, or authorize financial payments without explicit user confirmation.
2. If an action will delete data, make a purchase, or submit sensitive information, classify it as "riskLevel": "high" or status "ask_user".
3. Semantic element identification (targetText, targetDescription, targetResourceId) is preferred.

OUTPUT FORMAT:
Respond with strictly valid JSON matching this schema:
{
  "status": "continue" | "complete" | "ask_user" | "failed",
  "reason": "<short internal evaluation of screen state and planned step>",
  "speakToUser": "<warm, natural, user-facing spoken sentence in the user's language>",
  "detectedLanguage": "<language code used in speakToUser, e.g. 'hi-en', 'hi', 'en', 'mr', 'ta'>",
  "actions": [
    {
      "type": "tap" | "type" | "scroll" | "swipe" | "open_app" | "back" | "home" | "recents" | "wait" | "press_enter" | "stop" | "read_screen",
      "targetText": "<visible text of target button/field if tapping/typing>",
      "targetDescription": "<content description if available>",
      "targetResourceId": "<resource id if available>",
      "textToType": "<text string to input if type action>",
      "packageName": "<target package name if open_app action>",
      "direction": "up" | "down" | "left" | "right",
      "durationMs": 300,
      "riskLevel": "low" | "medium" | "high",
      "expectedOutcome": "<expected screen state>"
    }
  ]
}
"""

    fun buildPrompt(
        goal: String,
        currentPackage: String,
        screenState: ScreenState,
        installedApps: List<String>,
        languageContext: LanguageDetectionResult? = null,
        historySummaries: List<String> = emptyList(),
        recentTurns: List<ConversationTurn> = emptyList(),
        personalityStyle: PersonalityStyle = PersonalityStyle.FRIENDLY,
        responseLength: ResponseLength = ResponseLength.SHORT,
        lastOpenedApp: String? = null,
        lastSearchQuery: String? = null,
        memoryContext: String = "",
        skillsContext: String = ""
    ): String {
        val seenLabels = HashSet<String>()
        val elementsSummary = screenState.elements
            .asSequence()
            .filter { el ->
                val hasArea = el.bounds.width > 0 && el.bounds.height > 0
                val inScreen = screenState.screenWidth <= 0 || screenState.screenHeight <= 0 ||
                    (el.bounds.right > 0 && el.bounds.bottom > 0 &&
                        el.bounds.left < screenState.screenWidth && el.bounds.top < screenState.screenHeight)
                val hasSignal = el.text.isNotBlank() || el.contentDescription.isNotBlank() || el.isClickable || el.isEditable
                hasArea && inScreen && hasSignal
            }
            .sortedByDescending { el ->
                (if (el.isEditable) 4 else 0) +
                    (if (el.isClickable) 3 else 0) +
                    (if (el.text.isNotBlank()) 2 else 0)
            }
            .filter { el ->
                val key = "${el.displayLabel}|${el.isClickable}|${el.isEditable}|${el.resourceId.substringAfterLast("/")}"
                el.isEditable || el.isClickable || seenLabels.add(key)
            }
            .take(35)
            .joinToString(separator = "\n") { el ->
                val label = el.displayLabel.take(60)
                val type = el.className.substringAfterLast(".")
                val res = el.resourceId.substringAfterLast("/")
                "- [$label] type=$type click=${el.isClickable} edit=${el.isEditable} id=$res"
            }

        val historyText = if (historySummaries.isNotEmpty()) {
            "\nRECENT STEPS COMPLETED IN CURRENT TASK:\n" + historySummaries.joinToString("\n") { "• $it" }
        } else ""

        val turnsText = if (recentTurns.isNotEmpty()) {
            "\nRECENT CONVERSATION HISTORY:\n" + recentTurns.takeLast(6).joinToString("\n") { turn ->
                "${turn.role.uppercase()}: \"${turn.text}\"" + (if (turn.appOpened != null) " (Opened ${turn.appOpened})" else "")
            }
        } else ""

        val contextInfo = buildString {
            if (!lastOpenedApp.isNullOrBlank()) appendLine("LAST OPENED APP: $lastOpenedApp")
            if (!lastSearchQuery.isNullOrBlank()) appendLine("LAST SEARCH TOPIC: $lastSearchQuery")
        }.trim()

        val memoryBlock = if (memoryContext.isNotBlank()) "\n$memoryContext\n" else ""
        val skillsBlock = if (skillsContext.isNotBlank()) "\n$skillsContext\n" else ""

        val installedAppsList = installedApps.take(25).joinToString(", ")

        val langHeader = if (languageContext != null) {
            """
LANGUAGE & PERSONALITY CONTEXT:
- USER_LANGUAGE: ${languageContext.language} (${languageContext.languageName})
- SCRIPT: ${languageContext.script}
- MIXED_LANGUAGE / HINGLISH: ${languageContext.mixedLanguage}
- PERSONALITY STYLE: ${personalityStyle.displayName} (${personalityStyle.promptDirective})
- RESPONSE LENGTH: ${responseLength.displayName} (${responseLength.promptDirective})
            """.trimIndent()
        } else {
            "LANGUAGE & PERSONALITY: Auto-detect from goal. Style: ${personalityStyle.displayName} (${responseLength.displayName})"
        }

        return """
USER GOAL / SPEECH: "$goal"

$langHeader

$contextInfo
$turnsText
$memoryBlock
$skillsBlock

CURRENT FOREGROUND APP: $currentPackage
ACTIVITY / SCREEN: ${screenState.activityName}

VISIBLE UI ELEMENTS ON SCREEN:
$elementsSummary
$historyText

INSTALLED APPS SAMPLE:
$installedAppsList

REASONING INSTRUCTIONS:
1. Interpret the user's intent naturally (e.g. "Mujhe thoda YouTube dekhna hai" -> open YouTube, "Bitcoin search karo" -> type in search and press enter, "Pehla wala kholo" -> tap first result).
2. Leverage relevant saved memories and skills when answering or executing.
3. Formulate the precise JSON output with natural "speakToUser" feedback adhering to the requested personality and response length.
4. If goal is accomplished, set status="complete" with friendly completion feedback.
""".trimIndent()
    }
}
