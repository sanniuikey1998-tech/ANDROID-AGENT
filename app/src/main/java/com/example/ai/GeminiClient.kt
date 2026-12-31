package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

class GeminiClient {

    @Volatile
    var activeModel: String = "gemini-2.5-flash"

    private fun resolveApiModel(model: String): String = when (model.trim()) {
        "gemini-3.5-flash", "gemini-2.5-flash", "" -> "gemini-2.5-flash"
        "gemini-3.0-pro", "gemini-thinking", "gemini-2.5-pro" -> "gemini-2.5-pro"
        else -> model.trim()
    }

    private val apiService: GeminiApiService

    init {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        apiService = retrofit.create(GeminiApiService::class.java)
    }

    suspend fun reasonNextStep(
        prompt: String,
        screenshotBase64: String? = null,
        modelOverride: String? = null
    ): Result<AgentStepDecision> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("GeminiClient", "Gemini API key is placeholder or empty.")
            return@withContext Result.failure(IllegalStateException("Gemini API key not configured."))
        }

        val parts = mutableListOf<GeminiPart>()
        parts.add(GeminiPart(text = prompt))
        if (!screenshotBase64.isNullOrBlank()) {
            parts.add(
                GeminiPart(
                    inlineData = GeminiInlineData(
                        mimeType = "image/jpeg",
                        data = screenshotBase64
                    )
                )
            )
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = parts
                )
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.1f,
                responseMimeType = "application/json"
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = PromptManager.SYSTEM_INSTRUCTION))
            )
        )

        val targetModel = resolveApiModel(modelOverride ?: activeModel)
        var lastException: Exception? = null
        for (attempt in 1..3) {
            try {
                val response = apiService.generateContent(targetModel, apiKey, request)
                val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!text.isNullOrBlank()) {
                    val decision = ActionParser.parse(text)
                    return@withContext Result.success(decision)
                } else if (response.error != null) {
                    throw IllegalStateException("API error: ${response.error.message}")
                } else {
                    throw IllegalStateException("Gemini returned empty response.")
                }
            } catch (e: Exception) {
                lastException = e
                Log.e("GeminiClient", "Attempt $attempt failed: ${e.message}")
                if (attempt < 3) {
                    delay(1000L * attempt)
                }
            }
        }

        Result.failure(lastException ?: IllegalStateException("Gemini reasoning failed."))
    }

    suspend fun generateDirectChat(
        prompt: String,
        systemInstruction: String? = "You are a fast, helpful, concise AI assistant. Provide a direct, natural answer in 1-3 sentences without technical jargon."
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(IllegalStateException("Gemini API key not configured."))
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.4f,
                responseMimeType = "text/plain"
            ),
            systemInstruction = if (systemInstruction != null) {
                GeminiContent(parts = listOf(GeminiPart(text = systemInstruction)))
            } else null
        )

        try {
            val response = apiService.generateContent(resolveApiModel(activeModel), apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!text.isNullOrBlank()) {
                Result.success(text.trim())
            } else {
                Result.failure(IllegalStateException("Empty response from AI"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
