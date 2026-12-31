package com.example.selfrepair

import com.example.selfrepair.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class RecoveryPlanner {

    private val _taskCheckpoints = MutableStateFlow<Map<String, TaskCheckpoint>>(emptyMap())
    val taskCheckpoints: StateFlow<Map<String, TaskCheckpoint>> = _taskCheckpoints.asStateFlow()

    private val repairAttemptCounters = ConcurrentHashMap<String, Int>()
    private val maxAllowedAttempts = 3

    /**
     * Checks if auto-repair is permitted under Safe Repair Policy.
     */
    fun isSafeToAutoRepair(diagnosis: ErrorDiagnosis): Boolean {
        // Strict guard: Never auto-repair security, credentials, or destructive actions
        if (diagnosis.affectedComponent == HealthComponent.BATTERY && diagnosis.severity == Severity.CRITICAL) {
            return false
        }
        if (diagnosis.recommendedLevel == RepairLevel.LEVEL_8_USER_INTERVENTION) {
            return false
        }

        // Anti-Infinite-Loop check
        val attempts = repairAttemptCounters.getOrDefault(diagnosis.errorType.name, 0)
        if (attempts >= maxAllowedAttempts) {
            return false // Loop detected: Halt auto repair and ask user!
        }

        return diagnosis.confidence != RepairConfidence.LOW
    }

    fun recordAttempt(errorTypeName: String): Int {
        return repairAttemptCounters.compute(errorTypeName) { _, existing -> (existing ?: 0) + 1 } ?: 1
    }

    fun resetAttempt(errorTypeName: String) {
        repairAttemptCounters.remove(errorTypeName)
    }

    fun saveTaskCheckpoint(taskId: String, taskTitle: String, completedSteps: List<String>, remainingSteps: List<String>, state: Map<String, String>): TaskCheckpoint {
        val checkpoint = TaskCheckpoint(
            checkpointId = UUID.randomUUID().toString().take(8),
            taskId = taskId,
            taskTitle = taskTitle,
            completedSteps = completedSteps,
            remainingSteps = remainingSteps,
            snapshotState = state
        )
        _taskCheckpoints.update { it + (taskId to checkpoint) }
        return checkpoint
    }

    fun getTaskCheckpoint(taskId: String): TaskCheckpoint? {
        return _taskCheckpoints.value[taskId]
    }
}
