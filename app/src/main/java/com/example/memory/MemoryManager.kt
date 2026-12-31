package com.example.memory

import android.content.Context
import android.util.Log
import com.example.data.db.dao.AgentDao
import com.example.memory.embedding.LocalSemanticVectorizer
import com.example.memory.mapper.MemoryMappers
import com.example.memory.model.ComposedMemory
import com.example.memory.model.Memory
import com.example.memory.model.MemoryBackup
import com.example.memory.model.MemoryRelationship
import com.example.memory.model.MemorySearchResult
import com.example.memory.model.MemorySource
import com.example.memory.model.MemorySourceType
import com.example.memory.model.MemoryType
import com.example.memory.model.RelationType
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale

class MemoryManager(
    private val context: Context,
    private val dao: AgentDao,
    private val scope: CoroutineScope
) {
    val composer = MemoryComposer(dao)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    init {
        scope.launch(Dispatchers.IO) {
            seedDefaultMemoriesIfEmpty()
        }
    }

    fun observeMemories(): Flow<List<Memory>> {
        return dao.getAllMemories().map { list -> list.map { MemoryMappers.toDomain(it) } }
    }

    suspend fun getAllMemories(): List<Memory> {
        return dao.getAllMemoriesList().map { MemoryMappers.toDomain(it) }
    }

    fun observeComposed(): Flow<List<ComposedMemory>> {
        return dao.getAllComposedMemories().map { list -> list.map { MemoryMappers.toDomain(it) } }
    }

    fun observeRelationships(): Flow<List<MemoryRelationship>> {
        return dao.getAllRelationships().map { list -> list.map { MemoryMappers.toDomain(it) } }
    }

    suspend fun remember(memory: Memory): String {
        // 1. Calculate Local Dense Vector Embedding if missing
        val embedding = memory.embedding ?: LocalSemanticVectorizer.vectorize(
            "${memory.title} ${memory.content} ${memory.tags.joinToString(" ")}"
        )
        val preparedMemory = memory.copy(embedding = embedding, updatedAt = System.currentTimeMillis())

        // 2. Check for contradictions or updates with previous memories
        val contradictions = detectContradictions(preparedMemory)
        for (contradicting in contradictions) {
            if (contradicting.type == MemoryType.PREFERENCE && preparedMemory.type == MemoryType.PREFERENCE) {
                // Archive or supersede old preference
                val updatedOld = contradicting.copy(
                    isArchived = true,
                    supersededById = preparedMemory.id,
                    updatedAt = System.currentTimeMillis()
                )
                dao.updateMemory(MemoryMappers.toEntity(updatedOld))
                addRelationship(
                    MemoryRelationship(
                        sourceId = preparedMemory.id,
                        targetId = contradicting.id,
                        relationType = RelationType.UPDATED_BY,
                        description = "Superseded older preference"
                    )
                )
            } else {
                addRelationship(
                    MemoryRelationship(
                        sourceId = preparedMemory.id,
                        targetId = contradicting.id,
                        relationType = RelationType.CONTRADICTS,
                        description = "Potential contradiction detected"
                    )
                )
            }
        }

        // 3. Save to database
        dao.insertMemory(MemoryMappers.toEntity(preparedMemory))
        Log.i(TAG, "Remembered memory: \"${preparedMemory.title}\" [type=${preparedMemory.type}, importance=${preparedMemory.importance}]")

        // 4. Auto-compose related memories asynchronously
        scope.launch(Dispatchers.IO) {
            preparedMemory.tags.forEach { tag ->
                if (tag.length >= 3) composer.composeTopic(tag)
            }
        }

        return preparedMemory.id
    }

    suspend fun search(query: String, limit: Int = 10): List<MemorySearchResult> {
        val allEntities = dao.getAllMemoriesList()
        val allMemories = allEntities.map { MemoryMappers.toDomain(it) }

        if (allMemories.isEmpty()) return emptyList()

        val queryVec = LocalSemanticVectorizer.vectorize(query)
        val queryTokens = LocalSemanticVectorizer.tokenize(query)
        val queryLower = query.lowercase(Locale.ROOT)

        val results = allMemories.map { mem ->
            val matchReasons = mutableListOf<String>()

            // 1. Semantic Vector Cosine Similarity (0.0 to 1.0)
            val semanticSim = if (mem.embedding != null) {
                LocalSemanticVectorizer.cosineSimilarity(queryVec, mem.embedding)
            } else 0f
            if (semanticSim > 0.45f) {
                matchReasons.add("Semantic match: ${(semanticSim * 100).toInt()}%")
            }

            // 2. Keyword & Substring Matching
            val titleLower = mem.title.lowercase(Locale.ROOT)
            val contentLower = mem.content.lowercase(Locale.ROOT)
            var keywordScore = 0f

            if (titleLower.contains(queryLower)) {
                keywordScore += 0.5f
                matchReasons.add("Title match")
            } else if (contentLower.contains(queryLower)) {
                keywordScore += 0.35f
                matchReasons.add("Content match")
            }

            val tokenOverlap = queryTokens.count { token ->
                titleLower.contains(token) || contentLower.contains(token) || mem.tags.any { it.contains(token, ignoreCase = true) }
            }
            if (tokenOverlap > 0) {
                keywordScore += (tokenOverlap.toFloat() / queryTokens.size.coerceAtLeast(1)) * 0.3f
                matchReasons.add("Matched $tokenOverlap keywords")
            }

            // 3. Importance and Recency Weight
            val importanceWeight = mem.importance * 0.25f
            val ageDays = ((System.currentTimeMillis() - mem.updatedAt) / (1000L * 60 * 60 * 24)).coerceAtLeast(0)
            val recencyWeight = (1.0f / (1.0f + ageDays * 0.05f)) * 0.1f

            val finalScore = (semanticSim * 0.45f) + (keywordScore * 0.35f) + importanceWeight + recencyWeight

            MemorySearchResult(
                memory = mem,
                score = finalScore,
                matchReasons = matchReasons
            )
        }

        return results
            .filter { it.score >= 0.25f }
            .sortedByDescending { it.score }
            .take(limit)
    }

    suspend fun getRelevantContextForPrompt(goal: String, limit: Int = 4): String {
        val searchResults = search(goal, limit = limit)
        if (searchResults.isEmpty()) return ""

        return buildString {
            appendLine("RELEVANT USER MEMORIES & SAVED KNOWLEDGE:")
            searchResults.forEach { res ->
                val m = res.memory
                append("- [${m.type.displayName.uppercase()}] ${m.title}: ${m.content}")
                if (m.urls.isNotEmpty()) {
                    append(" (Links: ${m.urls.joinToString(", ")})")
                }
                appendLine()
            }
        }.trim()
    }

    suspend fun addRelationship(relationship: MemoryRelationship) {
        dao.insertRelationship(MemoryMappers.toEntity(relationship))
    }

    suspend fun getRelationships(memoryId: String): List<MemoryRelationship> {
        return dao.getRelationshipsForMemory(memoryId).map { MemoryMappers.toDomain(it) }
    }

    suspend fun update(memoryId: String, update: Memory) {
        val existing = dao.getMemoryById(memoryId)
        if (existing != null) {
            val entity = MemoryMappers.toEntity(update.copy(id = memoryId, updatedAt = System.currentTimeMillis()))
            dao.updateMemory(entity)
        }
    }

    suspend fun forget(memoryId: String) {
        dao.deleteMemoryById(memoryId)
        dao.deleteRelationshipsForMemory(memoryId)
        Log.i(TAG, "Forgotten memory id=$memoryId")
    }

    suspend fun clearAll() {
        dao.clearAllMemories()
        dao.clearAllRelationships()
        dao.clearAllComposedMemories()
        Log.i(TAG, "Cleared all memories")
    }

    suspend fun detectContradictions(newMemory: Memory): List<Memory> {
        val all = dao.getAllMemoriesList().map { MemoryMappers.toDomain(it) }
        val newTitle = newMemory.title.lowercase(Locale.ROOT)

        return all.filter { existing ->
            existing.id != newMemory.id &&
            existing.type == newMemory.type &&
            (existing.title.lowercase(Locale.ROOT) == newTitle ||
             (existing.tags.intersect(newMemory.tags.toSet()).isNotEmpty() && existing.type == MemoryType.PREFERENCE))
        }
    }

    suspend fun export(): MemoryBackup {
        val memories = dao.getAllMemoriesList().map { MemoryMappers.toDomain(it) }
        val composed = dao.getAllComposedMemoriesList().map { MemoryMappers.toDomain(it) }
        val rels = dao.getAllRelationshipsList().map { MemoryMappers.toDomain(it) }
        return MemoryBackup(memories = memories, relationships = rels, composedMemories = composed)
    }

    suspend fun import(backup: MemoryBackup) {
        for (m in backup.memories) {
            dao.insertMemory(MemoryMappers.toEntity(m))
        }
        for (c in backup.composedMemories) {
            dao.insertComposedMemory(MemoryMappers.toEntity(c))
        }
        for (r in backup.relationships) {
            dao.insertRelationship(MemoryMappers.toEntity(r))
        }
    }

    /**
     * Extracts memory opportunities from user commands (e.g. "Remember this website: https://example.com" or "Save this link").
     */
    suspend fun extractAndStoreMemoryFromConversation(
        userText: String,
        assistantText: String? = null
    ): Memory? {
        val trimmed = userText.trim()
        val lower = trimmed.lowercase(Locale.ROOT)

        val isExplicitRemember = lower.startsWith("remember") || lower.startsWith("save") ||
                lower.startsWith("store") || lower.contains("yaad rakh") || lower.contains("yaad rakho") ||
                lower.contains("don't forget") || lower.contains("note kar lo")

        val urls = LocalSemanticVectorizer.extractUrls(trimmed)
        val tags = LocalSemanticVectorizer.extractKeywords(trimmed, limit = 5)

        if (!isExplicitRemember && urls.isEmpty()) {
            return null // Do not pollute persistent memory with casual chatter
        }

        val type = when {
            urls.isNotEmpty() -> MemoryType.LINK
            lower.contains("project") -> MemoryType.PROJECT
            lower.contains("prefer") || lower.contains("like") || lower.contains("pasand") -> MemoryType.PREFERENCE
            lower.contains("note") -> MemoryType.NOTE
            else -> MemoryType.FACT
        }

        val cleanContent = trimmed
            .replace(Regex("""^(?:remember\s+(?:that|this)?|save\s+(?:this)?|store\s+(?:this)?|yaad\s+rakhna|yaad\s+rakho)\s*[:\-]?\s*""", RegexOption.IGNORE_CASE), "")
            .trim()

        val title = if (urls.isNotEmpty()) {
            "Saved Link: ${urls.first().substringAfter("://").substringBefore("/")}"
        } else {
            cleanContent.take(45) + (if (cleanContent.length > 45) "..." else "")
        }

        val memory = Memory(
            type = type,
            title = title,
            content = cleanContent,
            summary = assistantText,
            tags = (tags + listOf(type.name.lowercase(Locale.ROOT))).distinct(),
            urls = urls,
            source = MemorySource(
                sourceType = MemorySourceType.USER,
                url = urls.firstOrNull(),
                title = title,
                confidence = 0.95f
            ),
            confidence = 0.95f,
            importance = if (isExplicitRemember) 0.9f else 0.7f
        )

        remember(memory)
        return memory
    }

    private suspend fun seedDefaultMemoriesIfEmpty() {
        val count = dao.getAllMemoriesList().size
        if (count == 0) {
            val mem1 = Memory(
                type = MemoryType.PROJECT,
                title = "Android Autonomous AI Agent",
                content = "Autonomous on-device AI assistant with multimodal screen understanding, continuous conversational voice loop, local memory graph, and learning engine.",
                summary = "Full-stack Android application leveraging Gemini API and Jetpack Compose.",
                tags = listOf("android", "ai", "gemini", "voice", "project", "autonomous"),
                urls = listOf("https://developer.android.com", "https://ai.google.dev"),
                source = MemorySource(MemorySourceType.SYSTEM, title = "Project Init"),
                confidence = 1.0f,
                importance = 0.95f
            )

            val mem2 = Memory(
                type = MemoryType.PREFERENCE,
                title = "Preferred Conversational Language",
                content = "User communicates fluently in Hindi, Hinglish, and English with preference for warm, natural acknowledgements.",
                tags = listOf("language", "hinglish", "hindi", "preference"),
                source = MemorySource(MemorySourceType.USER),
                confidence = 0.9f,
                importance = 0.85f
            )

            val mem3 = Memory(
                type = MemoryType.LINK,
                title = "Android Developer Documentation",
                content = "Official guides and API references for Android Jetpack, Compose, and Accessibility Services.",
                urls = listOf("https://developer.android.com/reference"),
                tags = listOf("android", "documentation", "reference", "development"),
                source = MemorySource(MemorySourceType.WEB, url = "https://developer.android.com/reference", title = "Android Docs"),
                confidence = 1.0f,
                importance = 0.88f
            )

            remember(mem1)
            remember(mem2)
            remember(mem3)

            addRelationship(
                MemoryRelationship(
                    sourceId = mem1.id,
                    targetId = mem3.id,
                    relationType = RelationType.USED_FOR,
                    description = "Core API documentation for Android Agent"
                )
            )

            composer.composeTopic("android")
        }
    }

    companion object {
        private const val TAG = "MemoryManager"
    }
}
