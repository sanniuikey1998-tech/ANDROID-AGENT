package com.example.agents

import com.example.memory.MemoryManager
import com.example.memory.model.ComposedMemory
import com.example.memory.model.Memory
import com.example.memory.model.MemorySearchResult
import com.example.memory.model.MemorySource
import com.example.memory.model.MemorySourceType
import com.example.memory.model.MemoryType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

data class SavedLink(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val description: String,
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

class MemoryAgent(
    private val memoryManager: MemoryManager
) {

    fun observeMemories(): Flow<List<Memory>> = memoryManager.observeMemories()
    fun observeComposed(): Flow<List<ComposedMemory>> = memoryManager.observeComposed()

    suspend fun storeFact(title: String, content: String, sourceUrl: String? = null, tags: List<String> = emptyList()): String {
        val mem = Memory(
            type = MemoryType.FACT,
            title = title,
            content = content,
            tags = tags + "agent_fact",
            urls = sourceUrl?.let { listOf(it) } ?: emptyList(),
            source = MemorySource(
                sourceType = if (sourceUrl != null) MemorySourceType.WEB else MemorySourceType.CONVERSATION,
                url = sourceUrl,
                title = title
            ),
            importance = 0.8f,
            confidence = 0.9f
        )
        return memoryManager.remember(mem)
    }

    suspend fun saveLink(title: String, url: String, description: String, tags: List<String> = emptyList()): String {
        val mem = Memory(
            type = MemoryType.FACT,
            title = "Saved Link: $title",
            content = description,
            tags = tags + listOf("link", "bookmark", "url"),
            urls = listOf(url),
            source = MemorySource(
                sourceType = MemorySourceType.WEB,
                url = url,
                title = title
            ),
            importance = 0.85f,
            confidence = 1.0f
        )
        return memoryManager.remember(mem)
    }

    suspend fun searchContext(query: String, maxResults: Int = 5): List<MemorySearchResult> {
        return memoryManager.search(query, limit = maxResults)
    }

    suspend fun composeTopic(topic: String): ComposedMemory? {
        return memoryManager.composer.composeTopic(topic)
    }

    suspend fun clearMemory() {
        memoryManager.clearAll()
    }
}
