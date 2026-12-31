package com.example.core.agent

import android.content.Context
import android.util.Log
import com.example.agents.ActionAgent
import com.example.agents.LearningAgent
import com.example.agents.MemoryAgent
import com.example.agents.ObsidianAgent
import com.example.agents.RecoveryAgent
import com.example.agents.ResearchAgent
import com.example.agents.SafetyAgent
import com.example.agents.SyncAgent
import com.example.agents.VerificationAgent
import com.example.agents.VisionAgent
import com.example.agents.VoiceAgent
import com.example.ai.AIProvider
import com.example.ai.GeminiAIProvider
import com.example.ai.GeminiClient
import com.example.ai.LocalFallbackAIProvider
import com.example.core.planner.TaskPlanner
import com.example.data.db.entities.TaskEntity
import com.example.data.model.AgentAction
import com.example.data.model.AgentState
import com.example.data.model.AgentTask
import com.example.data.repository.AgentRepository
import com.example.discovery.AppDiscoveryManager
import com.example.language.ConversationLanguageMemory
import com.example.language.LanguageDetector
import com.example.language.MultilingualPhrases
import com.example.personality.ConversationContextManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AgentBrain(
    private val context: Context,
    private val repository: AgentRepository,
    val voiceAgent: VoiceAgent,
    val visionAgent: VisionAgent,
    val memoryAgent: MemoryAgent,
    val researchAgent: ResearchAgent,
    val learningAgent: LearningAgent,
    val actionAgent: ActionAgent,
    val verificationAgent: VerificationAgent,
    val safetyAgent: SafetyAgent,
    val recoveryAgent: RecoveryAgent,
    val obsidianAgent: ObsidianAgent? = null,
    val syncAgent: SyncAgent? = null,
    val planner: TaskPlanner = TaskPlanner()
) {
    companion object {
        private const val TAG = "AgentBrain"
    }

    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private var executionJob: Job? = null

    val languageMemory = ConversationLanguageMemory()
    val languageDetector = LanguageDetector(languageMemory)
    val contextManager = ConversationContextManager()

    private val geminiClient = GeminiClient()
    private val geminiProvider: AIProvider = GeminiAIProvider(geminiClient)
    private lateinit var fallbackProvider: AIProvider

    private val _brainState = MutableStateFlow(AgentBrainState.IDLE)
    val brainState: StateFlow<AgentBrainState> = _brainState.asStateFlow()

    private val _activeStatus = MutableStateFlow(ActiveAgentStatus())
    val activeStatus: StateFlow<ActiveAgentStatus> = _activeStatus.asStateFlow()

    private val _currentTask = MutableStateFlow<AgentTask?>(null)
    val currentTask: StateFlow<AgentTask?> = _currentTask.asStateFlow()

    private val _pendingConfirmationAction = MutableStateFlow<AgentAction?>(null)
    val pendingConfirmationAction: StateFlow<AgentAction?> = _pendingConfirmationAction.asStateFlow()

    fun initializeFallback(appDiscoveryManager: AppDiscoveryManager) {
        fallbackProvider = LocalFallbackAIProvider(appDiscoveryManager, languageDetector)
    }

    /**
     * Emergency Stop: Immediately cancels ongoing execution and speaks natural acknowledgement.
     */
    fun triggerEmergencyStop(source: String = "USER") {
        Log.i(TAG, "EMERGENCY_STOP triggered by $source")
        executionJob?.cancel()
        executionJob = null
        _brainState.value = AgentBrainState.CANCELLED
        _activeStatus.value = ActiveAgentStatus(
            activeAgentName = "MasterAgent",
            currentActionDescription = "Execution stopped by user",
            progressPercent = 0
        )
        voiceAgent.stopSpeaking()

        val currentLang = languageMemory.currentLanguageState.value.language
        val stopAck = contextManager.getInterruptionResponse(currentLang)
        voiceAgent.speak(stopAck, currentLang)

        scope.launch {
            _currentTask.value?.let { current ->
                repository.updateTask(
                    TaskEntity(
                        id = current.id,
                        goal = current.goal,
                        status = "CANCELLED",
                        stepsJson = "[]",
                        createdAt = current.startTime,
                        completedAt = System.currentTimeMillis(),
                        resultMessage = "Stopped by $source"
                    )
                )
            }
            repository.log("SECURITY", "Emergency Stop", "Task execution halted by $source command")
        }
    }

    /**
     * Primary entry point for voice commands or UI text inputs.
     */
    fun processGoal(rawGoal: String) {
        val trimmed = rawGoal.trim()
        if (trimmed.isBlank()) return

        // 1. Check for Voice Interruption / Stop Command
        if (voiceAgent.isInterruption(trimmed) || trimmed.equals("stop", ignoreCase = true) || trimmed.equals("ruko", ignoreCase = true)) {
            triggerEmergencyStop("VOICE_COMMAND")
            return
        }

        // 2. Strip Wake Word if present
        val effectiveGoal = voiceAgent.stripWakeWord(trimmed)
        if (effectiveGoal.isBlank()) {
            val lang = languageDetector.detectLanguage(trimmed).language
            val promptAck = when (lang) {
                "hi" -> "हाँ, बताइए क्या करना है?"
                "hi-en" -> "Haan, bolo kya madad karoon?"
                else -> "Yes, how can I help you?"
            }
            voiceAgent.speak(promptAck, lang)
            return
        }

        // 3. Stop previous task cleanly
        executionJob?.cancel()

        executionJob = scope.launch {
            executeGoalPipeline(effectiveGoal)
        }
    }

    private suspend fun executeGoalPipeline(goal: String) {
        _brainState.value = AgentBrainState.UNDERSTANDING
        _activeStatus.value = ActiveAgentStatus(
            activeAgentName = "MasterAgent",
            currentActionDescription = "Understanding goal: \"$goal\"",
            progressPercent = 10
        )

        // Language Detection
        val languageContext = languageDetector.detectLanguage(goal)
        languageMemory.updateLanguage(languageContext)
        contextManager.recordUserTurn(goal)

        val taskId = UUID.randomUUID().toString()
        val task = AgentTask(
            id = taskId,
            goal = goal,
            language = languageContext.language,
            state = AgentState.PLANNING,
            steps = emptyList(),
            startTime = System.currentTimeMillis()
        )
        _currentTask.value = task
        repository.saveTask(TaskEntity(taskId, goal, "RUNNING", "[]", task.startTime, null, null))
        repository.log("INFO", "Goal Received", "Processing goal: \"$goal\" (${languageContext.language})")

        // 4. Memory & Context Retrieval
        _activeStatus.value = ActiveAgentStatus(
            activeAgentName = "MemoryAgent",
            currentActionDescription = "Retrieving relevant neural memories & facts",
            progressPercent = 25
        )
        val memories = memoryAgent.searchContext(goal, maxResults = 3)

        // 4.1 Check for Obsidian Direct Voice Commands
        val lowerGoal = goal.lowercase(java.util.Locale.ROOT)
        if (lowerGoal.contains("connect obsidian") || lowerGoal.contains("use obsidian for memory") || lowerGoal.contains("obsidian connect")) {
            obsidianAgent?.connectVault()
            syncAgent?.triggerBackgroundSync()
            val ackMsg = if (languageContext.language.startsWith("hi")) "Obsidian memory connect ho gaya hai aur vault sync shuru kar diya hai." else "Obsidian vault connected and memory synchronization started."
            voiceAgent.speak(ackMsg, languageContext.language)
            _brainState.value = AgentBrainState.COMPLETED
            _activeStatus.value = ActiveAgentStatus(activeAgentName = "ObsidianAgent", currentActionDescription = "Vault Connected", progressPercent = 100)
            return
        }

        if (lowerGoal.contains("disconnect obsidian") || lowerGoal.contains("obsidian disconnect")) {
            obsidianAgent?.disconnectVault()
            val ackMsg = if (languageContext.language.startsWith("hi")) "Obsidian disconnect kar diya hai. Ab sirf local memory use hogi." else "Obsidian disconnected. Using local memory only."
            voiceAgent.speak(ackMsg, languageContext.language)
            _brainState.value = AgentBrainState.COMPLETED
            _activeStatus.value = ActiveAgentStatus(activeAgentName = "ObsidianAgent", currentActionDescription = "Vault Disconnected", progressPercent = 100)
            return
        }

        if (lowerGoal.contains("sync obsidian") || lowerGoal.contains("sync my memory") || lowerGoal.contains("sync memory")) {
            _activeStatus.value = ActiveAgentStatus(activeAgentName = "SyncAgent", currentActionDescription = "Synchronizing with Obsidian", progressPercent = 50)
            val result = syncAgent?.syncNow()
            val ackMsg = if (result?.isSuccess == true) {
                if (languageContext.language.startsWith("hi")) "Obsidian sync complete ho gaya. ${result.exportedCount} export aur ${result.importedCount} import huye." else "Obsidian sync completed. Exported ${result.exportedCount} and imported ${result.importedCount} notes."
            } else {
                if (languageContext.language.startsWith("hi")) "Obsidian sync me samasya aayi: ${result?.errorMessage ?: "Vault error"}" else "Obsidian sync error: ${result?.errorMessage ?: "Vault error"}"
            }
            voiceAgent.speak(ackMsg, languageContext.language)
            _brainState.value = AgentBrainState.COMPLETED
            _activeStatus.value = ActiveAgentStatus(activeAgentName = "SyncAgent", currentActionDescription = "Sync Complete", progressPercent = 100)
            return
        }

        if (lowerGoal.startsWith("save this to obsidian") || lowerGoal.startsWith("remember this in obsidian") || lowerGoal.contains("obsidian me save")) {
            val contentToSave = goal.replace(Regex("""(?i)^(?:save\s+this\s+to\s+obsidian|remember\s+this\s+in\s+obsidian|obsidian\s+me\s+save\s+karo)\s*[:\-]?\s*"""), "").trim()
            if (contentToSave.isNotBlank()) {
                val title = contentToSave.take(40)
                memoryAgent.storeFact(title = title, content = contentToSave, tags = listOf("obsidian_manual", "user_saved"))
                syncAgent?.triggerBackgroundSync()
                val ackMsg = if (languageContext.language.startsWith("hi")) "Ise Obsidian aur local memory me save kar liya hai." else "Saved this note to Obsidian knowledge vault."
                voiceAgent.speak(ackMsg, languageContext.language)
                _brainState.value = AgentBrainState.COMPLETED
                _activeStatus.value = ActiveAgentStatus(activeAgentName = "ObsidianAgent", currentActionDescription = "Saved to Obsidian", progressPercent = 100)
                return
            }
        }

        if (lowerGoal.contains("search my obsidian") || (lowerGoal.contains("find my") && lowerGoal.contains("notes")) || lowerGoal.contains("show my saved android links") || lowerGoal.contains("saved links")) {
            val query = goal.replace(Regex("""(?i)^(?:search\s+my\s+obsidian|find\s+my|show\s+my\s+saved\s+android\s+links|saved\s+links)\s*[:\-]?\s*"""), "").trim()
            val effectiveQuery = if (query.isBlank()) "Android" else query
            val vaultResults = obsidianAgent?.searchVault(effectiveQuery) ?: emptyList()
            val ackMsg = if (vaultResults.isNotEmpty()) {
                val titles = vaultResults.take(3).joinToString(", ") { it.title }
                if (languageContext.language.startsWith("hi")) "Obsidian me ye notes mile: $titles." else "Found these notes in Obsidian: $titles."
            } else {
                if (languageContext.language.startsWith("hi")) "Obsidian me \"$effectiveQuery\" se related notes nahi mile." else "No matching notes found in Obsidian for \"$effectiveQuery\"."
            }
            voiceAgent.speak(ackMsg, languageContext.language)
            _brainState.value = AgentBrainState.COMPLETED
            _activeStatus.value = ActiveAgentStatus(activeAgentName = "ObsidianAgent", currentActionDescription = "Search Complete", progressPercent = 100)
            return
        }

        // 5. Task Planning
        _brainState.value = AgentBrainState.PLANNING
        _activeStatus.value = ActiveAgentStatus(
            activeAgentName = "TaskPlanner",
            currentActionDescription = "Synthesizing step-by-step execution plan",
            progressPercent = 40
        )

        val taskPlan = planner.planGoal(goal)
        val domainActions = planner.toDomainActions(taskPlan)

        // Provide natural spoken start acknowledgement
        val ack = contextManager.getStartingAcknowledgement(goal, languageContext.language)
        contextManager.recordAssistantTurn(ack)
        voiceAgent.speak(ack, languageContext.language)

        // 6. Handle Autonomous Learning / Research Specialization
        if (taskPlan.domain == "autonomous_learning") {
            _activeStatus.value = ActiveAgentStatus(
                activeAgentName = "LearningAgent",
                currentActionDescription = "Synthesizing operational skill from query",
                progressPercent = 60
            )
            val report = learningAgent.learnSkillFromQuery(goal)
            val finishAck = "Maine ${report.topic} ke concepts learn karke structured skill register kar di hai."
            voiceAgent.speak(finishAck, languageContext.language)
            _brainState.value = AgentBrainState.COMPLETED
            _activeStatus.value = ActiveAgentStatus(activeAgentName = "MasterAgent", currentActionDescription = "Completed", progressPercent = 100)
            return
        }

        // 7. Step-by-Step Execution with Multi-Agent Delegation
        _brainState.value = AgentBrainState.EXECUTING
        var currentScreen = visionAgent.captureCurrentScreen()
        var stepIndex = 0

        for (action in domainActions) {
            if (_brainState.value == AgentBrainState.CANCELLED) break
            stepIndex++

            val progress = 40 + ((stepIndex.toFloat() / domainActions.size.toFloat()) * 50).toInt()
            _activeStatus.value = ActiveAgentStatus(
                activeAgentName = "ActionAgent",
                currentActionDescription = "Executing ${action.type.name} on ${action.target?.text ?: action.packageName ?: "screen"}",
                progressPercent = progress,
                stepCount = stepIndex,
                totalSteps = domainActions.size
            )

            // Safety Policy Check
            val safetyResult = safetyAgent.evaluateAction(action)
            if (safetyResult.requiresUserConfirmation) {
                _brainState.value = AgentBrainState.WAITING_FOR_PERMISSION
                _pendingConfirmationAction.value = safetyResult.sanitizedAction
                repository.log("SECURITY", "Confirmation Required", safetyResult.reason)
                val promptMsg = "Is action ke liye aapki confirmation chahiye."
                voiceAgent.speak(promptMsg, languageContext.language)
                break
            }

            // Action Execution
            val preScreen = visionAgent.captureCurrentScreen()
            val execResult = actionAgent.executeAction(safetyResult.sanitizedAction, preScreen)
            delay(800L) // Settle window

            // Result Verification
            _brainState.value = AgentBrainState.VERIFYING
            val postScreen = visionAgent.captureCurrentScreen()
            val verification = verificationAgent.verifyStep(safetyResult.sanitizedAction, execResult, preScreen, postScreen)

            if (!verification.isVerified) {
                // Self-Healing / Recovery Flow
                _brainState.value = AgentBrainState.RECOVERING
                _activeStatus.value = ActiveAgentStatus(
                    activeAgentName = "RecoveryAgent",
                    currentActionDescription = "Attempting self-healing recovery",
                    progressPercent = progress
                )
                repository.log("OBSERVATION", "Verification Warning", verification.description)

                val recoveryAttempt = recoveryAgent.generateRecovery(safetyResult.sanitizedAction, postScreen, attemptNumber = 1)
                if (recoveryAttempt != null) {
                    delay(recoveryAttempt.backoffDelayMs)
                    actionAgent.executeAction(recoveryAttempt.recoveryAction, postScreen)
                }
            }

            currentScreen = visionAgent.captureCurrentScreen()
            _brainState.value = AgentBrainState.EXECUTING
        }

        // 8. Memory Update & Completion
        if (_brainState.value != AgentBrainState.CANCELLED && _brainState.value != AgentBrainState.WAITING_FOR_PERMISSION) {
            _brainState.value = AgentBrainState.COMPLETED
            _activeStatus.value = ActiveAgentStatus(
                activeAgentName = "MasterAgent",
                currentActionDescription = "Task completed successfully",
                progressPercent = 100
            )

            val completionPhrase = MultilingualPhrases.getTaskCompletedFeedback(languageContext.language)
            contextManager.recordAssistantTurn(completionPhrase)
            voiceAgent.speak(completionPhrase, languageContext.language)

            // Store Task Episodic Memory
            memoryAgent.storeFact(
                title = "Completed Goal: $goal",
                content = "Successfully executed ${domainActions.size} steps for goal: $goal. Domain: ${taskPlan.domain}",
                tags = listOf("task_history", taskPlan.domain)
            )

            repository.updateTask(
                TaskEntity(
                    id = taskId,
                    goal = goal,
                    status = "COMPLETED",
                    stepsJson = "[]",
                    createdAt = task.startTime,
                    completedAt = System.currentTimeMillis(),
                    resultMessage = "Completed ${domainActions.size} steps"
                )
            )

            // Asynchronously sync new episodic memory with Obsidian Vault
            syncAgent?.triggerBackgroundSync()
        }
    }

    fun confirmPendingAction() {
        val action = _pendingConfirmationAction.value ?: return
        _pendingConfirmationAction.value = null
        _brainState.value = AgentBrainState.EXECUTING
        executionJob?.cancel()
        executionJob = scope.launch {
            val screen = visionAgent.captureCurrentScreen()
            actionAgent.executeAction(action, screen)
            _brainState.value = AgentBrainState.COMPLETED
        }
    }

    fun rejectPendingAction() {
        _pendingConfirmationAction.value = null
        _brainState.value = AgentBrainState.IDLE
        scope.launch {
            repository.log("SECURITY", "Action Rejected", "User rejected high-risk confirmation")
        }
    }
}
