package com.example.proactive.world

import android.content.Context
import android.util.Log
import com.example.proactive.model.AttentionState
import com.example.proactive.model.DeviceContextState
import com.example.proactive.model.PersonalWorldModel
import com.example.proactive.model.UserContextSnapshot
import com.example.proactive.model.UserOperationalModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manages the user's non-sensitive operational world model and real-time device context.
 */
class PersonalWorldManager(
    private val context: Context
) {
    companion object {
        private const val TAG = "PersonalWorldManager"
    }

    private val _worldModel = MutableStateFlow(
        PersonalWorldModel(
            deviceContext = DeviceContextState(),
            userOperationalModel = UserOperationalModel(),
            attentionState = AttentionState.AVAILABLE,
            activeProject = "General Productivity",
            activeGoal = null,
            currentTaskDescription = "Ready for voice or proactive assistance",
            recentActivityLog = listOf("System initialized", "Knowledge graph synchronized")
        )
    )
    val worldModel: StateFlow<PersonalWorldModel> = _worldModel.asStateFlow()

    fun updateCurrentApp(packageName: String, label: String, activityName: String? = null) {
        val current = _worldModel.value
        val updatedDevice = current.deviceContext.copy(
            currentAppPackage = packageName,
            currentAppLabel = label,
            currentActivityName = activityName ?: "Main",
            timestamp = System.currentTimeMillis()
        )

        val updatedActivities = (listOf("Switched to $label") + current.recentActivityLog).take(15)

        _worldModel.value = current.copy(
            deviceContext = updatedDevice,
            recentActivityLog = updatedActivities,
            lastUpdated = System.currentTimeMillis()
        )
        Log.d(TAG, "World Model updated app: $label ($packageName)")
    }

    fun updateAttentionState(state: AttentionState) {
        _worldModel.value = _worldModel.value.copy(
            attentionState = state,
            lastUpdated = System.currentTimeMillis()
        )
        Log.d(TAG, "Attention state updated: ${state.displayName}")
    }

    fun setActiveProject(projectName: String) {
        _worldModel.value = _worldModel.value.copy(
            activeProject = projectName,
            lastUpdated = System.currentTimeMillis()
        )
    }

    fun setActiveGoal(goal: String?, taskDescription: String? = null) {
        val current = _worldModel.value
        val updatedActivities = if (goal != null) {
            (listOf("Started goal: $goal") + current.recentActivityLog).take(15)
        } else {
            current.recentActivityLog
        }

        _worldModel.value = current.copy(
            activeGoal = goal,
            currentTaskDescription = taskDescription ?: (goal ?: "Ready"),
            recentActivityLog = updatedActivities,
            lastUpdated = System.currentTimeMillis()
        )
    }

    fun updateDeviceSignals(battery: Int, isCharging: Boolean, isWifi: Boolean) {
        val current = _worldModel.value
        _worldModel.value = current.copy(
            deviceContext = current.deviceContext.copy(
                batteryPercent = battery,
                isCharging = isCharging,
                isWifiConnected = isWifi,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun getSnapshot(): UserContextSnapshot {
        val wm = _worldModel.value
        val timeFormat = SimpleDateFormat("HH", Locale.getDefault())
        val hour = timeFormat.format(Date()).toIntOrNull() ?: 12
        val timeOfDay = when (hour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..21 -> "Evening"
            else -> "Night"
        }

        return UserContextSnapshot(
            currentApp = wm.deviceContext.currentAppLabel,
            activeTaskGoal = wm.activeGoal,
            recentActivities = wm.recentActivityLog,
            activeProject = wm.activeProject,
            currentAttentionState = wm.attentionState,
            timeOfDayDesc = timeOfDay,
            isUserInteracting = wm.attentionState == AttentionState.AVAILABLE
        )
    }
}
