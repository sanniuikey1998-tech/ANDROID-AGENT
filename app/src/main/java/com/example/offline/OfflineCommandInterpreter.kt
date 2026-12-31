package com.example.offline

import com.example.ai.AgentStepDecision
import com.example.ai.RawActionPayload
import com.example.discovery.AppDiscoveryManager
import com.example.language.LanguageDetector
import com.example.language.MultilingualPhrases
import com.example.language.SupportedLanguage

class OfflineCommandInterpreter(
    private val appDiscoveryManager: AppDiscoveryManager,
    private val languageDetector: LanguageDetector = LanguageDetector()
) {

    fun interpret(command: String): AgentStepDecision? {
        val raw = command.trim()
        // Clean leading colloquial greetings like "bhai", "yaar", "hey", "please", "arre"
        val lower = raw.lowercase()
            .replace(Regex("""^(?:bhai|yaar|arre|hey|please|kripya|sun|suno)\s+"""), "")
            .trim()

        val langResult = languageDetector.detectLanguage(command)
        val langCode = langResult.language
        val supported = SupportedLanguage.fromCode(langCode)

        // 1. Navigation / Global actions (Back)
        val backCommands = listOf(
            "go back", "back", "piche jao", "peeche jao", "wapas jao", "peeche chalo",
            "मागे जा", "पीछे जाओ", "वापस जाओ", "পিছনে যান", "பின்செல்", "వెనక్కి వెళ్ళు", "પાછા જાઓ"
        )
        if (backCommands.any { lower == it || lower.startsWith(it) }) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "पीछे जा रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Theek hai, peeche ja raha hoon."
                SupportedLanguage.MARATHI -> "हो, मागे जात आहे."
                else -> "Going back."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Go back",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "back", expectedOutcome = "Navigates back"))
            )
        }

        // Home
        val homeCommands = listOf(
            "go home", "home", "home screen", "ghar jao", "home jao",
            "होम स्क्रीन", "घर जाओ", "হোমে যান", "முகப்புக்கு செல்", "హోమ్‌కి వెళ్ళు", "હોમ પર જાઓ"
        )
        if (homeCommands.any { lower == it || lower.startsWith(it) }) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "होम स्क्रीन पर जा रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Haan, home screen pe chalte hain."
                SupportedLanguage.MARATHI -> "हो, होम स्क्रीनवर जात आहे."
                else -> "Going to home screen."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Go home",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "home", expectedOutcome = "Returns home"))
            )
        }

        // Recent Apps
        val recentCommands = listOf(
            "recents", "recent apps", "multitasking", "recent screen", "recents kholo",
            "हाल के ऐप्स", "ರೀಸೆಂಟ್ಸ್", "రీసెంట్ యాప్స్"
        )
        if (recentCommands.any { lower == it || lower.contains(it) }) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "हाल के ऐप्स दिखा रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Haan, recent apps dikha raha hoon."
                SupportedLanguage.MARATHI -> "अलीकडील ॲप्स दाखवत आहे."
                SupportedLanguage.TAMIL -> "சமீபத்திய பயன்பாடுகள் காட்டப்படுகின்றன."
                SupportedLanguage.TELUGU -> "ఇటీవలి యాప్‌లు చూపబడుతున్నాయి."
                else -> "Showing recent apps."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Recent apps",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "recents", expectedOutcome = "Opens recent apps overview"))
            )
        }

        // 2. Scroll actions
        if (lower.contains("scroll down") || lower.contains("niche scroll") || lower.contains("neeche scroll") || lower.contains("खाली स्क्रोल") || lower.contains("नीचे स्क्रॉल")) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "नीचे स्क्रॉल कर रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Theek hai, neeche scroll karta hoon."
                SupportedLanguage.MARATHI -> "खाली स्क्रोल करत आहे."
                else -> "Scrolling down."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Scroll down",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "scroll", direction = "down", expectedOutcome = "Scrolls content down"))
            )
        }

        if (lower.contains("scroll up") || lower.contains("upar scroll") || lower.contains("वर स्क्रोल") || lower.contains("ऊपर स्क्रॉल")) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "ऊपर स्क्रॉल कर रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Theek hai, upar scroll karta hoon."
                SupportedLanguage.MARATHI -> "वर स्क्रोल करत आहे."
                else -> "Scrolling up."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Scroll up",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "scroll", direction = "up", expectedOutcome = "Scrolls content up"))
            )
        }

        // 3. Stop / Cancel
        val stopCommands = listOf("stop", "cancel", "pause", "wait", "ruko", "ruk jao", "band karo", "थांबा", "रोको", "रुक जाओ", "நிறுத்து", "ఆపు")
        if (stopCommands.any { lower == it || lower.startsWith(it) }) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "ठीक है, रोक दिया।"
                SupportedLanguage.HINGLISH -> "Okay, rok diya."
                SupportedLanguage.MARATHI -> "ठीक आहे, थांबवले."
                else -> "Okay, stopped."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Stop agent",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "stop", expectedOutcome = "Stops active execution"))
            )
        }

        // 4. Read screen
        if (lower.contains("read screen") || lower.contains("what's on my screen") || lower.contains("screen pe kya hai") || lower.contains("ye kya hai screen pe") || lower.contains("screen padho") || lower.contains("स्क्रीन पर क्या है") || lower.contains("स्क्रीन वाचा")) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "स्क्रीन पर दिखाई दे रहे मुख्य घटक देख रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Screen ke elements check kar raha hoon."
                SupportedLanguage.MARATHI -> "स्क्रीनवरील घटक तपासत आहे."
                SupportedLanguage.TAMIL -> "திரையில் உள்ளவற்றை வாசிக்கிறேன்."
                SupportedLanguage.TELUGU -> "స్క్రీన్‌పై ఉన్న అంశాలను చదువుతున్నాను."
                else -> "Checking the elements currently visible on your screen."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Read screen",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(RawActionPayload(type = "read_screen", expectedOutcome = "Reads screen contents"))
            )
        }

        // 5. Open app (English, Hindi/Hinglish, Marathi, Bengali, Tamil, Telugu, Gujarati, etc.)
        // Supports: "YouTube kholo", "Yaar YouTube khol do", "Mujhe thoda YouTube dekhna hai", "Open Chrome", "Settings mein jao"
        val openPatterns = listOf(
            Regex("""(?:open|launch|start)\s+([a-zA-Z0-9\s]+)"""),
            Regex("""([a-zA-Z0-9\s]+)\s+(?:kholo|khol do|kholna|khol|open karo|chalao)"""),
            Regex("""(?:mujhe|thoda|zara)?\s*([a-zA-Z0-9\s]+)\s+(?:dekhna hai|chalana hai|kholna hai)"""),
            Regex("""([a-zA-Z0-9\s]+)\s+mein\s+jao"""),
            Regex("""([a-zA-Z0-9\s]+)\s+(?:खोलो|उघडा|খুলুন|திற|తెరవండి|ખોલો)"""),
            Regex("""(?:खोलो|उघडा|খুলুন|திற)\s+([a-zA-Z0-9\s]+)""")
        )

        for (pattern in openPatterns) {
            val match = pattern.find(lower)
            if (match != null) {
                val appName = match.groupValues[1].trim()
                val pkg = appDiscoveryManager.findPackageForQuery(appName)
                if (pkg != null) {
                    val reply = when (supported) {
                        SupportedLanguage.HINDI -> "हाँ, $appName खोल रहा हूँ।"
                        SupportedLanguage.HINGLISH -> "Haan, $appName khol raha hoon."
                        SupportedLanguage.MARATHI -> "हो, $appName उघडत आहे."
                        SupportedLanguage.BENGALI -> "হ্যাঁ, $appName খুলছি।"
                        SupportedLanguage.TAMIL -> "ஆம், $appName திறக்கப்படுகிறது."
                        SupportedLanguage.TELUGU -> "అవును, $appName తెరుస్తున్నాను."
                        SupportedLanguage.GUJARATI -> "હા, $appName ખોલી રહ્યો છું."
                        SupportedLanguage.PUNJABI -> "ਹਾਂ, $appName ਖੋਲ੍ਹ ਰਿਹਾ ਹਾਂ।"
                        SupportedLanguage.KANNADA -> "ಹೌದು, $appName ತೆರೆಯಲಾಗುತ್ತಿದೆ."
                        SupportedLanguage.MALAYALAM -> "അതെ, $appName തുറക്കുന്നു."
                        SupportedLanguage.URDU -> "ہاں، $appName کھول رہا ہوں۔"
                        SupportedLanguage.ENGLISH -> "Sure, opening $appName."
                    }
                    return AgentStepDecision(
                        status = "continue",
                        reason = "Offline interpreter: Launch app $appName ($pkg)",
                        speakToUser = reply,
                        detectedLanguage = langCode,
                        actions = listOf(
                            RawActionPayload(
                                type = "open_app",
                                packageName = pkg,
                                targetText = appName,
                                expectedOutcome = "$appName opens"
                            )
                        )
                    )
                }
            }
        }

        // Offline Scroll / Swipe Commands
        val scrollDirection = when {
            lower.contains("scroll down") || lower.contains("neeche scroll") || lower.contains("niche scroll") -> "down"
            lower.contains("scroll up") || lower.contains("upar scroll") || lower.contains("oopar scroll") -> "up"
            lower.contains("swipe left") || lower.contains("baayein swipe") -> "left"
            lower.contains("swipe right") || lower.contains("daayein swipe") -> "right"
            else -> null
        }
        if (scrollDirection != null) {
            val reply = when (supported) {
                SupportedLanguage.HINDI -> "स्क्रीन स्क्रॉल कर रहा हूँ।"
                SupportedLanguage.HINGLISH -> "Theek hai, $scrollDirection scroll kar raha hoon."
                else -> "Scrolling $scrollDirection."
            }
            return AgentStepDecision(
                status = "complete",
                reason = "Offline interpreter: Scroll $scrollDirection",
                speakToUser = reply,
                detectedLanguage = langCode,
                actions = listOf(
                    RawActionPayload(
                        type = "scroll",
                        direction = scrollDirection,
                        expectedOutcome = "Screen scrolls $scrollDirection"
                    )
                )
            )
        }

        return null
    }
}
