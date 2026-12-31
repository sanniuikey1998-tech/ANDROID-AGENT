package com.example.agents

import android.content.Context
import com.example.actions.ActionExecutor
import com.example.data.model.ActionResult
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState
import com.example.discovery.AppDiscoveryManager

class ActionAgent(
    private val context: Context,
    private val appDiscoveryManager: AppDiscoveryManager,
    private val actionExecutor: ActionExecutor = ActionExecutor(context, appDiscoveryManager)
) {

    suspend fun executeAction(action: AgentAction, currentScreen: ScreenState): ActionResult {
        return actionExecutor.execute(action, currentScreen)
    }
}
