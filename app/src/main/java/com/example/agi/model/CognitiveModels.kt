package com.example.agi.model

/**
 * Functional computational interaction states for the cognitive agent.
 * Note: These are purely computational operational heuristics influencing
 * response style and planning behaviors, not subjective emotional states.
 */
enum class ComputationalEmotionState(val displayName: String, val description: String) {
    CALM("Calm", "Nominal baseline processing state"),
    FOCUSED("Focused", "High attentional allocation on complex multi-step reasoning"),
    CURIOUS("Curious", "Active exploratory retrieval and information-gain gathering"),
    CONFUSED("Perplexed", "Conflicting sensory or contextual inputs detected"),
    UNCERTAIN("Uncertain", "Low confidence score; evaluating safe alternatives or clarification"),
    SUCCESSFUL("Successful", "Goal verification verified and experience reinforced"),
    ERROR_RECOVERY("Error Recovery", "Active fallback execution and strategy revision")
}

/**
 * 6-Level Autonomy scale controlled explicitly by the user.
 */
enum class AutonomyLevelAGI(val level: Int, val title: String, val description: String) {
    LEVEL_0_MANUAL(0, "Manual", "AI purely waits for explicit step-by-step commands."),
    LEVEL_1_ASSISTED(1, "Assisted", "AI recommends actions and presents suggestions."),
    LEVEL_2_EXECUTION(2, "Execution", "AI executes individual approved tasks."),
    LEVEL_3_AUTONOMOUS(3, "Autonomous", "AI autonomously executes approved multi-step plans."),
    LEVEL_4_ADAPTIVE(4, "Adaptive", "AI learns, optimizes workflows, and acquires reusable skills."),
    LEVEL_5_RESEARCH(5, "Research", "AI independently researches user-approved topics.")
}

/**
 * 22-step complete AGI Cognitive Loop stages.
 */
enum class CognitiveLoopStageAGI(val stageIndex: Int, val label: String, val description: String) {
    PERCEIVE(1, "Perceive", "Acquiring sensory inputs from UI, sensors, and voice"),
    UNDERSTAND(2, "Understand", "Semantic parsing and intent recognition"),
    UPDATE_WORLD_MODEL(3, "Update World Model", "Synchronizing internal world state"),
    UPDATE_SELF_MODEL(4, "Update Self Model", "Updating operational capability & confidence"),
    RECALL_MEMORY(5, "Recall Memory", "Associative memory and concept retrieval"),
    FORM_GOAL(6, "Form Goal", "Hierarchical goal representation"),
    PLAN(7, "Plan", "Multi-horizon action plan generation"),
    SELECT_MODEL(8, "Select Model", "Dynamic model routing"),
    SELECT_AGENT(9, "Select Agent", "Specialized sub-agent allocation"),
    SELECT_TOOL(10, "Select Tool", "Tool and API capability resolution"),
    PREDICT_RESULT(11, "Predict Result", "Counterfactual outcome simulation"),
    REQUEST_CONFIRMATION(12, "Request Confirmation", "Checking safety boundaries and approvals"),
    ACT(13, "Act", "Executing verified action via API or UI automation"),
    OBSERVE(14, "Observe", "Capturing state transition & UI feedback"),
    VERIFY(15, "Verify", "Comparing observed result with expected result"),
    REFLECT(16, "Reflect", "Metacognitive error analysis & causal attribution"),
    LEARN(17, "Learn", "Distilling experience into parameterized memory"),
    GENERALIZE(18, "Generalize", "Extracting cross-domain transfer principles"),
    UPDATE_MEMORY(19, "Update Memory", "Storing structured episodic and semantic graph nodes"),
    UPDATE_SKILL(20, "Update Skill", "Compiling reusable macro workflows"),
    RESPOND(21, "Respond", "Communicating crisp status & synthesis to user"),
    WAIT_NEXT_EVENT(22, "Standby", "Energy-efficient ambient monitoring")
}

data class DeviceWorldState(
    val androidVersion: String = "Android 15 (API 35)",
    val batteryPercent: Int = 88,
    val isCharging: Boolean = false,
    val networkType: String = "Wi-Fi (High Bandwidth)",
    val isScreenOn: Boolean = true,
    val grantedPermissions: List<String> = listOf("Accessibility", "Microphone", "Storage", "Notifications")
)

data class CurrentAppWorldState(
    val packageName: String = "com.example.aistudio",
    val activityName: String = "MainActivity",
    val visibleElementCount: Int = 14,
    val uiTreeSummary: String = "Main neural canvas with active voice visualizer",
    val capabilities: List<String> = listOf("Accessibility Actions", "Screen Reading", "Deep Link Intent")
)

data class UserWorldState(
    val currentRequest: String? = null,
    val activePreferences: Map<String, String> = mapOf("verbosity" to "concise", "theme" to "dark"),
    val operationalContext: String = "Interacting with AI OS workspace"
)

data class TaskWorldState(
    val currentGoal: String = "Idle Standby",
    val activeSteps: List<String> = emptyList(),
    val progressPercent: Int = 100,
    val status: String = "Ready"
)

data class ExternalWorldState(
    val connectedServices: List<String> = listOf("Obsidian Vault", "Google Calendar API", "Gemini 2.5 Pro"),
    val networkReachable: Boolean = true,
    val activeKnowledgePointers: List<String> = listOf("Android Accessibility Node API", "Obsidian REST API")
)

/**
 * Structured environmental state representation.
 */
data class StructuredWorldModel(
    val device: DeviceWorldState = DeviceWorldState(),
    val currentApp: CurrentAppWorldState = CurrentAppWorldState(),
    val user: UserWorldState = UserWorldState(),
    val task: TaskWorldState = TaskWorldState(),
    val externalWorld: ExternalWorldState = ExternalWorldState(),
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

/**
 * Internal operational representation of the agent's self.
 */
data class StructuredSelfModel(
    val currentModel: String = "gemini-2.5-pro",
    val currentProvider: String = "Google DeepMind",
    val availableTools: List<String> = listOf(
        "AccessibilityNavigator", "ObsidianSyncTool", "VoiceSynthesizer",
        "AppLauncher", "WebSearchTool", "MemoryStore", "NeuralGraphRouter"
    ),
    val availablePermissions: List<String> = listOf(
        "RECORD_AUDIO", "ACCESSIBILITY_SERVICE", "POST_NOTIFICATIONS", "READ_MEDIA"
    ),
    val capabilities: Map<String, Boolean> = mapOf(
        "screen_reading" to true,
        "accessibility_click" to true,
        "vision_parsing" to true,
        "local_llm_cache" to true,
        "gemini_cloud_api" to true,
        "internet_access" to true,
        "unrestricted_financial_checkout" to false,
        "biometric_bypass" to false
    ),
    val capabilityConfidence: Map<String, Float> = mapOf(
        "screen_reading" to 0.95f,
        "accessibility_click" to 0.92f,
        "vision_parsing" to 0.94f,
        "knowledge_synthesis" to 0.97f,
        "code_generation" to 0.96f
    ),
    val currentGoal: String = "Standby & Assist",
    val currentTask: String = "Ready for user voice or touch intent",
    val reasoningState: String = "Nominal",
    val memoryContextTokens: Int = 3420,
    val knownLimitations: List<String> = listOf(
        "Cannot perform financial checkout without explicit biometric/user approval",
        "Cannot bypass Android OS secure lockscreen",
        "Microphone background listening relies on foreground service notification"
    ),
    val currentErrors: List<String> = emptyList(),
    val resourceUsageRamMb: Int = 184,
    val resourceUsageCpuPercent: Int = 4,
    val currentAutonomyLevel: AutonomyLevelAGI = AutonomyLevelAGI.LEVEL_3_AUTONOMOUS,
    val overallConfidence: Float = 0.95f
)
