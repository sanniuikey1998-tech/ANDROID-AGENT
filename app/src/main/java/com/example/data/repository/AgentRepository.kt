package com.example.data.repository

import com.example.data.db.dao.AgentDao
import com.example.data.db.entities.ActionLogEntity
import com.example.data.db.entities.TaskEntity
import com.example.data.db.entities.UserPreferenceEntity
import com.example.data.db.entities.WorkflowEntity
import kotlinx.coroutines.flow.Flow

class AgentRepository(private val dao: AgentDao) {

    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    val allLogs: Flow<List<ActionLogEntity>> = dao.getAllLogs()
    val allWorkflows: Flow<List<WorkflowEntity>> = dao.getAllWorkflows()
    val allPreferences: Flow<List<UserPreferenceEntity>> = dao.getAllPreferences()

    suspend fun saveTask(task: TaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun clearTasks() = dao.clearAllTasks()

    suspend fun log(level: String, title: String, message: String, actionType: String? = null, timeMs: Long = 0) {
        dao.insertLog(
            ActionLogEntity(
                level = level,
                title = title,
                message = message,
                actionType = actionType,
                executionTimeMs = timeMs
            )
        )
    }

    suspend fun clearLogs() = dao.clearLogs()

    suspend fun saveWorkflow(workflow: WorkflowEntity) = dao.insertWorkflow(workflow)
    suspend fun updateWorkflow(workflow: WorkflowEntity) = dao.updateWorkflow(workflow)
    suspend fun deleteWorkflow(id: String) = dao.deleteWorkflowById(id)

    suspend fun getPreference(key: String): String? = dao.getPreference(key)
    suspend fun setPreference(key: String, value: String) = dao.setPreference(UserPreferenceEntity(key, value))

    val allRoutines: Flow<List<com.example.data.db.entities.RoutineEntity>> = dao.getAllRoutines()
    suspend fun getEnabledRoutines() = dao.getEnabledRoutines()
    suspend fun getRoutineById(id: String) = dao.getRoutineById(id)
    suspend fun getRoutineCount() = dao.getRoutineCount()
    suspend fun saveRoutine(routine: com.example.data.db.entities.RoutineEntity) = dao.insertRoutine(routine)
    suspend fun updateRoutine(routine: com.example.data.db.entities.RoutineEntity) = dao.updateRoutine(routine)
    suspend fun deleteRoutine(id: String) = dao.deleteRoutineById(id)
}
