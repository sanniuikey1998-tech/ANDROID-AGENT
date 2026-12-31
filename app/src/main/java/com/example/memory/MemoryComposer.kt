package com.example.memory

import com.example.data.db.dao.AgentDao
import com.example.memory.mapper.MemoryMappers
import com.example.memory.model.ComposedMemory
import com.example.memory.model.Memory
import com.example.memory.model.MemoryType
import java.util.Locale

class MemoryComposer(private val dao: AgentDao) {

    /**
     * Synthesizes multiple fragmented memories related to a topic into a high-level composed memory.
     */
    suspend fun composeTopic(topic: String): ComposedMemory? {
        val allEntities = dao.getAllMemoriesList()
        val allMemories = allEntities.map { MemoryMappers.toDomain(it) }

        val topicLower = topic.lowercase(Locale.ROOT)
        val related = allMemories.filter { mem ->
            mem.title.lowercase(Locale.ROOT).contains(topicLower) ||
            mem.content.lowercase(Locale.ROOT).contains(topicLower) ||
            mem.tags.any { it.lowercase(Locale.ROOT).contains(topicLower) }
        }

        if (related.isEmpty()) return null

        val allUrls = related.flatMap { it.urls }.distinct()
        val allTags = (related.flatMap { it.tags } + topicLower.split(" ")).filter { it.isNotBlank() }.distinct()

        val goals = mutableListOf<String>()
        val features = mutableListOf<String>()

        related.forEach { mem ->
            when (mem.type) {
                MemoryType.PROJECT, MemoryType.TASK -> goals.add(mem.title)
                MemoryType.FACT, MemoryType.PREFERENCE, MemoryType.NOTE -> features.add(mem.content)
                else -> features.add(mem.title)
            }
        }

        val summary = buildString {
            append("Composed knowledge for \"$topic\" based on ${related.size} related memories. ")
            if (goals.isNotEmpty()) append("Focus: ${goals.take(3).joinToString(", ")}. ")
            if (allUrls.isNotEmpty()) append("Includes ${allUrls.size} verified source links.")
        }

        val existingComposed = dao.getComposedMemoryByTopic(topic)
        val composed = ComposedMemory(
            id = existingComposed?.id ?: java.util.UUID.randomUUID().toString(),
            title = topic.replaceFirstChar { it.uppercase() },
            topic = topic,
            summary = summary,
            highLevelGoals = goals.distinct(),
            keyFeatures = features.distinct(),
            sourceMemoryIds = related.map { it.id },
            relatedLinks = allUrls,
            tags = allTags,
            updatedAt = System.currentTimeMillis()
        )

        dao.insertComposedMemory(MemoryMappers.toEntity(composed))
        return composed
    }

    /**
     * Automatically runs periodic composition for frequently mentioned project and topic clusters.
     */
    suspend fun autoComposeAll() {
        val allMemories = dao.getAllMemoriesList().map { MemoryMappers.toDomain(it) }
        val topicClusters = allMemories.flatMap { it.tags }
            .groupingBy { it.lowercase(Locale.ROOT) }
            .eachCount()
            .filter { it.value >= 2 }
            .keys

        for (topic in topicClusters) {
            composeTopic(topic)
        }
    }
}
