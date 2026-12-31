package com.example.agents

import com.example.learning.AutonomousLearningEngine
import com.example.learning.SkillRegistry
import com.example.learning.model.LearningReport
import com.example.learning.model.Skill
import com.example.learning.model.SkillProcedureStep
import kotlinx.coroutines.flow.Flow

class LearningAgent(
    private val learningEngine: AutonomousLearningEngine,
    val skillRegistry: SkillRegistry
) {

    fun observeSkills(): Flow<List<Skill>> = skillRegistry.observeSkills()

    suspend fun learnSkillFromQuery(query: String, explicitSourceUrl: String? = null): LearningReport {
        return learningEngine.learnTopic(query, explicitSourceUrl)
    }

    fun startDemonstrationRecording() {
        learningEngine.startDemonstrationRecording()
    }

    fun recordDemonstrationStep(actionType: String, target: String, params: Map<String, String> = emptyMap()) {
        learningEngine.recordDemonstrationStep(actionType, target, params)
    }

    suspend fun finishDemonstrationRecording(skillName: String, domain: String = "User Demonstration"): Skill? {
        return learningEngine.finalizeDemonstration(skillName, domain)
    }

    suspend fun applyCorrection(skillId: String, feedback: String, newSteps: List<SkillProcedureStep>): Skill? {
        return skillRegistry.applyUserCorrection(skillId, feedback, newSteps)
    }

    suspend fun deleteSkill(skillId: String) {
        skillRegistry.deleteSkill(skillId)
    }
}
