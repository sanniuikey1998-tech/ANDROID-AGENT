package com.example

import android.app.Application
import android.util.Log
import com.example.agent.AutonomousAgent
import com.example.agents.ActionAgent
import com.example.agents.LearningAgent
import com.example.agents.MasterAgent
import com.example.agents.MemoryAgent
import com.example.agents.ObsidianAgent
import com.example.agents.RecoveryAgent
import com.example.agents.ResearchAgent
import com.example.agents.SafetyAgent
import com.example.agents.SyncAgent
import com.example.agents.VerificationAgent
import com.example.agents.VisionAgent
import com.example.agents.VoiceAgent
import com.example.ai.GeminiClient
import com.example.automation.routines.RoutineManager
import com.example.core.agent.AgentBrain
import com.example.data.db.AgentDatabase
import com.example.data.repository.AgentRepository
import com.example.discovery.AppDiscoveryManager
import com.example.learning.AutonomousLearningEngine
import com.example.memory.MemoryManager
import com.example.obsidian.sync.ObsidianSyncEngine
import com.example.obsidian.vault.ObsidianVaultManager
import com.example.security.PermissionManager
import com.example.voice.VoiceController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AgentApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var database: AgentDatabase
        private set

    lateinit var repository: AgentRepository
        private set

    lateinit var memoryManager: MemoryManager
        private set

    lateinit var autonomousLearningEngine: AutonomousLearningEngine
        private set

    lateinit var voiceController: VoiceController
        private set

    lateinit var appDiscoveryManager: AppDiscoveryManager
        private set

    lateinit var permissionManager: PermissionManager
        private set

    lateinit var autonomousAgent: AutonomousAgent
        private set

    lateinit var agentBrain: AgentBrain
        private set

    lateinit var masterAgent: MasterAgent
        private set

    lateinit var obsidianVaultManager: ObsidianVaultManager
        private set

    lateinit var obsidianSyncEngine: ObsidianSyncEngine
        private set

    lateinit var obsidianAgent: ObsidianAgent
        private set

    lateinit var syncAgent: SyncAgent
        private set

    lateinit var routineManager: RoutineManager
        private set

    // Proactive Autonomous Intelligence Layer
    lateinit var personalWorldManager: com.example.proactive.world.PersonalWorldManager
        private set
    lateinit var knowledgeGraphManager: com.example.proactive.world.KnowledgeGraphManager
        private set
    lateinit var userAttentionModel: com.example.proactive.world.UserAttentionModel
        private set
    lateinit var temporalReasoningEngine: com.example.proactive.world.TemporalReasoningEngine
        private set
    lateinit var habitModel: com.example.proactive.prediction.HabitModel
        private set
    lateinit var routineDiscoveryEngine: com.example.proactive.prediction.RoutineDiscoveryEngine
        private set
    lateinit var predictionMemory: com.example.proactive.prediction.PredictionMemory
        private set
    lateinit var intentPredictionEngine: com.example.proactive.prediction.IntentPredictionEngine
        private set
    lateinit var autonomyBoundaryManager: com.example.proactive.policy.AutonomyBoundaryManager
        private set
    lateinit var commonSenseEngine: com.example.proactive.policy.CommonSenseEngine
        private set
    lateinit var interruptionManager: com.example.proactive.policy.InterruptionManager
        private set
    lateinit var proactiveActionPolicy: com.example.proactive.policy.ProactiveActionPolicy
        private set
    lateinit var causalReasoningEngine: com.example.proactive.executive.CausalReasoningEngine
        private set
    lateinit var simulationEngine: com.example.proactive.executive.SimulationEngine
        private set
    lateinit var longHorizonPlanner: com.example.proactive.executive.LongHorizonPlanner
        private set
    lateinit var selfImprovingModelRouter: com.example.proactive.executive.SelfImprovingModelRouter
        private set
    lateinit var anticipatoryAssistanceManager: com.example.proactive.executive.AnticipatoryAssistanceManager
        private set
    lateinit var executiveController: com.example.proactive.executive.ExecutiveController
        private set
    lateinit var proactiveCognitiveLoop: com.example.proactive.loop.ProactiveCognitiveLoop
        private set

    // AGI-Inspired Cognitive Architecture
    lateinit var agiWorldModelManager: com.example.agi.core.WorldModelManager
        private set
    lateinit var agiSelfModelManager: com.example.agi.core.SelfModelManager
        private set
    lateinit var agiGlobalWorkspace: com.example.agi.core.GlobalWorkspace
        private set
    lateinit var agiIntrospectionEngine: com.example.agi.core.IntrospectionEngine
        private set
    lateinit var agiMetaCognitionEngine: com.example.agi.core.MetaCognitionEngine
        private set
    lateinit var agiGoalManager: com.example.agi.goals.AGIGoalManager
        private set
    lateinit var agiContinuousLearningEngine: com.example.agi.learning.ContinuousLearningEngine
        private set
    lateinit var agiAbstractConceptManager: com.example.agi.learning.AbstractConceptManager
        private set
    lateinit var agiSelfImprovementEngine: com.example.agi.improvement.SelfImprovementEngine
        private set
    lateinit var agiConsolidationEngine: com.example.agi.consolidation.ConsolidationEngine
        private set
    lateinit var agiBenchmarkSuite: com.example.agi.benchmark.AGIBenchmarkSuite
        private set
    lateinit var agiCognitiveCore: com.example.agi.core.CognitiveCore
        private set

    // Hands-Free & Screen-Off System
    lateinit var voiceIdentityManager: com.example.handsfree.voice.VoiceIdentityManager
        private set
    lateinit var screenInteractionEngine: com.example.handsfree.service.ScreenInteractionEngine
        private set
    lateinit var handsFreeModeManager: com.example.handsfree.HandsFreeModeManager
        private set

    // Autonomous Error Detection & Self-Repair Engine
    lateinit var systemHealthMonitor: com.example.selfrepair.SystemHealthMonitor
        private set
    lateinit var errorDiagnosisEngine: com.example.selfrepair.ErrorDiagnosisEngine
        private set
    lateinit var recoveryPlanner: com.example.selfrepair.RecoveryPlanner
        private set
    lateinit var systemDiagnosticEngine: com.example.selfrepair.SystemDiagnosticEngine
        private set
    lateinit var selfRepairEngine: com.example.selfrepair.SelfRepairEngine
        private set

    // Developer Mode & Diagnostics
    lateinit var developerModeManager: com.example.developer.DeveloperModeManager
        private set

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "VOICE_DEBUG: APPLICATION_CREATED")
        database = AgentDatabase.getDatabase(this)
        repository = AgentRepository(database.agentDao())
        appDiscoveryManager = AppDiscoveryManager(this)
        permissionManager = PermissionManager(this)

        // Initialize Proactive Intelligence Subsystems
        personalWorldManager = com.example.proactive.world.PersonalWorldManager(this)
        knowledgeGraphManager = com.example.proactive.world.KnowledgeGraphManager()
        userAttentionModel = com.example.proactive.world.UserAttentionModel()
        temporalReasoningEngine = com.example.proactive.world.TemporalReasoningEngine()
        habitModel = com.example.proactive.prediction.HabitModel()
        routineDiscoveryEngine = com.example.proactive.prediction.RoutineDiscoveryEngine()
        predictionMemory = com.example.proactive.prediction.PredictionMemory()
        intentPredictionEngine = com.example.proactive.prediction.IntentPredictionEngine(habitModel, predictionMemory, knowledgeGraphManager)

        autonomyBoundaryManager = com.example.proactive.policy.AutonomyBoundaryManager()
        commonSenseEngine = com.example.proactive.policy.CommonSenseEngine()
        interruptionManager = com.example.proactive.policy.InterruptionManager(userAttentionModel)
        proactiveActionPolicy = com.example.proactive.policy.ProactiveActionPolicy(autonomyBoundaryManager, commonSenseEngine)

        causalReasoningEngine = com.example.proactive.executive.CausalReasoningEngine()
        simulationEngine = com.example.proactive.executive.SimulationEngine()
        longHorizonPlanner = com.example.proactive.executive.LongHorizonPlanner()
        selfImprovingModelRouter = com.example.proactive.executive.SelfImprovingModelRouter()
        anticipatoryAssistanceManager = com.example.proactive.executive.AnticipatoryAssistanceManager()

        executiveController = com.example.proactive.executive.ExecutiveController(
            policy = proactiveActionPolicy,
            autonomyBoundaryManager = autonomyBoundaryManager,
            interruptionManager = interruptionManager,
            simulationEngine = simulationEngine,
            causalEngine = causalReasoningEngine,
            modelRouter = selfImprovingModelRouter,
            anticipatoryManager = anticipatoryAssistanceManager,
            longHorizonPlanner = longHorizonPlanner
        )

        proactiveCognitiveLoop = com.example.proactive.loop.ProactiveCognitiveLoop(
            worldManager = personalWorldManager,
            knowledgeGraphManager = knowledgeGraphManager,
            predictionEngine = intentPredictionEngine,
            predictionMemory = predictionMemory,
            executiveController = executiveController,
            coroutineScope = applicationScope
        )
        proactiveCognitiveLoop.start()

        memoryManager = MemoryManager(this, database.agentDao(), applicationScope)
        autonomousLearningEngine = AutonomousLearningEngine(this, database.agentDao(), memoryManager, applicationScope)

        obsidianVaultManager = ObsidianVaultManager(this)
        obsidianSyncEngine = ObsidianSyncEngine(
            vaultManager = obsidianVaultManager,
            memoryManager = memoryManager,
            repository = repository,
            skillRegistry = autonomousLearningEngine.skillRegistry
        )
        obsidianAgent = ObsidianAgent(obsidianVaultManager)
        syncAgent = SyncAgent(obsidianSyncEngine, applicationScope)

        // Single Owner Voice Controller
        voiceController = VoiceController(this) { command ->
            Log.d(TAG, "VOICE_DEBUG: COMMAND_DISPATCHED_TO_AGENT text=\"$command\"")
            autonomousAgent.startGoal(command)
        }

        val memoryAgent = MemoryAgent(memoryManager)
        val visionAgent = VisionAgent()
        val learningAgent = LearningAgent(autonomousLearningEngine, autonomousLearningEngine.skillRegistry)
        val actionAgent = ActionAgent(this, appDiscoveryManager)
        val verificationAgent = VerificationAgent()
        val safetyAgent = SafetyAgent()
        val recoveryAgent = RecoveryAgent()
        val researchAgent = ResearchAgent(GeminiClient(), memoryAgent)
        val voiceAgent = VoiceAgent(
            voiceController = voiceController,
            ttsManager = voiceController.ttsManager,
            languageDetector = com.example.language.LanguageDetector(com.example.language.ConversationLanguageMemory()),
            contextManager = com.example.personality.ConversationContextManager()
        )

        agentBrain = AgentBrain(
            context = this,
            repository = repository,
            voiceAgent = voiceAgent,
            visionAgent = visionAgent,
            memoryAgent = memoryAgent,
            researchAgent = researchAgent,
            learningAgent = learningAgent,
            actionAgent = actionAgent,
            verificationAgent = verificationAgent,
            safetyAgent = safetyAgent,
            recoveryAgent = recoveryAgent,
            obsidianAgent = obsidianAgent,
            syncAgent = syncAgent
        )
        agentBrain.initializeFallback(appDiscoveryManager)

        masterAgent = MasterAgent(agentBrain)

        routineManager = RoutineManager(
            repository = repository,
            onExecuteRoutineGoal = { goal -> agentBrain.processGoal(goal) },
            scope = applicationScope
        )

        autonomousAgent = AutonomousAgent(
            context = this,
            repository = repository,
            ttsManager = voiceController.ttsManager,
            appDiscoveryManager = appDiscoveryManager,
            memoryManager = memoryManager,
            learningEngine = autonomousLearningEngine,
            voiceController = voiceController
        )

        // Initialize AGI-Inspired Cognitive Architecture
        agiWorldModelManager = com.example.agi.core.WorldModelManager(this)
        agiSelfModelManager = com.example.agi.core.SelfModelManager()
        agiGlobalWorkspace = com.example.agi.core.GlobalWorkspace()
        agiIntrospectionEngine = com.example.agi.core.IntrospectionEngine(agiWorldModelManager, agiSelfModelManager)
        agiMetaCognitionEngine = com.example.agi.core.MetaCognitionEngine()
        agiGoalManager = com.example.agi.goals.AGIGoalManager()
        agiContinuousLearningEngine = com.example.agi.learning.ContinuousLearningEngine()
        agiAbstractConceptManager = com.example.agi.learning.AbstractConceptManager()
        agiSelfImprovementEngine = com.example.agi.improvement.SelfImprovementEngine()
        agiConsolidationEngine = com.example.agi.consolidation.ConsolidationEngine()
        agiBenchmarkSuite = com.example.agi.benchmark.AGIBenchmarkSuite()

        agiCognitiveCore = com.example.agi.core.CognitiveCore(
            worldModelManager = agiWorldModelManager,
            selfModelManager = agiSelfModelManager,
            globalWorkspace = agiGlobalWorkspace,
            introspectionEngine = agiIntrospectionEngine,
            metaCognitionEngine = agiMetaCognitionEngine,
            goalManager = agiGoalManager,
            continuousLearningEngine = agiContinuousLearningEngine,
            abstractConceptManager = agiAbstractConceptManager,
            selfImprovementEngine = agiSelfImprovementEngine,
            consolidationEngine = agiConsolidationEngine,
            benchmarkSuite = agiBenchmarkSuite,
            scope = applicationScope
        )
        agiCognitiveCore.start()

        // Initialize Hands-Free System
        voiceIdentityManager = com.example.handsfree.voice.VoiceIdentityManager()
        screenInteractionEngine = com.example.handsfree.service.ScreenInteractionEngine()
        handsFreeModeManager = com.example.handsfree.HandsFreeModeManager(
            context = this,
            voiceIdentityManager = voiceIdentityManager,
            screenInteractionEngine = screenInteractionEngine,
            scope = applicationScope
        )

        // Initialize Autonomous Self-Repair Engine
        systemHealthMonitor = com.example.selfrepair.SystemHealthMonitor(applicationScope)
        errorDiagnosisEngine = com.example.selfrepair.ErrorDiagnosisEngine()
        recoveryPlanner = com.example.selfrepair.RecoveryPlanner()
        systemDiagnosticEngine = com.example.selfrepair.SystemDiagnosticEngine()
        selfRepairEngine = com.example.selfrepair.SelfRepairEngine(
            healthMonitor = systemHealthMonitor,
            diagnosisEngine = errorDiagnosisEngine,
            recoveryPlanner = recoveryPlanner,
            diagnosticEngine = systemDiagnosticEngine,
            scope = applicationScope
        )

        // Initialize Developer Mode & Diagnostics
        developerModeManager = com.example.developer.DeveloperModeManager(
            context = this,
            selfRepairEngine = selfRepairEngine,
            diagnosticEngine = systemDiagnosticEngine,
            healthMonitor = systemHealthMonitor,
            scope = applicationScope
        )
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Log.i(TAG, "MEMORY_TRIM: Received trim memory level $level")
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            // Trim cached items, invoke GC, and release unpinned buffers
            try {
                System.gc()
            } catch (e: Exception) {
                Log.w(TAG, "Error during memory trim cleanup: ${e.message}")
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "MEMORY_TRIM: Low memory warning received from OS")
        try {
            System.gc()
        } catch (e: Exception) {
            Log.w(TAG, "Error during low memory cleanup: ${e.message}")
        }
    }

    override fun onTerminate() {
        Log.i(TAG, "VOICE_DEBUG: APPLICATION_TERMINATED")
        voiceController.destroy()
        developerModeManager.destroy()
        super.onTerminate()
    }

    companion object {
        private const val TAG = "AgentApplication"
    }
}
