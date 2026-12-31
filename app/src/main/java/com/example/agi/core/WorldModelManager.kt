package com.example.agi.core

import android.content.Context
import android.os.BatteryManager
import android.util.Log
import com.example.agi.model.CurrentAppWorldState
import com.example.agi.model.DeviceWorldState
import com.example.agi.model.ExternalWorldState
import com.example.agi.model.StructuredWorldModel
import com.example.agi.model.TaskWorldState
import com.example.agi.model.UserWorldState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Maintains structured, real-time representation of the environment.
 * World
 * ├── Device
 * ├── CurrentApp
 * ├── User
 * ├── Task
 * └── ExternalWorld
 */
class WorldModelManager(private val context: Context) {
    companion object {
        private const val TAG = "WorldModelManager"
    }

    private val _worldModel = MutableStateFlow(buildInitialWorld())
    val worldModel: StateFlow<StructuredWorldModel> = _worldModel.asStateFlow()

    private fun buildInitialWorld(): StructuredWorldModel {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val rawBattery = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val batteryPct = if (rawBattery != null && rawBattery in 0..100) rawBattery else 85

        return StructuredWorldModel(
            device = DeviceWorldState(
                androidVersion = "Android 15 (API 35)",
                batteryPercent = batteryPct,
                isCharging = false,
                networkType = "Wi-Fi 6 (Nominal)",
                isScreenOn = true,
                grantedPermissions = listOf("Accessibility", "Record Audio", "Notifications", "Storage")
            ),
            currentApp = CurrentAppWorldState(
                packageName = context.packageName,
                activityName = "MainActivity",
                visibleElementCount = 18,
                uiTreeSummary = "Primary AI OS Sphere Canvas and Active Panels",
                capabilities = listOf("Screen Reading", "Node Clicking", "Scroll Gestures", "Input Typing")
            ),
            user = UserWorldState(
                currentRequest = null,
                activePreferences = mapOf("voice_speed" to "1.0x", "safety_mode" to "strict", "verbosity" to "concise"),
                operationalContext = "Active in AI OS Workspace"
            ),
            task = TaskWorldState(
                currentGoal = "Cognitive Core Standby",
                activeSteps = listOf("Ambient perception active", "Waiting for trigger or intent"),
                progressPercent = 100,
                status = "Ready"
            ),
            externalWorld = ExternalWorldState(
                connectedServices = listOf("Obsidian Markdown Vault", "Google Calendar API", "Gemini 2.5 Pro"),
                networkReachable = true,
                activeKnowledgePointers = listOf("Accessibility Automation Guide", "Obsidian API")
            )
        )
    }

    fun updateCurrentApp(packageName: String, activityName: String, elementCount: Int, summary: String) {
        val current = _worldModel.value
        _worldModel.value = current.copy(
            currentApp = current.currentApp.copy(
                packageName = packageName,
                activityName = activityName,
                visibleElementCount = elementCount,
                uiTreeSummary = summary
            ),
            lastUpdatedTimestamp = System.currentTimeMillis()
        )
        Log.d(TAG, "Updated World Model App: $packageName/$activityName ($elementCount elements)")
    }

    fun updateTaskState(goal: String, steps: List<String>, progress: Int, status: String) {
        val current = _worldModel.value
        _worldModel.value = current.copy(
            task = current.task.copy(
                currentGoal = goal,
                activeSteps = steps,
                progressPercent = progress,
                status = status
            ),
            lastUpdatedTimestamp = System.currentTimeMillis()
        )
        Log.d(TAG, "Updated World Model Task: [$goal] -> Progress: $progress% ($status)")
    }

    fun updateUserContext(request: String?, operationalContext: String) {
        val current = _worldModel.value
        _worldModel.value = current.copy(
            user = current.user.copy(
                currentRequest = request,
                operationalContext = operationalContext
            ),
            lastUpdatedTimestamp = System.currentTimeMillis()
        )
    }

    fun getSnapshot(): StructuredWorldModel = _worldModel.value
}
