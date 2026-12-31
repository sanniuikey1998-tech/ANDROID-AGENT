package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val goal: String,
    val status: String,
    val stepsJson: String,
    val startTime: Long,
    val endTime: Long?,
    val completionSummary: String?
)

@Entity(tableName = "action_logs")
data class ActionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val level: String, // INFO, AI, ACTION, OBSERVATION, SECURITY, ERROR
    val title: String,
    val message: String,
    val actionType: String? = null,
    val executionTimeMs: Long = 0
)

@Entity(tableName = "workflows")
data class WorkflowEntity(
    @PrimaryKey val id: String,
    val name: String,
    val goal: String,
    val triggerPattern: String,
    val stepsJson: String,
    val targetAppPackage: String?,
    val executionCount: Int = 1,
    val successRate: Float = 1.0f,
    val lastUsedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val type: String, // MemoryType
    val title: String,
    val content: String,
    val summary: String?,
    val tagsJson: String, // JSON string of List<String>
    val urlsJson: String, // JSON string of List<String>
    val sourceType: String, // USER, CONVERSATION, WEB, etc.
    val sourceUrl: String?,
    val sourceTitle: String?,
    val confidence: Float,
    val importance: Float,
    val createdAt: Long,
    val updatedAt: Long,
    val embeddingJson: String?, // JSON string of List<Float>
    val relatedMemoryIdsJson: String, // JSON string of List<String>
    val isArchived: Boolean = false,
    val supersededById: String? = null
)

@Entity(tableName = "memory_relationships")
data class MemoryRelationshipEntity(
    @PrimaryKey val id: String,
    val sourceId: String,
    val targetId: String,
    val relationType: String,
    val strength: Float,
    val description: String?
)

@Entity(tableName = "composed_memories")
data class ComposedMemoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    val summary: String,
    val highLevelGoalsJson: String,
    val keyFeaturesJson: String,
    val sourceMemoryIdsJson: String,
    val relatedLinksJson: String,
    val tagsJson: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val domain: String,
    val version: Int,
    val prerequisitesJson: String,
    val knowledgeIdsJson: String,
    val sourceUrlsJson: String,
    val proceduresJson: String, // List<SkillProcedureStep>
    val confidence: Float,
    val verificationStatus: String, // UNVERIFIED, SIMULATED, VERIFIED, etc.
    val executionCount: Int,
    val successRate: Float,
    val userCorrections: Int,
    val requiresExplicitConfirmation: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val parentSkillId: String?
)

@Entity(tableName = "knowledge_entities")
data class KnowledgeEntityDb(
    @PrimaryKey val id: String,
    val topic: String,
    val title: String,
    val summary: String,
    val conceptsJson: String,
    val patternsJson: String,
    val detectionRulesJson: String,
    val sourceUrlsJson: String,
    val confidence: Float,
    val tagsJson: String,
    val createdAt: Long
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val triggerType: String, // VOICE_COMMAND, TIME_SCHEDULE, BLUETOOTH_CONNECT, APP_LAUNCH
    val triggerValue: String, // e.g. "study mode", "08:00", "BT_HEADPHONES"
    val goalInstruction: String, // Task goal to plan and execute
    val isEnabled: Boolean = true,
    val lastExecutedTimestamp: Long? = null,
    val executionCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
