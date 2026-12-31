package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AgentApplication
import com.example.data.db.entities.ActionLogEntity
import com.example.data.db.entities.TaskEntity
import com.example.data.db.entities.WorkflowEntity
import com.example.data.model.AgentAction
import com.example.data.model.AgentState
import com.example.data.model.AgentTask
import com.example.language.LanguageDetectionResult
import com.example.language.ResponseLanguageMode
import com.example.learning.model.KnowledgeEntity
import com.example.learning.model.LearningReport
import com.example.learning.model.Skill
import com.example.memory.model.ComposedMemory
import com.example.memory.model.Memory
import com.example.memory.model.MemorySearchResult
import com.example.obsidian.model.ObsidianConnectionState
import com.example.obsidian.model.ObsidianNote
import com.example.obsidian.model.ObsidianSyncResult
import com.example.obsidian.model.ObsidianVaultStats
import com.example.personality.ConversationTurn
import com.example.personality.PersonalityStyle
import com.example.personality.ResponseLength
import com.example.security.PermissionStatus
import com.example.voice.MicState
import com.example.voice.VoiceController
import com.example.voice.VoiceMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenTab {
    HOME,
    VOICE_AGENT,
    HANDS_FREE,
    SELF_REPAIR,
    DEVELOPER_OPTIONS,
    PROACTIVE,
    AGI_COGNITIVE,
    AGENT_MONITOR,
    TASKS,
    MEMORY,
    OBSIDIAN,
    LOGS,
    PERMISSIONS,
    SETTINGS,
    HELP
}

data class AgentSettingsState(
    val selectedModel: String = "gemini-2.5-flash",
    val personalityStyle: PersonalityStyle = PersonalityStyle.FRIENDLY,
    val responseLength: ResponseLength = ResponseLength.SHORT,
    val isPrivacyFilterEnabled: Boolean = true,
    val confirmHighRiskActions: Boolean = true,
    val speechRate: Float = 1.0f,
    val languageMode: ResponseLanguageMode = ResponseLanguageMode.AUTO,
    val offlineFallbackEnabled: Boolean = true
)

class AgentViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AgentApplication
    val agent = app.autonomousAgent
    private val repository = app.repository
    private val permissionManager = app.permissionManager
    val memoryManager = app.memoryManager
    val learningEngine = app.autonomousLearningEngine
    val voiceController: VoiceController = app.voiceController

    private val _selectedTab = MutableStateFlow(ScreenTab.HOME)
    val selectedTab: StateFlow<ScreenTab> = _selectedTab.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _permissionStatus = MutableStateFlow(permissionManager.getStatus())
    val permissionStatus: StateFlow<PermissionStatus> = _permissionStatus.asStateFlow()

    private val _settings = MutableStateFlow(AgentSettingsState())
    val settings: StateFlow<AgentSettingsState> = _settings.asStateFlow()

    val agentState: StateFlow<AgentState> = agent.agentState
    val currentTask: StateFlow<AgentTask?> = agent.currentTask
    val pendingConfirmationAction: StateFlow<AgentAction?> = agent.pendingConfirmationAction

    // Language Intelligence & Personality states
    val detectedLanguageState: StateFlow<LanguageDetectionResult> = agent.languageMemory.currentLanguageState
    val preferredLanguageMode: StateFlow<ResponseLanguageMode> = agent.languageMemory.preferredMode
    val personalityStyle: StateFlow<PersonalityStyle> = agent.contextManager.personalityStyle
    val responseLength: StateFlow<ResponseLength> = agent.contextManager.responseLength

    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLogs: StateFlow<List<ActionLogEntity>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWorkflows: StateFlow<List<WorkflowEntity>> = repository.allWorkflows
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Memory & Learning States
    val memories: StateFlow<List<Memory>> = memoryManager.observeMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val composedMemories: StateFlow<List<ComposedMemory>> = memoryManager.observeComposed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<Skill>> = learningEngine.skillRegistry.observeSkills()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val knowledgeList: StateFlow<List<KnowledgeEntity>> = learningEngine.observeKnowledge()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _memorySearchResults = MutableStateFlow<List<MemorySearchResult>>(emptyList())
    val memorySearchResults: StateFlow<List<MemorySearchResult>> = _memorySearchResults.asStateFlow()

    private val _memorySearchQuery = MutableStateFlow("")
    val memorySearchQuery: StateFlow<String> = _memorySearchQuery.asStateFlow()

    private val _latestLearningReport = MutableStateFlow<LearningReport?>(null)
    val latestLearningReport: StateFlow<LearningReport?> = _latestLearningReport.asStateFlow()

    private val _isLearningActive = MutableStateFlow(false)
    val isLearningActive: StateFlow<Boolean> = _isLearningActive.asStateFlow()

    private val _isDemonstrationActive = MutableStateFlow(false)
    val isDemonstrationActive: StateFlow<Boolean> = _isDemonstrationActive.asStateFlow()

    // Voice states from centralized VoiceController
    val voiceMode: StateFlow<VoiceMode> = voiceController.voiceMode
    val micState: StateFlow<MicState> = voiceController.micState
    val rmsDb: StateFlow<Float> = voiceController.rmsDb
    val lastRecognizedVoiceText: StateFlow<String> = voiceController.lastRecognizedText

    // Proactive Intelligence & Personal World Model flows
    val personalWorldModel: StateFlow<com.example.proactive.model.PersonalWorldModel> = app.personalWorldManager.worldModel
    val knowledgeGraph: StateFlow<com.example.proactive.model.AutonomousKnowledgeGraph> = app.knowledgeGraphManager.graph
    val userAttentionState: StateFlow<com.example.proactive.model.AttentionState> = app.userAttentionModel.attentionState
    val currentPredictions: StateFlow<List<com.example.proactive.model.IntentPrediction>> = app.intentPredictionEngine.currentPredictions
    val activeProactiveSuggestion: StateFlow<com.example.proactive.model.IntentPrediction?> = app.proactiveCognitiveLoop.activeSuggestion
    val habitPatterns: StateFlow<List<com.example.proactive.model.HabitPattern>> = app.habitModel.habits
    val routineDefinitions: StateFlow<List<com.example.proactive.model.RoutineDefinition>> = app.routineDiscoveryEngine.routines
    val autonomyBoundaries: StateFlow<Map<com.example.proactive.model.AutonomyBoundaryCategory, com.example.proactive.model.AutonomyLevel>> = app.autonomyBoundaryManager.boundaries
    val cognitiveStage: StateFlow<com.example.proactive.model.CognitiveStage> = app.executiveController.cognitiveStage
    val proactiveMetrics: StateFlow<com.example.proactive.model.ProactiveMetrics> = app.executiveController.proactiveMetrics
    val modelPerformanceTelemetry = app.selfImprovingModelRouter.telemetry
    val longHorizonGoals: StateFlow<List<com.example.proactive.model.LongHorizonGoal>> = app.longHorizonPlanner.longHorizonGoals
    val preparedResources: StateFlow<List<com.example.proactive.executive.PreparedContextResource>> = app.anticipatoryAssistanceManager.preparedResources

    // AGI-Inspired Cognitive Architecture Flows
    val agiCurrentStage = app.agiGlobalWorkspace.currentStage
    val agiEmotionState = app.agiGlobalWorkspace.emotionState
    val agiSelfModel = app.agiSelfModelManager.selfModel
    val agiWorldModel = app.agiWorldModelManager.worldModel
    val agiIntrospectionReport = app.agiIntrospectionEngine.latestReport
    val agiMetaTraces = app.agiMetaCognitionEngine.metacognitionHistory
    val agiWorkspaceBroadcasts = app.agiGlobalWorkspace.workspaceBroadcasts
    val agiLearnedSkills = app.agiContinuousLearningEngine.learnedSkills
    val agiAbstractConcepts = app.agiAbstractConceptManager.concepts
    val agiGoals = app.agiGoalManager.goals
    val agiImprovements = app.agiSelfImprovementEngine.improvements
    val agiBenchmarkResults = app.agiBenchmarkSuite.benchmarkResults

    // Hands-Free & Screen-Off Flows
    val handsFreeMicState = app.handsFreeModeManager.micState
    val handsFreeSettings = app.handsFreeModeManager.settings
    val handsFreeIsScreenLocked = app.handsFreeModeManager.isScreenLocked
    val handsFreeIsScreenOn = app.handsFreeModeManager.isScreenOn
    val handsFreeVoiceStatus = app.voiceIdentityManager.voiceStatus
    val handsFreeVoiceConfidence = app.voiceIdentityManager.confidenceScore
    val handsFreeActiveSession = app.handsFreeModeManager.activeSession
    val handsFreeLastSpokenResponse = app.handsFreeModeManager.lastSpokenResponse
    val handsFreeCommandHistory = app.handsFreeModeManager.commandHistory
    val handsFreeRecentInteractions = app.screenInteractionEngine.recentInteractions

    // Autonomous Self-Repair Flows
    val selfRepairOverallHealth = app.systemHealthMonitor.overallHealth
    val selfRepairComponentHealthList = app.systemHealthMonitor.componentHealthList
    val selfRepairAuditLogs = app.selfRepairEngine.auditLogs
    val selfRepairErrorKnowledgeGraph = app.selfRepairEngine.errorKnowledgeGraph
    val selfRepairDiagnosticResults = app.systemDiagnosticEngine.diagnosticResults
    val selfRepairIsRunningDiagnostics = app.systemDiagnosticEngine.isRunningDiagnostics
    val selfRepairLastMessage = app.selfRepairEngine.lastRepairMessage

    // Developer Mode Flows
    val developerModeEnabled = app.developerModeManager.isDeveloperModeEnabled
    val developerVerboseLogging = app.developerModeManager.isVerboseLogging
    val developerCrashInterceptorActive = app.developerModeManager.isCrashInterceptorActive
    val developerIsPerformingAutoFix = app.developerModeManager.isPerformingAutoFix
    val developerLastAutoFixReport = app.developerModeManager.lastAutoFixReport
    val developerSystemMetrics = app.developerModeManager.systemMetrics
    val developerCapturedLogs = app.developerModeManager.capturedLogs

    // Fast Path & Error Boundary Flows (Modules 249-264)
    val isFastModeActive = app.autonomousAgent.conversationMode.isFastModeActive
    val lastClassification = app.autonomousAgent.conversationMode.lastClassification
    val errorBoundaryDomainStates = app.autonomousAgent.errorBoundary.domainStates
    val userObservabilityLogs = app.autonomousAgent.observabilityLogger.userLogs
    val developerObservabilityLogs = app.autonomousAgent.observabilityLogger.developerLogs

    init {
        viewModelScope.launch {
            voiceController.lastRecognizedText.collect { text ->
                if (text.isNotBlank()) {
                    _inputText.value = text
                }
            }
        }
    }

    fun acceptProactiveSuggestion(prediction: com.example.proactive.model.IntentPrediction) {
        app.proactiveCognitiveLoop.acceptSuggestion(prediction)
        executeGoal(prediction.suggestedGoalOrCommand)
    }

    fun dismissProactiveSuggestion(prediction: com.example.proactive.model.IntentPrediction) {
        app.proactiveCognitiveLoop.dismissSuggestion(prediction)
    }

    fun updateAutonomyBoundary(category: com.example.proactive.model.AutonomyBoundaryCategory, level: com.example.proactive.model.AutonomyLevel) {
        app.autonomyBoundaryManager.setAutonomyLevel(category, level)
    }

    fun triggerProactiveCycle() {
        viewModelScope.launch {
            app.proactiveCognitiveLoop.executeCognitiveCycle("Manual Trigger")
        }
    }

    // AGI Actions
    fun triggerAgiCognitiveCycle(forcedGoal: String? = null) {
        viewModelScope.launch {
            app.agiCognitiveCore.runCognitiveCycle(forcedGoal)
        }
    }

    fun setAgiAutonomyLevel(level: com.example.agi.model.AutonomyLevelAGI) {
        app.agiCognitiveCore.setAutonomyLevel(level)
    }

    fun runAgiBenchmarks() {
        viewModelScope.launch {
            app.agiBenchmarkSuite.runBenchmarkSuite()
        }
    }

    fun runAgiConsolidation() {
        viewModelScope.launch {
            app.agiConsolidationEngine.runConsolidationPass()
        }
    }

    fun applyAgiImprovement(id: String) {
        app.agiSelfImprovementEngine.applyImprovement(id)
    }

    fun emergencyStopAgi() {
        app.agiCognitiveCore.stop()
        agent.stopAgent()
    }

    fun resetAgiCognitiveMemory() {
        viewModelScope.launch {
            app.agiGlobalWorkspace.clearHistory()
            app.agiSelfModelManager.clearErrors()
        }
    }

    // Hands-Free Actions
    fun updateHandsFreeSettings(settings: com.example.handsfree.model.HandsFreeSettings) {
        app.handsFreeModeManager.updateSettings(settings)
    }

    fun applyHandsFreePreset(preset: com.example.handsfree.model.HandsFreePreset) {
        app.handsFreeModeManager.applyPreset(preset)
    }

    fun toggleHandsFreeLock(locked: Boolean) {
        app.handsFreeModeManager.toggleLockScreen(locked)
    }

    fun toggleHandsFreeScreenOn(on: Boolean) {
        app.handsFreeModeManager.toggleScreenOn(on)
    }

    fun processHandsFreeCommand(command: String) {
        viewModelScope.launch {
            app.handsFreeModeManager.processSpokenCommand(command)
        }
    }

    // Autonomous Self-Repair Actions
    fun runSystemDiagnostics() {
        viewModelScope.launch {
            app.systemDiagnosticEngine.runFullSystemDiagnostics()
        }
    }

    fun simulateSelfRepairFailure(type: com.example.selfrepair.model.ErrorType) {
        viewModelScope.launch {
            app.selfRepairEngine.simulateFailureRecovery(type)
        }
    }

    // Developer Mode Actions
    fun setDeveloperModeEnabled(enabled: Boolean) {
        app.developerModeManager.setDeveloperModeEnabled(enabled)
    }

    fun setDeveloperVerboseLogging(enabled: Boolean) {
        app.developerModeManager.setVerboseLogging(enabled)
    }

    fun setDeveloperCrashInterceptorActive(active: Boolean) {
        app.developerModeManager.setCrashInterceptorActive(active)
    }

    fun triggerDeveloperAutoFix() {
        viewModelScope.launch {
            app.developerModeManager.triggerAutonomousAutoFix()
        }
    }

    fun restartDeveloperSubsystem(subsystem: com.example.developer.model.SubsystemType) {
        viewModelScope.launch {
            app.developerModeManager.restartSubsystem(subsystem)
        }
    }

    fun injectDeveloperFault(fault: com.example.developer.model.SimulatedFaultType) {
        viewModelScope.launch {
            app.developerModeManager.injectSimulatedFault(fault)
        }
    }

    fun clearDeveloperLogs() {
        app.developerModeManager.clearLogs()
    }

    // Fast Path & Error Boundary Actions
    fun setFastModeActive(active: Boolean) {
        app.autonomousAgent.conversationMode.setFastModeActive(active)
    }

    fun clearUserObservabilityLogs() {
        app.autonomousAgent.observabilityLogger.clearUserLogs()
    }

    fun clearDeveloperObservabilityLogs() {
        app.autonomousAgent.observabilityLogger.clearDeveloperLogs()
    }

    fun toggleProactiveRoutine(id: String, enabled: Boolean) {
        app.routineDiscoveryEngine.toggleRoutine(id, enabled)
    }

    fun addLongHorizonGoal(title: String, objective: String, timeframe: String, milestones: List<String>) {
        app.longHorizonPlanner.addGoal(title, objective, timeframe, milestones)
    }

    fun setTab(tab: ScreenTab) {
        _selectedTab.value = tab
    }

    fun selectTab(tab: ScreenTab) {
        _selectedTab.value = tab
    }

    fun setInputText(text: String) {
        _inputText.value = text
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun submitGoal(goal: String) {
        executeGoal(goal)
    }

    fun executeGoal(goal: String) {
        if (goal.isBlank()) return
        val currentLangMode = _settings.value.languageMode.languageCode
        agent.startGoal(goal, currentLangMode)
    }

    fun toggleVoiceListening() {
        voiceController.toggleManualMic()
    }

    fun runWorkflow(workflow: WorkflowEntity) {
        executeGoal(workflow.goal)
    }

    fun updateSettings(newSettings: AgentSettingsState) {
        _settings.value = newSettings
        agent.setPreferredModel(newSettings.selectedModel)
        agent.contextManager.setPersonalityStyle(newSettings.personalityStyle)
        agent.contextManager.setResponseLength(newSettings.responseLength)
        agent.languageMemory.setPreferredMode(newSettings.languageMode)
        voiceController.ttsManager.setSpeechRate(newSettings.speechRate)
    }

    fun stopAgent() {
        agent.stopAgent()
    }

    fun confirmPendingAction() {
        agent.confirmPendingAction()
    }

    fun rejectPendingAction() {
        agent.rejectPendingAction()
    }

    fun refreshPermissions() {
        _permissionStatus.value = permissionManager.getStatus()
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun clearTasks() {
        viewModelScope.launch {
            repository.clearTasks()
        }
    }

    fun deleteWorkflow(id: String) {
        viewModelScope.launch {
            repository.deleteWorkflow(id)
        }
    }

    // Memory Actions
    fun searchMemories(query: String) {
        _memorySearchQuery.value = query
        if (query.isBlank()) {
            _memorySearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _memorySearchResults.value = memoryManager.search(query, limit = 20)
        }
    }

    fun forgetMemory(memoryId: String) {
        viewModelScope.launch {
            memoryManager.forget(memoryId)
            searchMemories(_memorySearchQuery.value)
        }
    }

    fun composeTopic(topic: String) {
        viewModelScope.launch {
            memoryManager.composer.composeTopic(topic)
        }
    }

    fun clearAllMemories() {
        viewModelScope.launch {
            memoryManager.clearAll()
            _memorySearchResults.value = emptyList()
        }
    }

    // Autonomous Learning Actions
    fun learnTopic(topic: String, explicitSourceUrl: String? = null) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _isLearningActive.value = true
            try {
                val report = learningEngine.learnTopic(topic, explicitSourceUrl)
                _latestLearningReport.value = report
            } finally {
                _isLearningActive.value = false
            }
        }
    }

    fun simulateSkillPractice(skillId: String) {
        viewModelScope.launch {
            learningEngine.simulateSkillPractice(skillId)
        }
    }

    fun deleteSkill(skillId: String) {
        viewModelScope.launch {
            learningEngine.skillRegistry.deleteSkill(skillId)
        }
    }

    fun toggleDemonstrationMode(skillName: String = "Custom Workflow") {
        viewModelScope.launch {
            if (!_isDemonstrationActive.value) {
                learningEngine.startDemonstrationRecording()
                _isDemonstrationActive.value = true
            } else {
                learningEngine.finalizeDemonstration(skillName)
                _isDemonstrationActive.value = false
            }
        }
    }

    // Settings Updates
    fun updatePersonalityStyle(style: PersonalityStyle) {
        agent.contextManager.setPersonalityStyle(style)
        _settings.value = _settings.value.copy(personalityStyle = style)
    }

    fun updateResponseLength(length: ResponseLength) {
        agent.contextManager.setResponseLength(length)
        _settings.value = _settings.value.copy(responseLength = length)
    }

    fun updateLanguageMode(mode: ResponseLanguageMode) {
        agent.languageMemory.setPreferredMode(mode)
        _settings.value = _settings.value.copy(languageMode = mode)
    }

    fun updateSpeechRate(rate: Float) {
        _settings.value = _settings.value.copy(speechRate = rate)
        voiceController.ttsManager.setSpeechRate(rate)
    }

    fun togglePrivacyFilter(enabled: Boolean) {
        _settings.value = _settings.value.copy(isPrivacyFilterEnabled = enabled)
    }

    fun toggleConfirmHighRisk(enabled: Boolean) {
        _settings.value = _settings.value.copy(confirmHighRiskActions = enabled)
    }

    fun toggleOfflineFallback(enabled: Boolean) {
        _settings.value = _settings.value.copy(offlineFallbackEnabled = enabled)
    }

    fun toggleVoiceMode(mode: VoiceMode) {
        voiceController.setMode(mode)
    }

    fun toggleMic() {
        voiceController.toggleManualMic()
    }

    fun getRecentTurns(limit: Int = 10): List<ConversationTurn> {
        return agent.contextManager.getRecentTurns(limit)
    }

    val agentBrain = app.agentBrain
    val brainState = app.agentBrain.brainState
    val activeAgentStatus = app.agentBrain.activeStatus
    val routines = app.routineManager.routines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun triggerEmergencyStop() {
        app.agentBrain.triggerEmergencyStop("UI_DASHBOARD_BUTTON")
    }

    fun submitGoalToBrain(goal: String) {
        app.agentBrain.processGoal(goal)
    }

    fun toggleRoutine(id: String, isEnabled: Boolean) {
        viewModelScope.launch {
            app.routineManager.toggleRoutine(id, isEnabled)
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            app.routineManager.deleteRoutine(id)
        }
    }

    fun createRoutine(name: String, desc: String, type: String, trigger: String, goal: String) {
        viewModelScope.launch {
            app.routineManager.createRoutine(name, desc, type, trigger, goal)
        }
    }

    // Obsidian AI Memory State & Actions
    val obsidianConnectionState: StateFlow<ObsidianConnectionState> = app.obsidianVaultManager.connectionState
    val obsidianVaultStats: StateFlow<ObsidianVaultStats> = app.obsidianVaultManager.vaultStats
    val obsidianSyncResult: StateFlow<ObsidianSyncResult?> = app.syncAgent.lastSyncResult
    val isObsidianSyncing: StateFlow<Boolean> = app.syncAgent.isSyncing

    private val _obsidianNotes = MutableStateFlow<List<ObsidianNote>>(emptyList())
    val obsidianNotes: StateFlow<List<ObsidianNote>> = _obsidianNotes.asStateFlow()

    init {
        refreshObsidianNotes()
    }

    fun refreshObsidianNotes() {
        viewModelScope.launch {
            _obsidianNotes.value = app.obsidianAgent.getAllNotes()
        }
    }

    fun syncObsidianNow() {
        viewModelScope.launch {
            app.syncAgent.syncNow()
            refreshObsidianNotes()
        }
    }

    fun connectObsidianVault() {
        viewModelScope.launch {
            app.obsidianAgent.connectVault()
            app.syncAgent.syncNow()
            refreshObsidianNotes()
        }
    }

    fun disconnectObsidianVault() {
        viewModelScope.launch {
            app.obsidianAgent.disconnectVault()
            refreshObsidianNotes()
        }
    }

    fun configureObsidianVaultPath(path: String) {
        viewModelScope.launch {
            app.obsidianAgent.configureVaultPath(path)
            refreshObsidianNotes()
        }
    }

    fun searchObsidianNotes(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                refreshObsidianNotes()
            } else {
                _obsidianNotes.value = app.obsidianAgent.searchVault(query)
            }
        }
    }

    fun saveNoteToObsidian(title: String, body: String, relativeCategory: String = "01_Memory/Important_Facts") {
        viewModelScope.launch {
            app.obsidianAgent.saveNote(title, body, relativeCategory, tags = listOf("user_note"))
            app.syncAgent.triggerBackgroundSync()
            refreshObsidianNotes()
        }
    }

    fun deleteObsidianNote(relativePath: String) {
        viewModelScope.launch {
            app.obsidianAgent.deleteNote(relativePath)
            refreshObsidianNotes()
        }
    }
}
