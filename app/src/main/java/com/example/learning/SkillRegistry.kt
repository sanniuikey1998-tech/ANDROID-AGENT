package com.example.learning

import android.util.Log
import com.example.data.db.dao.AgentDao
import com.example.learning.mapper.LearningMappers
import com.example.learning.model.Skill
import com.example.learning.model.SkillProcedureStep
import com.example.learning.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SkillRegistry(private val dao: AgentDao) {

    fun observeSkills(): Flow<List<Skill>> {
        return dao.getAllSkills().map { list -> list.map { LearningMappers.toDomain(it) } }
    }

    suspend fun registerSkill(skill: Skill): String {
        val entity = LearningMappers.toEntity(skill)
        dao.insertSkill(entity)
        Log.i(TAG, "Registered skill: \"${skill.name}\" [v${skill.version}, status=${skill.verificationStatus}]")
        return skill.id
    }

    suspend fun getSkill(id: String): Skill? {
        val entity = dao.getSkillById(id) ?: return null
        return LearningMappers.toDomain(entity)
    }

    suspend fun getAllSkills(): List<Skill> {
        return dao.getAllSkillsList().map { LearningMappers.toDomain(it) }
    }

    suspend fun findMatchingSkills(query: String): List<Skill> {
        return dao.findSkillsByQuery(query).map { LearningMappers.toDomain(it) }
    }

    suspend fun updateSkill(skill: Skill) {
        dao.updateSkill(LearningMappers.toEntity(skill.copy(updatedAt = System.currentTimeMillis())))
    }

    suspend fun recordExecution(skillId: String, success: Boolean) {
        val skill = getSkill(skillId) ?: return
        val newCount = skill.executionCount + 1
        val previousSuccesses = kotlin.math.round(skill.successRate * skill.executionCount).toInt()
        val newSuccesses = previousSuccesses + (if (success) 1 else 0)
        val newRate = newSuccesses.toFloat() / newCount.toFloat()

        val updated = skill.copy(
            executionCount = newCount,
            successRate = newRate,
            updatedAt = System.currentTimeMillis()
        )
        updateSkill(updated)
    }

    /**
     * Creates an upgraded version (v2, v3...) when a user provides a correction to a skill.
     */
    suspend fun applyUserCorrection(skillId: String, correctionFeedback: String, newSteps: List<SkillProcedureStep>): Skill? {
        val current = getSkill(skillId) ?: return null
        val nextVersion = current.version + 1

        val upgraded = current.copy(
            id = java.util.UUID.randomUUID().toString(),
            version = nextVersion,
            parentSkillId = current.id,
            description = "${current.description} (Refined: $correctionFeedback)",
            procedures = newSteps.ifEmpty { current.procedures },
            userCorrections = current.userCorrections + 1,
            verificationStatus = VerificationStatus.TESTING,
            updatedAt = System.currentTimeMillis()
        )

        registerSkill(upgraded)
        Log.i(TAG, "Evolved skill ${current.name} to v$nextVersion based on user correction")
        return upgraded
    }

    suspend fun deleteSkill(id: String) {
        dao.deleteSkillById(id)
    }

    suspend fun clearAllSkills() {
        dao.clearAllSkills()
    }

    companion object {
        private const val TAG = "SkillRegistry"
    }
}
