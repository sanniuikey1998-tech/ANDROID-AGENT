package com.example.memory.embedding

import java.util.Locale
import kotlin.math.sqrt

object LocalSemanticVectorizer {

    private const val VECTOR_DIM = 64

    private val SYNONYM_MAP = mapOf(
        "kholo" to "open",
        "chalao" to "play",
        "bhejo" to "send",
        "dhoondo" to "search",
        "likho" to "write",
        "batao" to "tell",
        "yaad" to "remember",
        "samjho" to "learn",
        "seekho" to "learn",
        "sikho" to "learn",
        "ruko" to "stop",
        "band" to "close",
        "message" to "msg",
        "whatsapp" to "wa",
        "schedule" to "routine",
        "reminder" to "alarm"
    )

    /**
     * Generates a 64-dimensional semantic dense representation locally for text
     * utilizing multilingual synonym normalization, character n-grams, and hash projection.
     */
    fun vectorize(text: String): List<Float> {
        val vector = FloatArray(VECTOR_DIM) { 0f }
        val tokens = tokenize(text).map { SYNONYM_MAP[it] ?: it }

        if (tokens.isEmpty()) {
            return vector.toList()
        }

        tokens.forEach { token ->
            val weight = when {
                token.length >= 6 -> 1.5f
                token.length >= 3 -> 1.0f
                else -> 0.5f
            }

            // Word hash projection
            val hash = token.hashCode()
            val index1 = (hash and 0x7FFFFFFF) % VECTOR_DIM
            vector[index1] += weight

            // Bigram projection
            if (token.length >= 4) {
                for (i in 0 until token.length - 2) {
                    val sub = token.substring(i, i + 3)
                    val subHash = sub.hashCode()
                    val idx = (subHash and 0x7FFFFFFF) % VECTOR_DIM
                    vector[idx] += 0.4f
                }
            }
        }

        // L2 Normalize
        var normSq = 0f
        for (v in vector) {
            normSq += v * v
        }
        val norm = sqrt(normSq)
        if (norm > 0f) {
            for (i in vector.indices) {
                vector[i] = vector[i] / norm
            }
        }

        return vector.toList()
    }

    fun cosineSimilarity(vecA: List<Float>, vecB: List<Float>): Float {
        if (vecA.isEmpty() || vecB.isEmpty() || vecA.size != vecB.size) return 0f
        var dot = 0f
        var normA = 0f
        var normB = 0f
        for (i in vecA.indices) {
            dot += vecA[i] * vecB[i]
            normA += vecA[i] * vecA[i]
            normB += vecB[i] * vecB[i]
        }
        val denom = sqrt(normA) * sqrt(normB)
        return if (denom > 0f) dot / denom else 0f
    }

    fun tokenize(text: String): List<String> {
        val stopWords = setOf(
            "the", "is", "at", "which", "on", "a", "an", "and", "or", "in", "to", "of", "for", "with",
            "hai", "ka", "ki", "ke", "ko", "se", "mein", "par", "ho", "karo", "karna", "ye", "woh", "jo"
        )
        return text.lowercase(Locale.ROOT)
            .replace(Regex("""[^a-z0-9\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.isNotBlank() && it !in stopWords }
    }

    fun extractKeywords(text: String, limit: Int = 6): List<String> {
        val tokens = tokenize(text)
        val freq = mutableMapOf<String, Int>()
        tokens.forEach { t ->
            freq[t] = (freq[t] ?: 0) + 1
        }
        return freq.entries
            .sortedByDescending { it.value * (if (it.key.length >= 4) 2 else 1) }
            .take(limit)
            .map { it.key }
    }

    fun extractUrls(text: String): List<String> {
        val urlRegex = Regex("""(?i)\b(?:https?://|www\.)[a-z0-9+&@#/%?=~_|!:,.;-]*[a-z0-9+&@#/%=~_|]""")
        return urlRegex.findAll(text).map { match ->
            var url = match.value
            if (url.startsWith("www.", ignoreCase = true)) {
                url = "https://$url"
            }
            url
        }.distinct().toList()
    }
}
