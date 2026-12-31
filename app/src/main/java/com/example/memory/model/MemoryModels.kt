package com.example.memory.model

import com.squareup.moshi.JsonClass

enum class MemoryType(val displayName: String, val iconName: String) {
    CONVERSATION("Conversation", "Chat"),
    FACT("Fact", "Lightbulb"),
    PREFERENCE("Preference", "Settings"),
    PROJECT("Project", "Folder"),
    TASK("Task", "Assignment"),
    NOTE("Note", "Description"),
    LINK("Link", "Link"),
    DOCUMENT("Document", "Article"),
    APP_CONTEXT("App Context", "Apps"),
    SCREEN_CONTEXT("Screen Context", "Screenshot"),
    DECISION("Decision", "Gavel"),
    EVENT("Event", "Event"),
    PERSON_REFERENCE("Person", "Person"),
    COMPOSED_MEMORY("Composed", "Psychology");

    companion object {
        fun fromString(value: String): MemoryType =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: FACT
    }
}

enum class MemorySourceType {
    USER,
    CONVERSATION,
    WEB,
    DOCUMENT,
    FILE,
    SCREEN,
    APP,
    TASK,
    SYSTEM
}

data class MemorySource(
    val sourceType: MemorySourceType,
    val sourceReference: String? = null,
    val url: String? = null,
    val title: String? = null,
    val confidence: Float = 1.0f
)

enum class RelationType {
    RELATED_TO,
    PART_OF,
    DEPENDS_ON,
    MENTIONED_WITH,
    USED_FOR,
    CREATED_FROM,
    UPDATED_BY,
    CONTRADICTS
}

data class MemoryRelationship(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sourceId: String,
    val targetId: String,
    val relationType: RelationType,
    val strength: Float = 1.0f,
    val description: String? = null
)

data class Memory(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: MemoryType,
    val title: String,
    val content: String,
    val summary: String? = null,
    val tags: List<String> = emptyList(),
    val urls: List<String> = emptyList(),
    val source: MemorySource = MemorySource(MemorySourceType.USER),
    val confidence: Float = 1.0f,
    val importance: Float = 0.5f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val embedding: List<Float>? = null,
    val relatedMemoryIds: List<String> = emptyList(),
    val isArchived: Boolean = false,
    val supersededById: String? = null
)

data class ComposedMemory(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val topic: String,
    val summary: String,
    val highLevelGoals: List<String> = emptyList(),
    val keyFeatures: List<String> = emptyList(),
    val sourceMemoryIds: List<String> = emptyList(),
    val relatedLinks: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class MemorySearchResult(
    val memory: Memory,
    val score: Float,
    val matchReasons: List<String>
)

data class MemoryBackup(
    val version: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val memories: List<Memory>,
    val relationships: List<MemoryRelationship>,
    val composedMemories: List<ComposedMemory>
)
