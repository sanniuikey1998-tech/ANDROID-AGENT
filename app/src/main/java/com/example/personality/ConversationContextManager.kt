package com.example.personality

import android.util.Log
import com.example.language.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class ConversationContextManager {

    private val turns = ArrayDeque<ConversationTurn>(15)

    private val _personalityStyle = MutableStateFlow(PersonalityStyle.FRIENDLY)
    val personalityStyle: StateFlow<PersonalityStyle> = _personalityStyle.asStateFlow()

    private val _responseLength = MutableStateFlow(ResponseLength.SHORT)
    val responseLength: StateFlow<ResponseLength> = _responseLength.asStateFlow()

    var lastOpenedApp: String? = null
        private set

    var lastSearchQuery: String? = null
        private set

    var lastObservedScreenContext: String? = null
        private set

    fun setPersonality(style: PersonalityStyle) {
        _personalityStyle.value = style
        Log.d(TAG, "Personality set to: ${style.displayName}")
    }

    fun setPersonalityStyle(style: PersonalityStyle) = setPersonality(style)

    fun setLastOpenedApp(app: String?) {
        lastOpenedApp = app
    }

    fun setLastSearchQuery(query: String?) {
        lastSearchQuery = query
    }

    fun setLastObservedScreenContext(context: String?) {
        lastObservedScreenContext = context
    }

    fun setResponseLength(length: ResponseLength) {
        _responseLength.value = length
        Log.d(TAG, "Response length set to: ${length.displayName}")
    }

    fun recordUserTurn(text: String) {
        synchronized(turns) {
            turns.addLast(ConversationTurn(role = "user", text = text))
            if (turns.size > 15) turns.removeFirst()
        }
    }

    fun recordAssistantTurn(text: String, actionSummary: String? = null, appOpened: String? = null) {
        if (appOpened != null) {
            lastOpenedApp = appOpened
        }
        synchronized(turns) {
            turns.addLast(
                ConversationTurn(
                    role = "assistant",
                    text = text,
                    actionSummary = actionSummary,
                    appOpened = appOpened
                )
            )
            if (turns.size > 15) turns.removeFirst()
        }
    }

    fun updateScreenContext(app: String?, query: String?, screenSummary: String?) {
        if (!app.isNullOrBlank()) lastOpenedApp = app
        if (!query.isNullOrBlank()) lastSearchQuery = query
        if (!screenSummary.isNullOrBlank()) lastObservedScreenContext = screenSummary
    }

    fun getRecentTurns(limit: Int = 15): List<ConversationTurn> = synchronized(turns) {
        turns.takeLast(limit)
    }

    fun getNaturalAcknowledgement(goal: String, language: String, actionDescription: String? = null): String =
        getStartingAcknowledgement(goal, language)

    /**
     * Checks if the incoming user speech is an interruption or cancellation command.
     */
    fun isInterruption(rawText: String): Boolean {
        val lower = rawText.lowercase().trim()
        val interruptKeywords = listOf(
            "ruko", "ruk jao", "stop", "cancel", "chup", "bas", "wait", "hold on",
            "thahar jao", "band karo", "rok do", "don't do that", "mat karo", "abort"
        )
        return interruptKeywords.any { lower == it || lower.startsWith("$it ") || lower.endsWith(" $it") }
    }

    /**
     * Detects user emotional state / tone to provide friendly, humanized response tailoring.
     */
    fun detectUserTone(rawText: String): String {
        val lower = rawText.lowercase().trim()
        return when {
            lower.contains("kuch nahi ho raha") || lower.contains("kaam nahi kar raha") ||
            lower.contains("gadbad") || lower.contains("problem") || lower.contains("error") ||
            lower.contains("irritat") || lower.contains("frustrat") || lower.contains("kyun nahi") -> "FRUSTRATED"

            lower.contains("badiya") || lower.contains("mast") || lower.contains("shabash") ||
            lower.contains("great") || lower.contains("awesome") || lower.contains("thanks") ||
            lower.contains("dhanyawad") || lower.contains("nice") || lower.contains("thank you") -> "HAPPY"

            lower.contains("samajh nahi") || lower.contains("kya karoon") || lower.contains("kya hai ye") ||
            lower.contains("confused") || lower.contains("kaise") || lower.contains("help") -> "CONFUSED"

            else -> "NEUTRAL"
        }
    }

    /**
     * Natural friendly acknowledgements based on user language, personality, and tone.
     */
    fun getStartingAcknowledgement(goal: String, langCode: String): String {
        val style = _personalityStyle.value
        val tone = detectUserTone(goal)
        val supported = SupportedLanguage.fromCode(langCode)

        // Emotionally supportive acknowledgements
        if (tone == "FRUSTRATED") {
            return when (supported) {
                SupportedLanguage.HINDI -> "हाँ, मैं समझ रहा हूँ। चलिए एक बार ठीक से चेक करते हैं।"
                SupportedLanguage.HINGLISH -> "Haan, samajh raha hoon. Chalo ek baar properly check karte hain."
                else -> "I understand. Let's get this sorted out for you."
            }
        }
        if (tone == "CONFUSED") {
            return when (supported) {
                SupportedLanguage.HINDI -> "कोई बात नहीं, मैं स्टेप बाई स्टेप करता हूँ।"
                SupportedLanguage.HINGLISH -> "Koi problem nahi, main step by step karta hoon."
                else -> "No worries, I'll take care of it step by step."
            }
        }

        if (style == PersonalityStyle.MINIMAL) {
            return when (supported) {
                SupportedLanguage.HINDI -> "हाँ।"
                SupportedLanguage.HINGLISH -> "Haan."
                SupportedLanguage.MARATHI -> "हो."
                else -> "Sure."
            }
        }

        if (style == PersonalityStyle.ENERGETIC) {
            return when (supported) {
                SupportedLanguage.HINDI -> "बिल्कुल, अभी करता हूँ!"
                SupportedLanguage.HINGLISH -> "Bilkul, abhi karta hoon!"
                SupportedLanguage.MARATHI -> "नक्कीच, लगेच करतो!"
                else -> "Absolutely, on it right away!"
            }
        }

        // Friendly / Casual Default
        return when (supported) {
            SupportedLanguage.HINDI -> "हाँ, बिल्कुल।"
            SupportedLanguage.HINGLISH -> "Haan, theek hai."
            SupportedLanguage.MARATHI -> "हो, करतो."
            SupportedLanguage.BENGALI -> "হ্যাঁ, নিশ্চয়।"
            SupportedLanguage.TAMIL -> "நிச்சயமாக, செய்கிறேன்."
            SupportedLanguage.TELUGU -> "ఖచ్చితంగా, చేస్తాను."
            SupportedLanguage.GUJARATI -> "હા, ચોક્કસ કરું છું."
            SupportedLanguage.PUNJABI -> "ਹਾਂ, ਬਿਲਕੁਲ।"
            SupportedLanguage.KANNADA -> "ಖಂಡಿತ, ಮಾಡುತ್ತೇನೆ."
            SupportedLanguage.MALAYALAM -> "തീർച്ചയായും, ചെയ്യുന്നു."
            SupportedLanguage.URDU -> "ہاں، بالکل کرتا ہوں۔"
            SupportedLanguage.ENGLISH -> "Sure, right away."
        }
    }

    fun getInterruptionResponse(langCode: String): String = when (SupportedLanguage.fromCode(langCode)) {
        SupportedLanguage.HINDI -> "ठीक है, रोक दिया।"
        SupportedLanguage.HINGLISH -> "Okay, rok diya."
        SupportedLanguage.MARATHI -> "ठीक आहे, थांबवले."
        SupportedLanguage.BENGALI -> "ঠিক আছে, থামিয়ে দিলাম।"
        SupportedLanguage.TAMIL -> "சரி, நிறுத்திவிட்டேன்."
        SupportedLanguage.TELUGU -> "సరే, ఆపివేశాను."
        SupportedLanguage.GUJARATI -> "ઠીક છે, રોકી દીધું."
        SupportedLanguage.PUNJABI -> "ਠੀਕ ਹੈ, ਰੋਕ ਦਿੱਤਾ।"
        SupportedLanguage.KANNADA -> "ಸರಿ, ನಿಲ್ಲಿಸಲಾಗಿದೆ."
        SupportedLanguage.MALAYALAM -> "ശരി, നിർത്തി."
        SupportedLanguage.URDU -> "ٹھیک ہے، روک دیا۔"
        SupportedLanguage.ENGLISH -> "Okay, stopped."
    }

    fun getNaturalErrorMessage(technicalError: String, langCode: String): String {
        val lower = technicalError.lowercase(Locale.ROOT)
        val supported = SupportedLanguage.fromCode(langCode)

        return when {
            lower.contains("429") || lower.contains("busy") || lower.contains("quota") || lower.contains("rate limit") -> {
                when (supported) {
                    SupportedLanguage.HINDI -> "AI सर्विस अभी थोड़ी व्यस्त है। एक मिनट, मैं दोबारा कोशिश करता हूँ।"
                    SupportedLanguage.HINGLISH -> "AI service abhi thodi busy hai. Ek moment, main dobara try karta hoon."
                    SupportedLanguage.MARATHI -> "AI सेवा व्यस्त आहे, मी पुन्हा प्रयत्न करतो."
                    else -> "The AI service is a bit busy right now. Let me try again in a moment."
                }
            }
            lower.contains("speech") || lower.contains("mic") || lower.contains("recognizer") || lower.contains("audio") -> {
                when (supported) {
                    SupportedLanguage.HINDI -> "माइक में थोड़ी समस्या आई। मैं दोबारा कनेक्ट कर रहा हूँ।"
                    SupportedLanguage.HINGLISH -> "Mic mein thodi problem aa gayi. Main dobara connect kar raha hoon."
                    SupportedLanguage.MARATHI -> "माईकमध्ये अडचण आली, पुन्हा कनेक्ट करतो आहे."
                    else -> "Had a slight microphone issue. Reconnecting now."
                }
            }
            lower.contains("network") || lower.contains("connect") || lower.contains("internet") -> {
                when (supported) {
                    SupportedLanguage.HINDI -> "इंटरनेट कनेक्शन में थोड़ी रुकावट आ रही है।"
                    SupportedLanguage.HINGLISH -> "Internet connection mein thodi dikkat aa rahi hai."
                    SupportedLanguage.MARATHI -> "इंटरनेट कनेक्शनमध्ये समस्या येत आहे."
                    else -> "Having trouble reaching the internet. Please check your connection."
                }
            }
            else -> {
                when (supported) {
                    SupportedLanguage.HINDI -> "यह पूरा नहीं हो सका। क्या मैं दोबारा कोशिश करूँ?"
                    SupportedLanguage.HINGLISH -> "Yeh abhi open/complete nahi ho pa raha. Main dobara try karoon?"
                    SupportedLanguage.MARATHI -> "हे पूर्ण होऊ शकले नाही. मी पुन्हा प्रयत्न करू का?"
                    else -> "Couldn't complete this action right now. Would you like me to try again?"
                }
            }
        }
    }

    fun getNaturalCompletionMessage(
        goal: String,
        actionCount: Int,
        langCode: String,
        targetApp: String? = null
    ): String {
        val style = _personalityStyle.value
        val len = _responseLength.value
        val supported = SupportedLanguage.fromCode(langCode)

        if (len == ResponseLength.SHORT || style == PersonalityStyle.MINIMAL) {
            return when (supported) {
                SupportedLanguage.HINDI -> "हो गया।"
                SupportedLanguage.HINGLISH -> "Ho gaya."
                SupportedLanguage.MARATHI -> "झाले."
                SupportedLanguage.BENGALI -> "হয়ে গেছে।"
                SupportedLanguage.TAMIL -> "முடிந்தது."
                SupportedLanguage.TELUGU -> "అయిపోయింది."
                SupportedLanguage.GUJARATI -> "થઈ ગયું."
                SupportedLanguage.PUNJABI -> "ਹੋ ਗਿਆ।"
                SupportedLanguage.KANNADA -> "ಆಗಿದೆ."
                SupportedLanguage.MALAYALAM -> "കഴിഞ്ഞു."
                SupportedLanguage.URDU -> "ہو گیا۔"
                SupportedLanguage.ENGLISH -> "Done."
            }
        }

        // Normal / Detailed
        val appName = targetApp ?: lastOpenedApp
        if (appName != null && actionCount <= 2) {
            return when (supported) {
                SupportedLanguage.HINDI -> "हो गया, $appName खोल दिया।"
                SupportedLanguage.HINGLISH -> "Done, $appName open kar diya."
                SupportedLanguage.MARATHI -> "झाले, $appName उघडले आहे."
                else -> "Done, opened $appName."
            }
        }

        return when (supported) {
            SupportedLanguage.HINDI -> "हो गया, कार्य पूरा कर दिया।"
            SupportedLanguage.HINGLISH -> "Ho gaya, task complete kar diya."
            SupportedLanguage.MARATHI -> "झाले, कार्य पूर्ण केले."
            else -> "All set, task completed."
        }
    }

    fun reset() {
        turns.clear()
        lastOpenedApp = null
        lastSearchQuery = null
        lastObservedScreenContext = null
    }

    companion object {
        private const val TAG = "ContextManager"
    }
}
