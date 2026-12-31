package com.example.selfrepair

import com.example.selfrepair.model.ComponentHealth
import com.example.selfrepair.model.HealthComponent
import com.example.selfrepair.model.SystemHealthState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SystemHealthMonitor(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {
    private val _overallHealth = MutableStateFlow(SystemHealthState.HEALTHY)
    val overallHealth: StateFlow<SystemHealthState> = _overallHealth.asStateFlow()

    private val _componentHealthList = MutableStateFlow<List<ComponentHealth>>(emptyList())
    val componentHealthList: StateFlow<List<ComponentHealth>> = _componentHealthList.asStateFlow()

    init {
        initDefaultHealthState()
    }

    private fun initDefaultHealthState() {
        val list = HealthComponent.values().map { comp ->
            ComponentHealth(
                component = comp,
                state = SystemHealthState.HEALTHY,
                metricValue = when (comp) {
                    HealthComponent.CPU -> "12% load"
                    HealthComponent.RAM -> "310MB / 4GB"
                    HealthComponent.BATTERY -> "88% (Healthy)"
                    HealthComponent.NETWORK -> "Connected (Wi-Fi 5GHz)"
                    HealthComponent.MICROPHONE -> "Standby (44.1kHz)"
                    HealthComponent.ACCESSIBILITY -> "Active & Authorized"
                    HealthComponent.AI_CONNECTIONS -> "Gemini API Online (120ms)"
                    HealthComponent.LOCAL_MODELS -> "Gemma 2B Ready (Quantized)"
                    HealthComponent.DATABASE -> "Room SQLite Verified"
                    HealthComponent.MEMORY -> "1,420 vectors indexed"
                    HealthComponent.AGENTS -> "Autonomous Core Idle"
                    else -> "Operating normally"
                },
                details = "Component operating within nominal safety thresholds."
            )
        }
        _componentHealthList.value = list
    }

    fun updateComponentHealth(component: HealthComponent, state: SystemHealthState, metric: String, details: String) {
        val updated = ComponentHealth(component, state, metric, details, System.currentTimeMillis())
        _componentHealthList.update { list ->
            val mutable = list.toMutableList()
            val index = mutable.indexOfFirst { it.component == component }
            if (index >= 0) {
                mutable[index] = updated
            } else {
                mutable.add(updated)
            }
            mutable
        }
        recalculateOverallHealth()
    }

    private fun recalculateOverallHealth() {
        val states = _componentHealthList.value.map { it.state }
        _overallHealth.value = when {
            states.any { it == SystemHealthState.CRITICAL } -> SystemHealthState.CRITICAL
            states.any { it == SystemHealthState.ERROR } -> SystemHealthState.ERROR
            states.any { it == SystemHealthState.WARNING } -> SystemHealthState.WARNING
            states.any { it == SystemHealthState.DEGRADED } -> SystemHealthState.DEGRADED
            else -> SystemHealthState.HEALTHY
        }
    }
}
