package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.db.entities.ActionLogEntity
import com.example.data.db.entities.ComposedMemoryEntity
import com.example.data.db.entities.KnowledgeEntityDb
import com.example.data.db.entities.MemoryEntity
import com.example.data.db.entities.MemoryRelationshipEntity
import com.example.data.db.entities.SkillEntity
import com.example.data.db.entities.TaskEntity
import com.example.data.db.entities.UserPreferenceEntity
import com.example.data.db.entities.WorkflowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentDao {
    // Tasks
    @Query("SELECT * FROM tasks ORDER BY startTime DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun clearAllTasks()

    // Logs
    @Query("SELECT * FROM action_logs ORDER BY timestamp DESC LIMIT 300")
    fun getAllLogs(): Flow<List<ActionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActionLogEntity)

    @Query("DELETE FROM action_logs")
    suspend fun clearLogs()

    // Workflows
    @Query("SELECT * FROM workflows ORDER BY lastUsedTimestamp DESC")
    fun getAllWorkflows(): Flow<List<WorkflowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflow(workflow: WorkflowEntity)

    @Update
    suspend fun updateWorkflow(workflow: WorkflowEntity)

    @Query("DELETE FROM workflows WHERE id = :id")
    suspend fun deleteWorkflowById(id: String)

    // User Preferences
    @Query("SELECT * FROM user_preferences")
    fun getAllPreferences(): Flow<List<UserPreferenceEntity>>

    @Query("SELECT value FROM user_preferences WHERE `key` = :key LIMIT 1")
    suspend fun getPreference(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setPreference(pref: UserPreferenceEntity)

    // Memories
    @Query("SELECT * FROM memories WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun getAllMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE isArchived = 0 ORDER BY updatedAt DESC")
    suspend fun getAllMemoriesList(): List<MemoryEntity>

    @Query("SELECT * FROM memories WHERE id = :id LIMIT 1")
    suspend fun getMemoryById(id: String): MemoryEntity?

    @Query("SELECT * FROM memories WHERE isArchived = 0 AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tagsJson LIKE '%' || :query || '%') ORDER BY importance DESC, updatedAt DESC")
    suspend fun searchMemoriesKeyword(query: String): List<MemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryEntity)

    @Update
    suspend fun updateMemory(memory: MemoryEntity)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteMemoryById(id: String)

    @Query("DELETE FROM memories")
    suspend fun clearAllMemories()

    // Memory Relationships
    @Query("SELECT * FROM memory_relationships")
    fun getAllRelationships(): Flow<List<MemoryRelationshipEntity>>

    @Query("SELECT * FROM memory_relationships")
    suspend fun getAllRelationshipsList(): List<MemoryRelationshipEntity>

    @Query("SELECT * FROM memory_relationships WHERE sourceId = :memoryId OR targetId = :memoryId")
    suspend fun getRelationshipsForMemory(memoryId: String): List<MemoryRelationshipEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelationship(rel: MemoryRelationshipEntity)

    @Query("DELETE FROM memory_relationships WHERE id = :id")
    suspend fun deleteRelationshipById(id: String)

    @Query("DELETE FROM memory_relationships WHERE sourceId = :memoryId OR targetId = :memoryId")
    suspend fun deleteRelationshipsForMemory(memoryId: String)

    @Query("DELETE FROM memory_relationships")
    suspend fun clearAllRelationships()

    // Composed Memories
    @Query("SELECT * FROM composed_memories ORDER BY updatedAt DESC")
    fun getAllComposedMemories(): Flow<List<ComposedMemoryEntity>>

    @Query("SELECT * FROM composed_memories ORDER BY updatedAt DESC")
    suspend fun getAllComposedMemoriesList(): List<ComposedMemoryEntity>

    @Query("SELECT * FROM composed_memories WHERE topic = :topic LIMIT 1")
    suspend fun getComposedMemoryByTopic(topic: String): ComposedMemoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComposedMemory(composed: ComposedMemoryEntity)

    @Query("DELETE FROM composed_memories WHERE id = :id")
    suspend fun deleteComposedMemoryById(id: String)

    @Query("DELETE FROM composed_memories")
    suspend fun clearAllComposedMemories()

    // Skills
    @Query("SELECT * FROM skills ORDER BY updatedAt DESC")
    fun getAllSkills(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills ORDER BY updatedAt DESC")
    suspend fun getAllSkillsList(): List<SkillEntity>

    @Query("SELECT * FROM skills WHERE id = :id LIMIT 1")
    suspend fun getSkillById(id: String): SkillEntity?

    @Query("SELECT * FROM skills WHERE name LIKE '%' || :nameQuery || '%' OR domain LIKE '%' || :nameQuery || '%'")
    suspend fun findSkillsByQuery(nameQuery: String): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity)

    @Update
    suspend fun updateSkill(skill: SkillEntity)

    @Query("DELETE FROM skills WHERE id = :id")
    suspend fun deleteSkillById(id: String)

    @Query("DELETE FROM skills")
    suspend fun clearAllSkills()

    // Knowledge Entities
    @Query("SELECT * FROM knowledge_entities ORDER BY createdAt DESC")
    fun getAllKnowledgeEntities(): Flow<List<KnowledgeEntityDb>>

    @Query("SELECT * FROM knowledge_entities ORDER BY createdAt DESC")
    suspend fun getAllKnowledgeList(): List<KnowledgeEntityDb>

    @Query("SELECT * FROM knowledge_entities WHERE topic = :topic LIMIT 1")
    suspend fun getKnowledgeByTopic(topic: String): KnowledgeEntityDb?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledge(knowledge: KnowledgeEntityDb)

    @Query("DELETE FROM knowledge_entities WHERE id = :id")
    suspend fun deleteKnowledgeById(id: String)

    @Query("DELETE FROM knowledge_entities")
    suspend fun clearAllKnowledge()

    // Routines
    @Query("SELECT * FROM routines ORDER BY createdAt DESC")
    fun getAllRoutines(): Flow<List<com.example.data.db.entities.RoutineEntity>>

    @Query("SELECT * FROM routines WHERE isEnabled = 1")
    suspend fun getEnabledRoutines(): List<com.example.data.db.entities.RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :id LIMIT 1")
    suspend fun getRoutineById(id: String): com.example.data.db.entities.RoutineEntity?

    @Query("SELECT COUNT(*) FROM routines")
    suspend fun getRoutineCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: com.example.data.db.entities.RoutineEntity)

    @Update
    suspend fun updateRoutine(routine: com.example.data.db.entities.RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutineById(id: String)

    @Query("DELETE FROM routines")
    suspend fun clearAllRoutines()
}
