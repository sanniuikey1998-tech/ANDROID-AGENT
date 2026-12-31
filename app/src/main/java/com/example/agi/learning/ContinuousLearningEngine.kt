package com.example.agi.learning

import android.util.Log
import com.example.agi.model.AbstractConceptNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LearnedSkillWorkflow(
    val id: String = java.util.UUID.randomUUID().toString(),
    val skillName: String,
    val domain: String,
    val repetitionCount: Int = 1,
    val executionLevel: SkillExecutionLevel = SkillExecutionLevel.EXPLORATORY,
    val steps: List<String>,
    val verifiedSuccessRate: Float = 0.9f,
    val generalizedConcepts: List<String> = emptyList()
)

enum class SkillExecutionLevel(val label: String) {
    EXPLORATORY("1st: Exploratory UI Discovery"),
    STRUCTURED("2nd: Structured Layout Reuse"),
    OPTIMIZED_MACRO("3rd+: Optimized Autonomous Macro")
}

/**
 * Continuous Learning Loop & Transfer Learning across Android apps & domains.
 * OBSERVE → LEARN → PRACTICE → VERIFY → GENERALIZE → STORE → REUSE
 */
class ContinuousLearningEngine {
    companion object {
        private const val TAG = "ContinuousLearning"
    }

    private val _learnedSkills = MutableStateFlow<List<LearnedSkillWorkflow>>(buildInitialSkills())
    val learnedSkills: StateFlow<List<LearnedSkillWorkflow>> = _learnedSkills.asStateFlow()

    private fun buildInitialSkills(): List<LearnedSkillWorkflow> {
        return listOf(
            LearnedSkillWorkflow(
                skillName = "Send Markdown Note to Daily Vault",
                domain = "Obsidian Automation",
                repetitionCount = 8,
                executionLevel = SkillExecutionLevel.OPTIMIZED_MACRO,
                steps = listOf("Query Daily Note title", "Format Markdown heading", "Append text via File IO", "Broadcast sync event"),
                verifiedSuccessRate = 0.98f,
                generalizedConcepts = listOf("Atomic note append", "Filesystem IO abstraction")
            ),
            LearnedSkillWorkflow(
                skillName = "Extract Structured Table from Screen",
                domain = "Android Accessibility",
                repetitionCount = 4,
                executionLevel = SkillExecutionLevel.STRUCTURED,
                steps = listOf("Traverse root node", "Identify RecyclerView/ListView", "Extract child TextView text", "Format as TSV/JSON"),
                verifiedSuccessRate = 0.94f,
                generalizedConcepts = listOf("Scrollable list inspection", "Node tree traversal")
            )
        )
    }

    fun recordSuccessfulTaskExecution(skillName: String, domain: String, steps: List<String>) {
        val current = _learnedSkills.value.toMutableList()
        val index = current.indexOfFirst { it.skillName.equals(skillName, ignoreCase = true) }

        if (index >= 0) {
            val existing = current[index]
            val newCount = existing.repetitionCount + 1
            val newLevel = when {
                newCount >= 3 -> SkillExecutionLevel.OPTIMIZED_MACRO
                newCount == 2 -> SkillExecutionLevel.STRUCTURED
                else -> SkillExecutionLevel.EXPLORATORY
            }
            val updated = existing.copy(
                repetitionCount = newCount,
                executionLevel = newLevel,
                verifiedSuccessRate = ((existing.verifiedSuccessRate * 4 + 1.0f) / 5).coerceIn(0.1f, 1.0f)
            )
            current[index] = updated
            Log.i(TAG, "Reinforced skill: $skillName (Reps=$newCount, Level=${newLevel.label})")
        } else {
            val newSkill = LearnedSkillWorkflow(
                skillName = skillName,
                domain = domain,
                repetitionCount = 1,
                executionLevel = SkillExecutionLevel.EXPLORATORY,
                steps = steps,
                verifiedSuccessRate = 0.90f
            )
            current.add(0, newSkill)
            Log.i(TAG, "Created new learned skill: $skillName ($domain)")
        }

        _learnedSkills.value = current
    }

    fun getOptimalWorkflow(skillName: String): LearnedSkillWorkflow? {
        return _learnedSkills.value.find { it.skillName.contains(skillName, ignoreCase = true) }
    }
}
