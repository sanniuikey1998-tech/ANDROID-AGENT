package com.example.language

import java.util.Locale

enum class SupportedLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val scriptName: String,
    val primaryLocale: Locale,
    val fallbackLocales: List<Locale> = emptyList()
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        scriptName = "Latin",
        primaryLocale = Locale.forLanguageTag("en-US"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.ENGLISH)
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeName = "हिन्दी",
        scriptName = "Devanagari",
        primaryLocale = Locale.forLanguageTag("hi-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.US)
    ),
    HINGLISH(
        code = "hi-en",
        displayName = "Hinglish",
        nativeName = "Hinglish (हिंग्लिश)",
        scriptName = "Latin / Mixed",
        primaryLocale = Locale.forLanguageTag("hi-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.forLanguageTag("hi-IN"), Locale.US)
    ),
    MARATHI(
        code = "mr",
        displayName = "Marathi",
        nativeName = "मराठी",
        scriptName = "Devanagari",
        primaryLocale = Locale.forLanguageTag("mr-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("en-IN"), Locale.US)
    ),
    BENGALI(
        code = "bn",
        displayName = "Bengali",
        nativeName = "বাংলা",
        scriptName = "Bengali",
        primaryLocale = Locale.forLanguageTag("bn-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("en-IN"), Locale.US)
    ),
    TAMIL(
        code = "ta",
        displayName = "Tamil",
        nativeName = "தமிழ்",
        scriptName = "Tamil",
        primaryLocale = Locale.forLanguageTag("ta-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.forLanguageTag("hi-IN"), Locale.US)
    ),
    TELUGU(
        code = "te",
        displayName = "Telugu",
        nativeName = "తెలుగు",
        scriptName = "Telugu",
        primaryLocale = Locale.forLanguageTag("te-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.forLanguageTag("hi-IN"), Locale.US)
    ),
    GUJARATI(
        code = "gu",
        displayName = "Gujarati",
        nativeName = "ગુજરાતી",
        scriptName = "Gujarati",
        primaryLocale = Locale.forLanguageTag("gu-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("en-IN"), Locale.US)
    ),
    PUNJABI(
        code = "pa",
        displayName = "Punjabi",
        nativeName = "ਪੰਜਾਬੀ",
        scriptName = "Gurmukhi",
        primaryLocale = Locale.forLanguageTag("pa-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("en-IN"), Locale.US)
    ),
    KANNADA(
        code = "kn",
        displayName = "Kannada",
        nativeName = "ಕನ್ನಡ",
        scriptName = "Kannada",
        primaryLocale = Locale.forLanguageTag("kn-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.forLanguageTag("hi-IN"), Locale.US)
    ),
    MALAYALAM(
        code = "ml",
        displayName = "Malayalam",
        nativeName = "മലയാളം",
        scriptName = "Malayalam",
        primaryLocale = Locale.forLanguageTag("ml-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("en-IN"), Locale.forLanguageTag("hi-IN"), Locale.US)
    ),
    URDU(
        code = "ur",
        displayName = "Urdu",
        nativeName = "اردو",
        scriptName = "Arabic / Perso-Arabic",
        primaryLocale = Locale.forLanguageTag("ur-IN"),
        fallbackLocales = listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("en-IN"), Locale.US)
    );

    companion object {
        fun fromCode(code: String): SupportedLanguage {
            val normalized = code.lowercase().trim()
            return when {
                normalized == "hi-en" || normalized == "hinglish" -> HINGLISH
                normalized.startsWith("hi") -> HINDI
                normalized.startsWith("mr") -> MARATHI
                normalized.startsWith("bn") -> BENGALI
                normalized.startsWith("ta") -> TAMIL
                normalized.startsWith("te") -> TELUGU
                normalized.startsWith("gu") -> GUJARATI
                normalized.startsWith("pa") -> PUNJABI
                normalized.startsWith("kn") -> KANNADA
                normalized.startsWith("ml") -> MALAYALAM
                normalized.startsWith("ur") -> URDU
                else -> ENGLISH
            }
        }
    }
}

data class LanguageDetectionResult(
    val language: String,
    val languageName: String,
    val script: String,
    val confidence: Float,
    val mixedLanguage: Boolean
) {
    companion object {
        fun default(): LanguageDetectionResult = LanguageDetectionResult(
            language = "en",
            languageName = "English",
            script = "Latin",
            confidence = 1.0f,
            mixedLanguage = false
        )
    }
}

enum class ResponseLanguageMode(val displayName: String, val languageCode: String) {
    AUTO("Auto-Detect (Recommended)", "auto"),
    ENGLISH("Always English", "en"),
    HINDI("Always Hindi (हिन्दी)", "hi"),
    HINGLISH("Always Hinglish", "hi-en"),
    MARATHI("Always Marathi (मराठी)", "mr"),
    BENGALI("Always Bengali (বাংলা)", "bn"),
    TAMIL("Always Tamil (தமிழ்)", "ta"),
    TELUGU("Always Telugu (తెలుగు)", "te"),
    GUJARATI("Always Gujarati (ગુજરાતી)", "gu"),
    PUNJABI("Always Punjabi (ਪੰਜਾਬੀ)", "pa"),
    KANNADA("Always Kannada (ಕನ್ನಡ)", "kn"),
    MALAYALAM("Always Malayalam (മലയാളം)", "ml"),
    URDU("Always Urdu (اردو)", "ur");

    companion object {
        fun fromLanguageCode(code: String): ResponseLanguageMode {
            return entries.firstOrNull { it.languageCode.equals(code, ignoreCase = true) } ?: AUTO
        }
    }
}
