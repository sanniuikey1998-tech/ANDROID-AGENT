package com.example.learning.model

enum class VerificationStatus(val displayName: String) {
    UNVERIFIED("Unverified"),
    SIMULATED("Simulated in Sandbox"),
    TESTING("In Testing"),
    VERIFIED("Verified"),
    NEEDS_REVISION("Needs Revision"),
    FAILED("Verification Failed")
}

data class SkillProcedureStep(
    val stepIndex: Int,
    val description: String,
    val actionType: String,
    val target: String? = null,
    val params: Map<String, String> = emptyMap(),
    val expectedOutcome: String? = null,
    val verificationRule: String? = null
)

data class Skill(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val domain: String,
    val version: Int = 1,
    val prerequisites: List<String> = emptyList(),
    val knowledgeIds: List<String> = emptyList(),
    val sourceUrls: List<String> = emptyList(),
    val procedures: List<SkillProcedureStep> = emptyList(),
    val confidence: Float = 0.9f,
    val verificationStatus: VerificationStatus = VerificationStatus.UNVERIFIED,
    val executionCount: Int = 0,
    val successRate: Float = 1.0f,
    val userCorrections: Int = 0,
    val requiresExplicitConfirmation: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val parentSkillId: String? = null // for version tracking
)

data class KnowledgeConcept(
    val name: String,
    val explanation: String,
    val category: String? = null,
    val examples: List<String> = emptyList(),
    val rules: List<String> = emptyList()
)

data class KnowledgeEntity(
    val id: String = java.util.UUID.randomUUID().toString(),
    val topic: String,
    val title: String,
    val summary: String,
    val concepts: List<KnowledgeConcept> = emptyList(),
    val patterns: List<String> = emptyList(),
    val detectionRules: List<String> = emptyList(),
    val sourceUrls: List<String> = emptyList(),
    val confidence: Float = 0.9f,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class LearningGoal(
    val rawQuery: String,
    val goal: String,
    val domain: String,
    val depth: String = "intermediate", // basic, intermediate, advanced
    val expectedOutputs: List<String> = listOf("concepts", "examples", "procedures", "skills"),
    val targetUrl: String? = null
)

data class LearningReport(
    val topic: String,
    val summary: String,
    val learnedConcepts: List<String>,
    val sourcesUsed: List<String>,
    val confidence: Float,
    val verifiedOutcomes: List<String>,
    val capabilities: List<String>,
    val unverifiedAreas: List<String>,
    val generatedSkill: Skill?
)

data class PracticeSimulationResult(
    val skillId: String,
    val passed: Boolean,
    val stepsSimulated: Int,
    val feedback: String,
    val accuracyScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)
