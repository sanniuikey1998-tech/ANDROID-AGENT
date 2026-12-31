package com.example.ai

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "role") val role: String? = null,
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float = 0.2f,
    @Json(name = "topP") val topP: Float = 0.95f,
    @Json(name = "topK") val topK: Int = 40,
    @Json(name = "responseMimeType") val responseMimeType: String? = "application/json"
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null,
    @Json(name = "error") val error: GeminiError? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null,
    @Json(name = "finishReason") val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiError(
    @Json(name = "code") val code: Int? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "status") val status: String? = null
)

// Raw structured response payload model from Gemini reasoning
@JsonClass(generateAdapter = true)
data class AgentStepDecision(
    @Json(name = "status") val status: String = "continue", // continue, complete, ask_user, failed
    @Json(name = "reason") val reason: String = "",
    @Json(name = "speakToUser") val speakToUser: String? = null,
    @Json(name = "detectedLanguage") val detectedLanguage: String? = null,
    @Json(name = "actions") val actions: List<RawActionPayload> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RawActionPayload(
    @Json(name = "type") val type: String, // tap, type, scroll, swipe, open_app, back, home, wait, stop, etc.
    @Json(name = "targetText") val targetText: String? = null,
    @Json(name = "targetDescription") val targetDescription: String? = null,
    @Json(name = "targetResourceId") val targetResourceId: String? = null,
    @Json(name = "textToType") val textToType: String? = null,
    @Json(name = "packageName") val packageName: String? = null,
    @Json(name = "direction") val direction: String? = null,
    @Json(name = "durationMs") val durationMs: Long? = 300,
    @Json(name = "riskLevel") val riskLevel: String? = "low",
    @Json(name = "expectedOutcome") val expectedOutcome: String? = ""
)
