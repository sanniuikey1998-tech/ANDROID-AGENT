package com.example.agents

import com.example.core.agent.AgentBrain
import com.example.core.agent.AgentBrainState

class MasterAgent(
    private val agentBrain: AgentBrain
) {

    val brainState = agentBrain.brainState
    val activeStatus = agentBrain.activeStatus

    fun processUserIntent(input: String) {
        agentBrain.processGoal(input)
    }

    fun emergencyStop() {
        agentBrain.triggerEmergencyStop("MASTER_AGENT_OVERRIDE")
    }
}
