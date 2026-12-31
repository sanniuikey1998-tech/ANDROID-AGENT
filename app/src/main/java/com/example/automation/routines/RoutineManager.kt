package com.example.automation.routines

import android.util.Log
import com.example.data.db.entities.RoutineEntity
import com.example.data.repository.AgentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class RoutineManager(
    private val repository: AgentRepository,
    private val onExecuteRoutineGoal: (String) -> Unit,
    private val scope: CoroutineScope
) {
    companion object {
        private const val TAG = "RoutineManager"
    }

    val routines: Flow<List<RoutineEntity>> = repository.allRoutines

    init {
        scope.launch(Dispatchers.IO) {
            seedDefaultRoutinesIfEmpty()
            runTimeScheduleLoop()
        }
    }

    private suspend fun runTimeScheduleLoop() {
        val hhMmFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        var lastCheckedMinute = ""
        while (scope.isActive) {
            val currentMinute = hhMmFormat.format(Date())
            if (currentMinute != lastCheckedMinute) {
                lastCheckedMinute = currentMinute
                try {
                    checkTimeTrigger(currentMinute)
                } catch (e: Exception) {
                    Log.w(TAG, "Schedule check error: ${e.message}")
                }
            }
            delay(30_000L)
        }
    }

    suspend fun createRoutine(
        name: String,
        description: String,
        triggerType: String,
        triggerValue: String,
        goalInstruction: String
    ): String {
        val id = UUID.randomUUID().toString()
        val routine = RoutineEntity(
            id = id,
            name = name,
            description = description,
            triggerType = triggerType,
            triggerValue = triggerValue,
            goalInstruction = goalInstruction,
            isEnabled = true,
            createdAt = System.currentTimeMillis()
        )
        repository.saveRoutine(routine)
        Log.i(TAG, "Registered new autonomous routine: \"$name\" ($triggerType -> $triggerValue)")
        return id
    }

    suspend fun toggleRoutine(id: String, enabled: Boolean) {
        val current = repository.getRoutineById(id)
        if (current != null) {
            repository.updateRoutine(current.copy(isEnabled = enabled))
        }
    }

    suspend fun deleteRoutine(id: String) {
        repository.deleteRoutine(id)
    }

    suspend fun checkVoiceTrigger(voiceCommand: String): Boolean {
        val lower = voiceCommand.lowercase(Locale.ROOT).trim()
        val enabledRoutines = repository.getEnabledRoutines()

        for (routine in enabledRoutines) {
            if (routine.triggerType == "VOICE_COMMAND") {
                val triggerVal = routine.triggerValue.lowercase(Locale.ROOT)
                if (lower.contains(triggerVal)) {
                    Log.i(TAG, "Fired routine \"${routine.name}\" matching voice trigger: \"${routine.triggerValue}\"")
                    executeRoutine(routine)
                    return true
                }
            }
        }
        return false
    }

    suspend fun checkNotificationTrigger(packageName: String, title: String, text: String): Boolean {
        val combined = "$packageName $title $text".lowercase(Locale.ROOT)
        val enabledRoutines = repository.getEnabledRoutines()

        for (routine in enabledRoutines) {
            if (routine.triggerType == "NOTIFICATION") {
                val triggerVal = routine.triggerValue.lowercase(Locale.ROOT)
                if (triggerVal.isNotBlank() && combined.contains(triggerVal)) {
                    Log.i(TAG, "Fired notification routine \"${routine.name}\" for $packageName")
                    executeRoutine(routine)
                    return true
                }
            }
        }
        return false
    }

    suspend fun checkTimeTrigger(currentHhMm: String): Boolean {
        val enabledRoutines = repository.getEnabledRoutines()
        for (routine in enabledRoutines) {
            if (routine.triggerType == "TIME_SCHEDULE" && routine.triggerValue.trim() == currentHhMm) {
                Log.i(TAG, "Fired scheduled routine \"${routine.name}\" at $currentHhMm")
                executeRoutine(routine)
                return true
            }
        }
        return false
    }

    suspend fun executeRoutine(routine: RoutineEntity) {
        repository.updateRoutine(
            routine.copy(
                executionCount = routine.executionCount + 1,
                lastExecutedTimestamp = System.currentTimeMillis()
            )
        )
        repository.log(
            level = "ACTION",
            title = "Routine Fired: ${routine.name}",
            message = "Triggered goal: \"${routine.goalInstruction}\""
        )
        onExecuteRoutineGoal(routine.goalInstruction)
    }

    private suspend fun seedDefaultRoutinesIfEmpty() {
        if (repository.getRoutineCount() == 0) {
            createRoutine(
                name = "Morning Briefing",
                description = "Daily morning news and schedule summary",
                triggerType = "VOICE_COMMAND",
                triggerValue = "morning routine",
                goalInstruction = "Tell me today's news briefing and my daily schedule"
            )
            createRoutine(
                name = "Study Mode",
                description = "Enables study environment and launches notes",
                triggerType = "VOICE_COMMAND",
                triggerValue = "study mode",
                goalInstruction = "Open Notes and prepare study workspace"
            )
        }
    }
}
