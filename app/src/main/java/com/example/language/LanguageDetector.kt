package com.example.language

class LanguageDetector(
    private val memory: ConversationLanguageMemory = ConversationLanguageMemory()
) {

    companion object {
        // Unicode character block regexes
        private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]")
        private val BENGALI_REGEX = Regex("[\\u0980-\\u09FF]")
        private val GURMUKHI_PUNJABI_REGEX = Regex("[\\u0A00-\\u0A7F]")
        private val GUJARATI_REGEX = Regex("[\\u0A80-\\u0AFF]")
        private val TAMIL_REGEX = Regex("[\\u0B80-\\u0BFF]")
        private val TELUGU_REGEX = Regex("[\\u0C00-\\u0C7F]")
        private val KANNADA_REGEX = Regex("[\\u0C80-\\u0CFF]")
        private val MALAYALAM_REGEX = Regex("[\\u0D00-\\u0D7F]")
        private val ARABIC_URDU_REGEX = Regex("[\\u0600-\\u06FF\\u0750-\\u077F\\uFB50-\\uFDFF\\uFE70-\\uFEFF]")

        // Common Romanized Hinglish markers & n-grams
        private val HINGLISH_KEYWORDS = setOf(
            "kholo", "khol", "kholna", "khol do", "khol diya", "khol raha",
            "band", "band karo", "karo", "kardo", "kar do", "kar", "karna", "raha", "rahe", "rahi",
            "search", "chalao", "dikhao", "batao", "sunao", "padho", "likho", "bhejo",
            "mein", "me", "pe", "par", "ka", "ki", "ke", "ko", "se", "ne",
            "aur", "ya", "lekin", "bhi", "toh", "to", "bhi",
            "kya", "kyu", "kyun", "kaise", "kaha", "kahan", "kab", "kitna", "kaun",
            "hai", "hain", "tha", "the", "thi", "hoga", "hogi", "hoge", "hoon", "hun",
            "mera", "meri", "mere", "humara", "aapka", "tumhara", "iska", "uska",
            "jao", "aao", "ruk", "ruko", "ruk jao", "piche", "peeche", "aage", "upar", "niche", "neeche",
            "wapas", "theek", "thik", "shuru", "khatam", "mat", "nahi", "nahin", "na",
            "ab", "aaj", "kal", "abhi", "kripya", "jaldi", "dhire", "aawaz", "chahiye"
        )

        // Marathi-specific Devanagari words / tokens
        private val MARATHI_MARKERS = setOf(
            "आहे", "नाही", "करा", "करावे", "उघडा", "दाखवा", "सांगा", "माझे", "तुझे", "कसे", "कुठे", "केव्हा",
            "ugadha", "dakhva", "sang", "kara", "kashi", "kasa", "aahe", "aata", "madhe"
        )

        // Bengali Romanized markers
        private val BENGALI_ROMAN_MARKERS = setOf(
            "kholo", "dekhao", "bolo", "koro", "korun", "aache", "nei", "amake", "tomake", "kothay", "kemon"
        )

        // Tamil Romanized markers
        private val TAMIL_ROMAN_MARKERS = setOf(
            "thira", "pannu", "pannunga", "paaru", "solu", "vaasi", "anuppu", "moodu", "eppadi", "enga", "irukku"
        )

        // Telugu Romanized markers
        private val TELUGU_ROMAN_MARKERS = setOf(
            "teruvu", "cheyi", "chudu", "cheppu", "chadavandi", "pampu", "musiveyi", "ela", "ekkada", "undi"
        )
    }

    /**
     * Check if the user command is an explicit request to change language preference.
     * e.g., "Speak in Hindi", "Reply in English", "Hindi mein baat karo", "Auto language".
     */
    fun checkVoiceLanguageCommand(text: String): ResponseLanguageMode? {
        val lower = text.trim().lowercase()

        return when {
            lower.contains("auto language") || lower.contains("automatic language") || lower.contains("auto detect language") -> {
                ResponseLanguageMode.AUTO
            }
            lower.contains("reply in english") || lower.contains("speak in english") || lower.contains("speak english") || lower.contains("english mein bolo") -> {
                ResponseLanguageMode.ENGLISH
            }
            lower.contains("reply in hindi") || lower.contains("speak in hindi") || lower.contains("speak hindi") || lower.contains("hindi mein bolo") || lower.contains("hindi mein baat karo") || lower.contains("hindi me baat karo") -> {
                ResponseLanguageMode.HINDI
            }
            lower.contains("reply in hinglish") || lower.contains("speak in hinglish") || lower.contains("use hinglish") || lower.contains("hinglish mein bolo") -> {
                ResponseLanguageMode.HINGLISH
            }
            lower.contains("reply in marathi") || lower.contains("speak in marathi") || lower.contains("speak marathi") || lower.contains("marathi madhe bola") || lower.contains("marathi madhe sang") -> {
                ResponseLanguageMode.MARATHI
            }
            lower.contains("reply in tamil") || lower.contains("speak in tamil") || lower.contains("speak tamil") || lower.contains("tamilil pesu") -> {
                ResponseLanguageMode.TAMIL
            }
            lower.contains("reply in telugu") || lower.contains("speak in telugu") || lower.contains("speak telugu") || lower.contains("telugulo matladu") -> {
                ResponseLanguageMode.TELUGU
            }
            lower.contains("reply in bengali") || lower.contains("speak in bengali") || lower.contains("speak bengali") || lower.contains("banglay bolo") -> {
                ResponseLanguageMode.BENGALI
            }
            lower.contains("reply in gujarati") || lower.contains("speak in gujarati") || lower.contains("speak gujarati") || lower.contains("gujaratima bolo") -> {
                ResponseLanguageMode.GUJARATI
            }
            lower.contains("reply in punjabi") || lower.contains("speak in punjabi") || lower.contains("speak punjabi") || lower.contains("punjabi vich bolo") -> {
                ResponseLanguageMode.PUNJABI
            }
            lower.contains("reply in kannada") || lower.contains("speak in kannada") || lower.contains("speak kannada") || lower.contains("kannadadalli mathadi") -> {
                ResponseLanguageMode.KANNADA
            }
            lower.contains("reply in malayalam") || lower.contains("speak in malayalam") || lower.contains("speak malayalam") || lower.contains("malayalathil samsarikku") -> {
                ResponseLanguageMode.MALAYALAM
            }
            lower.contains("reply in urdu") || lower.contains("speak in urdu") || lower.contains("speak urdu") || lower.contains("urdu mein bolo") -> {
                ResponseLanguageMode.URDU
            }
            else -> null
        }
    }

    /**
     * Primary Automatic Language Detection pipeline.
     * Evaluates text script, vocabulary, mixed tokens, and conversation memory.
     */
    fun detectLanguage(
        text: String,
        speechCandidateLanguages: List<String> = emptyList()
    ): LanguageDetectionResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return LanguageDetectionResult.default()
        }

        // 1. Script-based Unicode Detection
        val totalChars = trimmed.count { it.isLetter() }.coerceAtLeast(1)

        val devanagariCount = DEVANAGARI_REGEX.findAll(trimmed).count()
        val bengaliCount = BENGALI_REGEX.findAll(trimmed).count()
        val tamilCount = TAMIL_REGEX.findAll(trimmed).count()
        val teluguCount = TELUGU_REGEX.findAll(trimmed).count()
        val gujaratiCount = GUJARATI_REGEX.findAll(trimmed).count()
        val gurmukhiCount = GURMUKHI_PUNJABI_REGEX.findAll(trimmed).count()
        val kannadaCount = KANNADA_REGEX.findAll(trimmed).count()
        val malayalamCount = MALAYALAM_REGEX.findAll(trimmed).count()
        val arabicUrduCount = ARABIC_URDU_REGEX.findAll(trimmed).count()

        val rawResult: LanguageDetectionResult = when {
            bengaliCount > 0 && (bengaliCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "bn",
                    languageName = "Bengali",
                    script = "Bengali",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            tamilCount > 0 && (tamilCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "ta",
                    languageName = "Tamil",
                    script = "Tamil",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            teluguCount > 0 && (teluguCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "te",
                    languageName = "Telugu",
                    script = "Telugu",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            gujaratiCount > 0 && (gujaratiCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "gu",
                    languageName = "Gujarati",
                    script = "Gujarati",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            gurmukhiCount > 0 && (gurmukhiCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "pa",
                    languageName = "Punjabi",
                    script = "Gurmukhi",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            kannadaCount > 0 && (kannadaCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "kn",
                    languageName = "Kannada",
                    script = "Kannada",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            malayalamCount > 0 && (malayalamCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "ml",
                    languageName = "Malayalam",
                    script = "Malayalam",
                    confidence = 0.98f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            arabicUrduCount > 0 && (arabicUrduCount.toFloat() / totalChars) > 0.2f -> {
                LanguageDetectionResult(
                    language = "ur",
                    languageName = "Urdu",
                    script = "Arabic",
                    confidence = 0.97f,
                    mixedLanguage = hasEnglishWords(trimmed)
                )
            }
            devanagariCount > 0 -> {
                // Distinguish between Marathi and Hindi in Devanagari
                val isMarathi = MARATHI_MARKERS.any { trimmed.contains(it) }
                if (isMarathi) {
                    LanguageDetectionResult(
                        language = "mr",
                        languageName = "Marathi",
                        script = "Devanagari",
                        confidence = 0.96f,
                        mixedLanguage = hasEnglishWords(trimmed)
                    )
                } else {
                    LanguageDetectionResult(
                        language = "hi",
                        languageName = "Hindi",
                        script = "Devanagari",
                        confidence = 0.97f,
                        mixedLanguage = hasEnglishWords(trimmed)
                    )
                }
            }
            else -> {
                // Latin Script: Distinguish English, Hinglish, and Romanized Regional Languages
                detectLatinScriptLanguage(trimmed)
            }
        }

        // Apply Conversation Language Memory to smooth low confidence and respect overrides
        val finalResult = memory.getEffectiveLanguage(rawResult)
        memory.updateLanguage(finalResult)
        return finalResult
    }

    private fun detectLatinScriptLanguage(text: String): LanguageDetectionResult {
        val words = text.lowercase()
            .replace(Regex("[^a-zA-Z0-9\\s]"), " ")
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }

        if (words.isEmpty()) {
            return LanguageDetectionResult.default()
        }

        var hinglishMatches = 0
        var marathiMatches = 0
        var tamilMatches = 0
        var teluguMatches = 0

        for (word in words) {
            if (HINGLISH_KEYWORDS.contains(word)) hinglishMatches++
            if (MARATHI_MARKERS.contains(word)) marathiMatches++
            if (TAMIL_ROMAN_MARKERS.contains(word)) tamilMatches++
            if (TELUGU_ROMAN_MARKERS.contains(word)) teluguMatches++
        }

        // Check common Hinglish multi-word phrases
        val lowerText = text.lowercase()
        val phraseMatches = listOf(
            "kar do", "kardo", "kar raha", "khol do", "khol diya", "khol raha",
            "kya hai", "kaise kare", "search karo", "open karo", "band karo",
            "play karo", "type karo", "ka brightness", "pe jao", "screen pe"
        ).count { lowerText.contains(it) }

        val totalHinglishScore = hinglishMatches + (phraseMatches * 2)

        return when {
            marathiMatches >= 2 -> {
                LanguageDetectionResult(
                    language = "mr",
                    languageName = "Marathi",
                    script = "Latin",
                    confidence = 0.90f,
                    mixedLanguage = true
                )
            }
            tamilMatches >= 2 -> {
                LanguageDetectionResult(
                    language = "ta",
                    languageName = "Tamil",
                    script = "Latin",
                    confidence = 0.90f,
                    mixedLanguage = true
                )
            }
            teluguMatches >= 2 -> {
                LanguageDetectionResult(
                    language = "te",
                    languageName = "Telugu",
                    script = "Latin",
                    confidence = 0.90f,
                    mixedLanguage = true
                )
            }
            totalHinglishScore > 0 -> {
                // High confidence Hinglish
                val confidence = when {
                    totalHinglishScore >= 3 -> 0.96f
                    totalHinglishScore >= 2 -> 0.91f
                    else -> 0.85f
                }
                LanguageDetectionResult(
                    language = "hi-en",
                    languageName = "Hinglish",
                    script = "Latin",
                    confidence = confidence,
                    mixedLanguage = true
                )
            }
            else -> {
                // Default English
                LanguageDetectionResult(
                    language = "en",
                    languageName = "English",
                    script = "Latin",
                    confidence = 0.95f,
                    mixedLanguage = false
                )
            }
        }
    }

    private fun hasEnglishWords(text: String): Boolean {
        val latinLetters = text.count { it in 'a'..'z' || it in 'A'..'Z' }
        return latinLetters > 3
    }
}
