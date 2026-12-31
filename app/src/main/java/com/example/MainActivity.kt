package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.AgentViewModel
import com.example.ui.ScreenTab
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.SettingsPanel
import com.example.ui.components.SideNavigationPanel
import com.example.ui.screens.AgentMonitorScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.MainAiOsScreen
import com.example.ui.screens.MainVoiceScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.ObsidianScreen
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.GlassScrim
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AgentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    viewModel.refreshPermissions()
                }

                LaunchedEffect(Unit) {
                    val permissionsToRequest = mutableListOf(Manifest.permission.RECORD_AUDIO)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    val missing = permissionsToRequest.filter {
                        ContextCompat.checkSelfPermission(this@MainActivity, it) != PackageManager.PERMISSION_GRANTED
                    }
                    if (missing.isNotEmpty()) {
                        permissionLauncher.launch(missing.toTypedArray())
                    }
                }

                MainAppContent(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissions()
    }
}

@Composable
fun MainAppContent(viewModel: AgentViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val agentState by viewModel.agentState.collectAsState()
    val currentTask by viewModel.currentTask.collectAsState()
    val voiceMode by viewModel.voiceMode.collectAsState()
    val micState by viewModel.micState.collectAsState()
    val isListening = micState == com.example.voice.MicState.LISTENING
    val rmsDb by viewModel.rmsDb.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val pendingAction by viewModel.pendingConfirmationAction.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()
    val allLogs by viewModel.allLogs.collectAsState()
    val allWorkflows by viewModel.allWorkflows.collectAsState()
    val permissionStatus by viewModel.permissionStatus.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val detectedLanguage by viewModel.detectedLanguageState.collectAsState()
    val preferredLanguageMode by viewModel.preferredLanguageMode.collectAsState()
    val personalityStyle by viewModel.personalityStyle.collectAsState()

    // Brain & Sub-Agent monitoring states
    val brainState by viewModel.brainState.collectAsState()
    val activeAgentStatus by viewModel.activeAgentStatus.collectAsState()

    // Memory & Learning states
    val memories by viewModel.memories.collectAsState()
    val composedMemories by viewModel.composedMemories.collectAsState()
    val skills by viewModel.skills.collectAsState()
    val searchResults by viewModel.memorySearchResults.collectAsState()
    val searchQuery by viewModel.memorySearchQuery.collectAsState()
    val latestLearningReport by viewModel.latestLearningReport.collectAsState()
    val isLearningActive by viewModel.isLearningActive.collectAsState()
    val isDemonstrationActive by viewModel.isDemonstrationActive.collectAsState()

    // Obsidian states
    val obsidianConnectionState by viewModel.obsidianConnectionState.collectAsState()
    val obsidianVaultStats by viewModel.obsidianVaultStats.collectAsState()
    val obsidianSyncResult by viewModel.obsidianSyncResult.collectAsState()
    val isObsidianSyncing by viewModel.isObsidianSyncing.collectAsState()
    val obsidianNotes by viewModel.obsidianNotes.collectAsState()

    // Proactive Intelligence & Personal World Model states
    val personalWorldModel by viewModel.personalWorldModel.collectAsState()
    val knowledgeGraph by viewModel.knowledgeGraph.collectAsState()
    val userAttentionState by viewModel.userAttentionState.collectAsState()
    val currentPredictions by viewModel.currentPredictions.collectAsState()
    val activeProactiveSuggestion by viewModel.activeProactiveSuggestion.collectAsState()
    val habitPatterns by viewModel.habitPatterns.collectAsState()
    val routineDefinitions by viewModel.routineDefinitions.collectAsState()
    val autonomyBoundaries by viewModel.autonomyBoundaries.collectAsState()
    val cognitiveStage by viewModel.cognitiveStage.collectAsState()
    val proactiveMetrics by viewModel.proactiveMetrics.collectAsState()
    val modelPerformanceTelemetry by viewModel.modelPerformanceTelemetry.collectAsState()
    val longHorizonGoals by viewModel.longHorizonGoals.collectAsState()
    val preparedResources by viewModel.preparedResources.collectAsState()

    // AGI-Inspired Cognitive Architecture states
    val agiCurrentStage by viewModel.agiCurrentStage.collectAsState()
    val agiEmotionState by viewModel.agiEmotionState.collectAsState()
    val agiSelfModel by viewModel.agiSelfModel.collectAsState()
    val agiWorldModel by viewModel.agiWorldModel.collectAsState()
    val agiIntrospectionReport by viewModel.agiIntrospectionReport.collectAsState()
    val agiMetaTraces by viewModel.agiMetaTraces.collectAsState()
    val agiWorkspaceBroadcasts by viewModel.agiWorkspaceBroadcasts.collectAsState()
    val agiLearnedSkills by viewModel.agiLearnedSkills.collectAsState()
    val agiAbstractConcepts by viewModel.agiAbstractConcepts.collectAsState()
    val agiGoals by viewModel.agiGoals.collectAsState()
    val agiImprovements by viewModel.agiImprovements.collectAsState()
    val agiBenchmarkResults by viewModel.agiBenchmarkResults.collectAsState()

    // Hands-Free states
    val handsFreeMicState by viewModel.handsFreeMicState.collectAsState()
    val handsFreeSettings by viewModel.handsFreeSettings.collectAsState()
    val handsFreeIsScreenLocked by viewModel.handsFreeIsScreenLocked.collectAsState()
    val handsFreeIsScreenOn by viewModel.handsFreeIsScreenOn.collectAsState()
    val handsFreeVoiceStatus by viewModel.handsFreeVoiceStatus.collectAsState()
    val handsFreeVoiceConfidence by viewModel.handsFreeVoiceConfidence.collectAsState()
    val handsFreeActiveSession by viewModel.handsFreeActiveSession.collectAsState()
    val handsFreeLastSpokenResponse by viewModel.handsFreeLastSpokenResponse.collectAsState()
    val handsFreeCommandHistory by viewModel.handsFreeCommandHistory.collectAsState()
    val handsFreeRecentInteractions by viewModel.handsFreeRecentInteractions.collectAsState()

    // Self-Repair states
    val selfRepairOverallHealth by viewModel.selfRepairOverallHealth.collectAsState()
    val selfRepairComponentHealthList by viewModel.selfRepairComponentHealthList.collectAsState()
    val selfRepairAuditLogs by viewModel.selfRepairAuditLogs.collectAsState()
    val selfRepairErrorKnowledgeGraph by viewModel.selfRepairErrorKnowledgeGraph.collectAsState()
    val selfRepairDiagnosticResults by viewModel.selfRepairDiagnosticResults.collectAsState()
    val selfRepairIsRunningDiagnostics by viewModel.selfRepairIsRunningDiagnostics.collectAsState()
    val selfRepairLastMessage by viewModel.selfRepairLastMessage.collectAsState()

    // Developer Mode states
    val developerModeEnabled by viewModel.developerModeEnabled.collectAsState()
    val developerVerboseLogging by viewModel.developerVerboseLogging.collectAsState()
    val developerCrashInterceptorActive by viewModel.developerCrashInterceptorActive.collectAsState()
    val developerIsPerformingAutoFix by viewModel.developerIsPerformingAutoFix.collectAsState()
    val developerLastAutoFixReport by viewModel.developerLastAutoFixReport.collectAsState()
    val developerSystemMetrics by viewModel.developerSystemMetrics.collectAsState()
    val developerCapturedLogs by viewModel.developerCapturedLogs.collectAsState()

    // Fast Path & Dual Observability states (Modules 249-264)
    val userObservabilityLogs by viewModel.userObservabilityLogs.collectAsState()
    val developerObservabilityLogs by viewModel.developerObservabilityLogs.collectAsState()
    val errorBoundaryDomainStates by viewModel.errorBoundaryDomainStates.collectAsState()

    // Panel overlay states
    var isLeftPanelOpen by remember { mutableStateOf(false) }
    var isRightPanelOpen by remember { mutableStateOf(false) }

    // Intercept back button to close open panels first
    BackHandler(enabled = isLeftPanelOpen || isRightPanelOpen || selectedTab != ScreenTab.HOME) {
        when {
            isLeftPanelOpen -> isLeftPanelOpen = false
            isRightPanelOpen -> isRightPanelOpen = false
            selectedTab != ScreenTab.HOME -> viewModel.setTab(ScreenTab.HOME)
        }
    }

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val edgeThresholdPx = with(density) { 50.dp.toPx() }

    var totalDragX by remember { mutableFloatStateOf(0f) }
    var startDragX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isLeftPanelOpen, isRightPanelOpen) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        startDragX = offset.x
                        totalDragX = 0f
                    },
                    onDragEnd = {
                        if (!isLeftPanelOpen && !isRightPanelOpen) {
                            if (startDragX < edgeThresholdPx && totalDragX > 60f) {
                                isLeftPanelOpen = true
                            } else if (startDragX > (screenWidthPx - edgeThresholdPx) && totalDragX < -60f) {
                                isRightPanelOpen = true
                            }
                        } else if (isLeftPanelOpen && totalDragX < -80f) {
                            isLeftPanelOpen = false
                        } else if (isRightPanelOpen && totalDragX > 80f) {
                            isRightPanelOpen = false
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        totalDragX += dragAmount
                    }
                )
            }
    ) {
        // 1. PRIMARY ACTIVE SCREEN CONTENT
        when (selectedTab) {
            ScreenTab.HOME -> {
                MainAiOsScreen(
                    agentState = agentState,
                    currentTask = currentTask,
                    micState = micState,
                    voiceMode = voiceMode,
                    rmsDb = rmsDb,
                    inputText = inputText,
                    detectedLanguage = detectedLanguage,
                    preferredLanguageMode = preferredLanguageMode,
                    isLearningActive = isLearningActive,
                    onInputTextChanged = { viewModel.setInputText(it) },
                    onSubmitGoal = {
                        viewModel.submitGoal(it)
                    },
                    onSphereTapped = {
                        viewModel.toggleVoiceListening()
                    },
                    onOpenNavPanel = { isLeftPanelOpen = true },
                    onOpenSettingsPanel = { isRightPanelOpen = true },
                    activeProactiveSuggestion = activeProactiveSuggestion,
                    onAcceptSuggestion = { viewModel.acceptProactiveSuggestion(it) },
                    onDismissSuggestion = { viewModel.dismissProactiveSuggestion(it) }
                )
            }

            ScreenTab.PROACTIVE -> {
                com.example.ui.screens.ProactiveIntelligenceScreen(
                    worldModel = personalWorldModel,
                    knowledgeGraph = knowledgeGraph,
                    attentionState = userAttentionState,
                    cognitiveStage = cognitiveStage,
                    proactiveMetrics = proactiveMetrics,
                    predictions = currentPredictions,
                    activeSuggestion = activeProactiveSuggestion,
                    habits = habitPatterns,
                    routines = routineDefinitions,
                    boundaries = autonomyBoundaries,
                    modelTelemetry = modelPerformanceTelemetry,
                    longHorizonGoals = longHorizonGoals,
                    preparedResources = preparedResources,
                    onAcceptSuggestion = { viewModel.acceptProactiveSuggestion(it) },
                    onDismissSuggestion = { viewModel.dismissProactiveSuggestion(it) },
                    onUpdateBoundary = { cat, lvl -> viewModel.updateAutonomyBoundary(cat, lvl) },
                    onToggleRoutine = { id, en -> viewModel.toggleProactiveRoutine(id, en) },
                    onTriggerProactivePass = { viewModel.triggerProactiveCycle() }
                )
            }

            ScreenTab.HANDS_FREE -> {
                com.example.handsfree.ui.HandsFreeDashboardScreen(
                    micState = handsFreeMicState,
                    settings = handsFreeSettings,
                    isScreenLocked = handsFreeIsScreenLocked,
                    isScreenOn = handsFreeIsScreenOn,
                    voiceStatus = handsFreeVoiceStatus,
                    voiceConfidence = handsFreeVoiceConfidence,
                    activeSession = handsFreeActiveSession,
                    lastSpokenResponse = handsFreeLastSpokenResponse,
                    commandHistory = handsFreeCommandHistory,
                    recentInteractions = handsFreeRecentInteractions,
                    onUpdateSettings = { viewModel.updateHandsFreeSettings(it) },
                    onApplyPreset = { viewModel.applyHandsFreePreset(it) },
                    onToggleLock = { viewModel.toggleHandsFreeLock(it) },
                    onToggleScreenOn = { viewModel.toggleHandsFreeScreenOn(it) },
                    onProcessCommand = { viewModel.processHandsFreeCommand(it) }
                )
            }

            ScreenTab.SELF_REPAIR -> {
                com.example.selfrepair.ui.SelfRepairDashboardScreen(
                    overallHealth = selfRepairOverallHealth,
                    componentHealthList = selfRepairComponentHealthList,
                    auditLogs = selfRepairAuditLogs,
                    errorKnowledgeGraph = selfRepairErrorKnowledgeGraph,
                    diagnosticResults = selfRepairDiagnosticResults,
                    isRunningDiagnostics = selfRepairIsRunningDiagnostics,
                    lastRepairMessage = selfRepairLastMessage,
                    onRunDiagnostics = { viewModel.runSystemDiagnostics() },
                    onSimulateFailure = { viewModel.simulateSelfRepairFailure(it) }
                )
            }

            ScreenTab.DEVELOPER_OPTIONS -> {
                com.example.developer.ui.DeveloperOptionsScreen(
                    isDeveloperModeEnabled = developerModeEnabled,
                    isVerboseLogging = developerVerboseLogging,
                    isCrashInterceptorActive = developerCrashInterceptorActive,
                    isPerformingAutoFix = developerIsPerformingAutoFix,
                    lastAutoFixReport = developerLastAutoFixReport,
                    systemMetrics = developerSystemMetrics,
                    capturedLogs = developerCapturedLogs,
                    onToggleDeveloperMode = { viewModel.setDeveloperModeEnabled(it) },
                    onToggleVerboseLogging = { viewModel.setDeveloperVerboseLogging(it) },
                    onToggleCrashInterceptor = { viewModel.setDeveloperCrashInterceptorActive(it) },
                    onTriggerAutoFix = { viewModel.triggerDeveloperAutoFix() },
                    onRestartSubsystem = { viewModel.restartDeveloperSubsystem(it) },
                    onInjectFault = { viewModel.injectDeveloperFault(it) },
                    onClearLogs = { viewModel.clearDeveloperLogs() }
                )
            }

            ScreenTab.AGI_COGNITIVE -> {
                com.example.agi.ui.AgiDashboardScreen(
                    currentStage = agiCurrentStage,
                    emotionState = agiEmotionState,
                    selfModel = agiSelfModel,
                    worldModel = agiWorldModel,
                    introspectionReport = agiIntrospectionReport,
                    metaTraces = agiMetaTraces,
                    workspaceBroadcasts = agiWorkspaceBroadcasts,
                    learnedSkills = agiLearnedSkills,
                    concepts = agiAbstractConcepts,
                    goals = agiGoals,
                    improvements = agiImprovements,
                    benchmarkResults = agiBenchmarkResults,
                    onTriggerCycle = { viewModel.triggerAgiCognitiveCycle() },
                    onSetAutonomyLevel = { viewModel.setAgiAutonomyLevel(it) },
                    onRunBenchmarks = { viewModel.runAgiBenchmarks() },
                    onRunConsolidation = { viewModel.runAgiConsolidation() },
                    onApplyImprovement = { viewModel.applyAgiImprovement(it) },
                    onEmergencyStop = { viewModel.emergencyStopAgi() },
                    onResetCognitiveMemory = { viewModel.resetAgiCognitiveMemory() }
                )
            }

            ScreenTab.VOICE_AGENT -> {
                MainVoiceScreen(
                    agentState = agentState,
                    currentTask = currentTask,
                    isListening = isListening,
                    rmsDb = rmsDb,
                    inputText = inputText,
                    onInputTextChanged = { viewModel.setInputText(it) },
                    onMicTapped = { viewModel.toggleVoiceListening() },
                    onSubmitGoal = {
                        viewModel.submitGoal(it)
                    },
                    onStopAgent = {
                        viewModel.triggerEmergencyStop()
                        viewModel.stopAgent()
                    },
                    permissionStatus = permissionStatus,
                    onNavigateTab = { viewModel.setTab(it) },
                    detectedLanguage = detectedLanguage,
                    preferredLanguageMode = preferredLanguageMode,
                    voiceMode = voiceMode,
                    micState = micState,
                    personalityStyle = personalityStyle
                )
            }

            ScreenTab.AGENT_MONITOR -> {
                AgentMonitorScreen(
                    agentState = agentState,
                    currentTask = currentTask,
                    brainState = brainState,
                    activeStatus = activeAgentStatus,
                    onStopAgent = {
                        viewModel.triggerEmergencyStop()
                        viewModel.stopAgent()
                    },
                    onNavigateBack = { viewModel.setTab(ScreenTab.HOME) }
                )
            }

            ScreenTab.TASKS -> {
                TasksScreen(
                    tasks = allTasks,
                    onClearTasks = { viewModel.clearTasks() },
                    onRerunTask = {
                        viewModel.submitGoal(it)
                        viewModel.setTab(ScreenTab.HOME)
                    }
                )
            }

            ScreenTab.MEMORY -> {
                MemoryScreen(
                    memories = memories,
                    composedMemories = composedMemories,
                    skills = skills,
                    searchResults = searchResults,
                    searchQuery = searchQuery,
                    latestLearningReport = latestLearningReport,
                    isLearningActive = isLearningActive,
                    isDemonstrationActive = isDemonstrationActive,
                    onSearch = { viewModel.searchMemories(it) },
                    onForgetMemory = { viewModel.forgetMemory(it) },
                    onComposeTopic = { viewModel.composeTopic(it) },
                    onClearAllMemories = { viewModel.clearAllMemories() },
                    onLearnTopic = { topic, url -> viewModel.learnTopic(topic, url) },
                    onSimulateSkill = { viewModel.simulateSkillPractice(it) },
                    onDeleteSkill = { viewModel.deleteSkill(it) },
                    onToggleDemonstration = { viewModel.toggleDemonstrationMode(it) }
                )
            }

            ScreenTab.OBSIDIAN -> {
                ObsidianScreen(
                    connectionState = obsidianConnectionState,
                    vaultStats = obsidianVaultStats,
                    lastSyncResult = obsidianSyncResult,
                    isSyncing = isObsidianSyncing,
                    notes = obsidianNotes,
                    onSyncNow = { viewModel.syncObsidianNow() },
                    onConnectVault = { viewModel.connectObsidianVault() },
                    onDisconnectVault = { viewModel.disconnectObsidianVault() },
                    onConfigurePath = { viewModel.configureObsidianVaultPath(it) },
                    onSearchNotes = { viewModel.searchObsidianNotes(it) },
                    onSaveNote = { title, content, category -> viewModel.saveNoteToObsidian(title, content, category) },
                    onDeleteNote = { viewModel.deleteObsidianNote(it) }
                )
            }

            ScreenTab.LOGS -> {
                LogsScreen(
                    logs = allLogs,
                    userLogs = userObservabilityLogs,
                    developerLogs = developerObservabilityLogs,
                    subsystemHealth = errorBoundaryDomainStates,
                    onClearLogs = { viewModel.clearLogs() },
                    onClearUserLogs = { viewModel.clearUserObservabilityLogs() },
                    onClearDevLogs = { viewModel.clearDeveloperObservabilityLogs() }
                )
            }

            ScreenTab.PERMISSIONS -> {
                PermissionsScreen(
                    permissionStatus = permissionStatus,
                    onRefresh = { viewModel.refreshPermissions() }
                )
            }

            ScreenTab.SETTINGS -> {
                SettingsScreen(
                    settings = settings,
                    onSettingsChanged = { viewModel.updateSettings(it) }
                )
            }

            ScreenTab.HELP -> {
                HelpScreen(
                    onNavigateBack = { viewModel.setTab(ScreenTab.HOME) }
                )
            }
        }

        // 2. SCRIM BACKDROP OVERLAY
        AnimatedVisibility(
            visible = isLeftPanelOpen || isRightPanelOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GlassScrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isLeftPanelOpen = false
                        isRightPanelOpen = false
                    }
            )
        }

        // 3. LEFT SLIDE NAVIGATION PANEL
        AnimatedVisibility(
            visible = isLeftPanelOpen,
            enter = slideInHorizontally(initialOffsetX = { -it }),
            exit = slideOutHorizontally(targetOffsetX = { -it }),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            SideNavigationPanel(
                selectedTab = selectedTab,
                agentState = agentState,
                memoryCount = memories.size + skills.size,
                isObsidianConnected = obsidianConnectionState == com.example.obsidian.model.ObsidianConnectionState.VAULT_CONNECTED || obsidianConnectionState == com.example.obsidian.model.ObsidianConnectionState.SYNCED,
                onTabSelected = { tab ->
                    viewModel.setTab(tab)
                    isLeftPanelOpen = false
                },
                onClosePanel = { isLeftPanelOpen = false },
                onEmergencyStop = {
                    viewModel.triggerEmergencyStop()
                    viewModel.stopAgent()
                    isLeftPanelOpen = false
                }
            )
        }

        // 4. RIGHT SLIDE SETTINGS PANEL
        AnimatedVisibility(
            visible = isRightPanelOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            SettingsPanel(
                settings = settings,
                voiceMode = voiceMode,
                obsidianConnectionState = obsidianConnectionState,
                onVoiceModeChanged = { viewModel.toggleVoiceMode(it) },
                onLanguageModeChanged = { viewModel.updateLanguageMode(it) },
                onPersonalityChanged = { viewModel.updatePersonalityStyle(it) },
                onModelChanged = { model ->
                    viewModel.updateSettings(settings.copy(selectedModel = model))
                },
                onToggleConfirmHighRisk = { viewModel.toggleConfirmHighRisk(it) },
                onTogglePrivacyFilter = { viewModel.togglePrivacyFilter(it) },
                onSyncObsidianNow = { viewModel.syncObsidianNow() },
                onOpenFullSettings = {
                    viewModel.setTab(ScreenTab.SETTINGS)
                    isRightPanelOpen = false
                },
                onClosePanel = { isRightPanelOpen = false }
            )
        }

        // 5. HIGH-RISK ACTION CONFIRMATION DIALOG
        if (pendingAction != null) {
            ConfirmationDialog(
                action = pendingAction!!,
                onConfirm = { viewModel.confirmPendingAction() },
                onReject = { viewModel.rejectPendingAction() }
            )
        }
    }
}

