package com.example

import com.example.agents.FailureCategory
import com.example.agents.RecoveryAgent
import com.example.agents.SafetyAgent
import com.example.agents.SafetyRiskLevel
import com.example.agents.VerificationAgent
import com.example.core.planner.TaskPlanner
import com.example.data.model.ActionResult
import com.example.data.model.ActionTarget
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState
import com.example.data.model.UIElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiAgentArchitectureUnitTest {

    private val planner = TaskPlanner()
    private val safetyAgent = SafetyAgent()
    private val recoveryAgent = RecoveryAgent()
    private val verificationAgent = VerificationAgent()

    @Test
    fun testTaskPlannerDecomposesSearchWorkflows() {
        val plan = planner.planGoal("Chrome kholo aur Bitcoin ka price dhoondo")
        assertEquals("web_research", plan.domain)
        assertTrue(plan.steps.size >= 2)
        assertEquals(ActionType.OPEN_APP, plan.steps[0].actionType)

        val domainActions = planner.toDomainActions(plan)
        assertEquals(plan.steps.size, domainActions.size)
    }

    @Test
    fun testTaskPlannerAutonomousLearningGoal() {
        val plan = planner.planGoal("Learn how to play guitar")
        assertEquals("autonomous_learning", plan.domain)
        assertFalse(plan.requiresConfirmation)
    }

    @Test
    fun testSafetyAgentTaxonomyLevels() {
        // Read-only
        val readAction = AgentAction(type = ActionType.READ_SCREEN)
        val readResult = safetyAgent.evaluateAction(readAction)
        assertEquals(SafetyRiskLevel.LEVEL_0_READ_ONLY, readResult.level)
        assertFalse(readResult.requiresUserConfirmation)

        // Normal interaction
        val tapAction = AgentAction(type = ActionType.TAP, target = ActionTarget(text = "Next"))
        val tapResult = safetyAgent.evaluateAction(tapAction)
        assertEquals(SafetyRiskLevel.LEVEL_1_NORMAL_INTERACTION, tapResult.level)
        assertFalse(tapResult.requiresUserConfirmation)

        // Financial / Irreversible
        val payAction = AgentAction(type = ActionType.TAP, target = ActionTarget(text = "Pay $50 Now"))
        val payResult = safetyAgent.evaluateAction(payAction)
        assertEquals(SafetyRiskLevel.LEVEL_4_FINANCIAL_IRREVERSIBLE, payResult.level)
        assertTrue(payResult.requiresUserConfirmation)
    }

    @Test
    fun testVerificationAgentValidatesPackageChange() {
        val action = AgentAction(type = ActionType.OPEN_APP, packageName = "com.android.chrome")
        val preScreen = ScreenState(packageName = "com.example", activityName = "MainActivity")
        val postScreen = ScreenState(packageName = "com.android.chrome", activityName = "ChromeLauncher")
        val execResult = ActionResult(success = true, message = "Launched app")

        val report = verificationAgent.verifyStep(action, execResult, preScreen, postScreen)
        assertTrue(report.isVerified)
        assertTrue(report.elementDetected)
    }

    @Test
    fun testRecoveryAgentGeneratesRecoveryOnElementNotFound() {
        val failedAction = AgentAction(type = ActionType.TAP, target = ActionTarget(text = "Submit Details"))
        val screen = ScreenState(packageName = "com.example.form", activityName = "FormActivity", elements = emptyList())

        val category = recoveryAgent.classifyFailure(failedAction, screen)
        assertEquals(FailureCategory.ELEMENT_NOT_FOUND, category)

        val recovery = recoveryAgent.generateRecovery(failedAction, screen, attemptNumber = 1)
        assertNotNull(recovery)
        assertEquals(ActionType.SCROLL, recovery?.recoveryAction?.type)
    }
}
