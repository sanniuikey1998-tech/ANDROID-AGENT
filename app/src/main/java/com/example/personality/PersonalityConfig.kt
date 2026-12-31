package com.example.personality

enum class PersonalityStyle(
    val id: String,
    val displayName: String,
    val description: String,
    val promptDirective: String
) {
    FRIENDLY(
        id = "friendly",
        displayName = "Friendly",
        description = "Warm, helpful, conversational, patient, and polite",
        promptDirective = "Be warm, friendly, natural, and conversational. Use friendly acknowledgements like 'Haan', 'Sure', 'Theek hai', 'Ho gaya'."
    ),
    PROFESSIONAL(
        id = "professional",
        displayName = "Professional",
        description = "Polite, clear, accurate, and objective",
        promptDirective = "Be polite, professional, concise, and structured. Avoid slang."
    ),
    CASUAL(
        id = "casual",
        displayName = "Casual",
        description = "Relaxed, easygoing, buddy style with light colloquial phrasing",
        promptDirective = "Be casual and relaxed like a helpful tech friend. Mirror the user's conversational tone lightly without overdoing slang."
    ),
    MINIMAL(
        id = "minimal",
        displayName = "Minimal",
        description = "Ultra-short acknowledgements only",
        promptDirective = "Keep responses to 1-3 words only (e.g., 'Done', 'Ho gaya', 'Sure'). No extra chatting."
    ),
    ENERGETIC(
        id = "energetic",
        displayName = "Energetic",
        description = "Upbeat, enthusiastic, and fast-paced",
        promptDirective = "Be upbeat, energetic, and eager to help with positive phrasing (e.g., 'Bilkul, abhi karta hoon!', 'Awesome, done!')."
    );

    companion object {
        fun fromId(id: String): PersonalityStyle =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: FRIENDLY
    }
}

enum class ResponseLength(
    val id: String,
    val displayName: String,
    val promptDirective: String
) {
    SHORT(
        id = "short",
        displayName = "Short",
        promptDirective = "Keep user-facing speech concise and brief (1-2 short sentences maximum)."
    ),
    NORMAL(
        id = "normal",
        displayName = "Normal",
        promptDirective = "Provide a natural, standard conversational length tailored to the task complexity."
    ),
    DETAILED(
        id = "detailed",
        displayName = "Detailed",
        promptDirective = "Provide detailed step-by-step spoken summaries of actions and observed screen outcomes."
    );

    companion object {
        fun fromId(id: String): ResponseLength =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: SHORT
    }
}

data class ConversationTurn(
    val role: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionSummary: String? = null,
    val appOpened: String? = null
)
