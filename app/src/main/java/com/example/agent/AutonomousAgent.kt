package com.example.agent

import android.content.Context
import android.util.Log
import com.example.accessibility.AgentAccessibilityService
import com.example.actions.ActionExecutor
import com.example.ai.ActionParser
import com.example.ai.AgentStepDecision
import com.example.ai.GeminiClient
import com.example.ai.PromptManager
import com.example.data.db.entities.TaskEntity
import com.example.data.db.entities.WorkflowEntity
import com.example.data.model.ActionResult
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.AgentState
import com.example.data.model.AgentTask
import com.example.data.model.RiskLevel
import com.example.data.model.ScreenState
import com.example.data.model.StepStatus
import com.example.data.model.TaskStep
import com.example.data.repository.AgentRepository
import com.example.discovery.AppDiscoveryManager
import com.example.language.ConversationLanguageMemory
import com.example.language.LanguageDetectionResult
import com.example.language.LanguageDetector
import com.example.language.MultilingualPhrases
import com.example.language.ResponseLanguageMode
import com.example.language.SupportedLanguage
import com.example.learning.AutonomousLearningEngine
import com.example.learning.model.Skill
import com.example.learning.model.VerificationStatus
import com.example.memory.MemoryManager
import com.example.offline.OfflineCommandInterpreter
import com.example.personality.ConversationContextManager
import com.example.security.ActionPermissionPolicy
import com.example.security.SensitiveDataFilter
import com.example.voice.TextToSpeechManager
import com.example.voice.VoiceController
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class AutonomousAgent(
    private val context: Context,
    private val repository: AgentRepository,
    private val ttsManager: TextToSpeechManager,
    private val appDiscoveryManager: AppDiscoveryManager,
    val memoryManager: MemoryManager,
    val learningEngine: AutonomousLearningEngine,
    private val voiceController: VoiceController? = null
) {
    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private var executionJob: Job? = null

    val languageMemory = ConversationLanguageMemory()
    val languageDetector = LanguageDetector(languageMemory)
    val contextManager = ConversationContextManager()

    private val geminiClient = GeminiClient()
    private val actionExecutor = ActionExecutor(context, appDiscoveryManager)
    private val verificationEngine = VerificationEngine()
    private val recoveryManager = RecoveryManager()
    private val offlineInterpreter = OfflineCommandInterpreter(appDiscoveryManager, languageDetector)

    // Fast Path & Error Boundary Infrastructure
    val observabilityLogger = com.example.errorboundary.DualObservabilityLogger()
    val errorBoundary = com.example.errorboundary.ErrorBoundary(observabilityLogger)
    val requestClassifier = com.example.fastpath.RequestClassifier(appDiscoveryManager)
    val fastPathEngine = com.example.fastpath.FastPathEngine(
        context = context,
        geminiClient = geminiClient,
        actionExecutor = actionExecutor,
        appDiscoveryManager = appDiscoveryManager,
        ttsManager = ttsManager,
        languageDetector = languageDetector,
        errorBoundary = errorBoundary
    )
    val conversationMode = com.example.fastpath.ConversationMode(fastPathEngine, requestClassifier)

    private val _agentState = MutableStateFlow(AgentState.IDLE)
    val agentState: StateFlow<AgentState> = _agentState.asStateFlow()

    private val _currentTask = MutableStateFlow<AgentTask?>(null)
    val currentTask: StateFlow<AgentTask?> = _currentTask.asStateFlow()

    private val _pendingConfirmationAction = MutableStateFlow<AgentAction?>(null)
    val pendingConfirmationAction: StateFlow<AgentAction?> = _pendingConfirmationAction.asStateFlow()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val stepListType = Types.newParameterizedType(List::class.java, TaskStep::class.java)

    fun setPreferredModel(model: String) {
        geminiClient.activeModel = model
    }

    fun startGoal(goal: String, explicitLanguageOverride: String? = null) {
        val trimmedGoal = goal.trim()
        if (trimmedGoal.isBlank()) return

        // 1. Check for USER INTERRUPTION ("ruko", "stop", "cancel", "ruk jao")
        if (contextManager.isInterruption(trimmedGoal)) {
            Log.i(TAG, "VOICE_DEBUG: USER_INTERRUPTION_DETECTED text=\"$trimmedGoal\"")
            stopAgent()
            val detected = languageDetector.detectLanguage(trimmedGoal)
            val ack = contextManager.getInterruptionResponse(detected.language)
            contextManager.recordUserTurn(trimmedGoal)
            contextManager.recordAssistantTurn(ack)
            scope.launch {
                repository.log("INTERRUPT", "User Interruption", "Stopped active execution: \"$trimmedGoal\"")
            }
            ttsManager.speak(ack, detected.language)
            return
        }

        stopAgent() // Cancel previous task if any
        voiceController?.notifyProcessingStarted()

        // 2. Check for explicit language switch voice commands
        val voiceLangCmd = languageDetector.checkVoiceLanguageCommand(trimmedGoal)
        if (voiceLangCmd != null) {
            languageMemory.setPreferredMode(voiceLangCmd)
            val ackMessage = when (voiceLangCmd) {
                ResponseLanguageMode.AUTO -> "Automatic language detection enabled."
                ResponseLanguageMode.ENGLISH -> "Switched to English."
                ResponseLanguageMode.HINDI -> "अब मैं हिन्दी में बात करूँगा।"
                ResponseLanguageMode.HINGLISH -> "Theek hai, ab Hinglish mein baat karenge."
                ResponseLanguageMode.MARATHI -> "आता मी मराठीत बोलेन."
                ResponseLanguageMode.BENGALI -> "এখন আমি বাংলায় কথা বলব।"
                ResponseLanguageMode.TAMIL -> "இப்போது நான் தமிழில் பேசுவேன்."
                ResponseLanguageMode.TELUGU -> "ఇప్పుడు నేను తెలుగులో మాట్లాడతాను."
                ResponseLanguageMode.GUJARATI -> "હવે હું ગુજરાતીમાં બોલીશ."
                ResponseLanguageMode.PUNJABI -> "ਹੁਣ ਮੈਂ ਪੰਜਾਬੀ ਵਿੱਚ ਗੱਲ ਕਰਾਂਗਾ।"
                ResponseLanguageMode.KANNADA -> "ಈಗ ನಾನು ಕನ್ನಡದಲ್ಲಿ ಮಾತನಾಡುತ್ತೇನೆ."
                ResponseLanguageMode.MALAYALAM -> "ഇനി ഞാൻ മലയാളത്തിൽ സംസാരിക്കും."
                ResponseLanguageMode.URDU -> "اب میں اردو میں بات کروں گا۔"
            }
            contextManager.recordUserTurn(trimmedGoal)
            contextManager.recordAssistantTurn(ackMessage)
            scope.launch {
                repository.log("LANGUAGE", "Language Preference Changed", "${voiceLangCmd.displayName} via voice command")
            }
            ttsManager.speak(ackMessage, voiceLangCmd.languageCode)
            return
        }

        // 3. Automatic Language Detection Pipeline
        val detectedResult = if (!explicitLanguageOverride.isNullOrBlank() && explicitLanguageOverride != "auto") {
            val supported = SupportedLanguage.fromCode(explicitLanguageOverride)
            LanguageDetectionResult(
                language = supported.code,
                languageName = supported.displayName,
                script = supported.scriptName,
                confidence = 1.0f,
                mixedLanguage = (supported == SupportedLanguage.HINGLISH)
            )
        } else {
            languageDetector.detectLanguage(trimmedGoal)
        }

        contextManager.recordUserTurn(trimmedGoal)

        // 4. Request Classification & Fast Path Gate (Modules 249-251, 256-257, 264)
        val classified = requestClassifier.classify(trimmedGoal)
        observabilityLogger.logUserEvent(
            message = "Received: \"$trimmedGoal\" -> Category: ${classified.category.displayName} (Level ${classified.recommendedComplexityLevel})",
            category = "Classification"
        )
        observabilityLogger.logDeveloperEvent(
            domain = com.example.errorboundary.model.SubsystemDomain.AGENTS,
            technicalError = "Request classified as ${classified.category.name} (Conf: ${classified.confidence}, FastPath: ${classified.isFastPathEligible})",
            severity = com.example.errorboundary.model.ErrorSeverity.INFO,
            recoveryAttempted = "Complexity Routing"
        )

        // If eligible for Fast Path (Simple Greeting, Simple Question, Simple Device Command):
        if (classified.isFastPathEligible) {
            _agentState.value = AgentState.EXECUTING
            executionJob = scope.launch {
                val handled = fastPathEngine.executeFastPath(classified) { spokenResponse ->
                    contextManager.recordAssistantTurn(spokenResponse)
                    observabilityLogger.logUserEvent("Answered: \"$spokenResponse\"", category = "FastPath")
                }
                if (handled) {
                    _agentState.value = AgentState.COMPLETED
                    repository.log("FAST_PATH", "Direct Response Delivered", "${classified.category.displayName}: \"$trimmedGoal\"")
                    return@launch
                }
                // If fast path couldn't fulfill directly, fall through to autonomous loop
                val fallbackTask = AgentTask(goal = trimmedGoal, language = detectedResult.language, state = AgentState.PLANNING)
                _currentTask.value = fallbackTask
                runAutonomousLoop(fallbackTask, detectedResult)
            }
            return
        }

        val task = AgentTask(
            goal = trimmedGoal,
            language = detectedResult.language,
            state = AgentState.PLANNING
        )
        _currentTask.value = task
        _agentState.value = AgentState.PLANNING

        executionJob = scope.launch {
            repository.log(
                "LANGUAGE",
                "Language Detected",
                "${detectedResult.languageName} (${detectedResult.language}) | Conf: ${(detectedResult.confidence * 100).toInt()}% | Style: ${contextManager.personalityStyle.value.displayName}"
            )
            repository.log("INFO", "Goal Received", "User goal: \"$trimmedGoal\" [Complexity Level: ${classified.recommendedComplexityLevel}]")

            val lowerGoal = trimmedGoal.lowercase(Locale.ROOT)

            // A. Explicit Neural Memory Command Handler ("Remember this...", "Save this link...", "What do you remember...")
            if (isMemoryCommand(lowerGoal)) {
                handleMemoryCommand(trimmedGoal, detectedResult)
                return@launch
            }

            // B. Autonomous Learning Command Handler ("Learn how to...", "Market structure seekho...", "Learn what I am doing")
            if (isLearningCommand(lowerGoal)) {
                handleLearningCommand(trimmedGoal, detectedResult)
                return@launch
            }

            // C. Offline heuristic check (fast response)
            val offlineDecision = offlineInterpreter.interpret(trimmedGoal)
            if (offlineDecision != null) {
                repository.log("ACTION", "Offline Interpreter Matched", offlineDecision.reason)
                executeOfflinePlan(task, offlineDecision, detectedResult)
                return@launch
            }

            // D. Start Autonomous Control Loop with Context, Memory & Acquired Skills
            runAutonomousLoop(task, detectedResult)
        }
    }

    private fun isMemoryCommand(lowerGoal: String): Boolean {
        return lowerGoal.startsWith("remember") || lowerGoal.startsWith("save link") ||
                lowerGoal.startsWith("save this") || lowerGoal.startsWith("store this") ||
                lowerGoal.contains("yaad rakh") || lowerGoal.contains("yaad rakho") ||
                lowerGoal.contains("what do you remember") || lowerGoal.contains("saved memories") ||
                lowerGoal.contains("saved links") || lowerGoal.startsWith("forget") ||
                lowerGoal.contains("delete memory")
    }

    private suspend fun handleMemoryCommand(goal: String, languageContext: LanguageDetectionResult) {
        val lower = goal.lowercase(Locale.ROOT)
        val isHindiOrHinglish = languageContext.language in listOf("hi", "hi-en")

        when {
            lower.startsWith("forget") || lower.contains("delete memory") -> {
                val query = lower.replace(Regex("""^(?:forget|delete\s+memory)\s*"""), "").trim()
                val matches = memoryManager.search(query, limit = 1)
                val response = if (matches.isNotEmpty()) {
                    memoryManager.forget(matches.first().memory.id)
                    if (isHindiOrHinglish) "Theek hai, maine \"${matches.first().memory.title}\" memory ko delete kar diya."
                    else "Deleted memory: \"${matches.first().memory.title}\"."
                } else {
                    if (isHindiOrHinglish) "Mujhe aisi koi memory nahi mili."
                    else "I couldn't find a matching memory to delete."
                }
                contextManager.recordAssistantTurn(response)
                repository.log("MEMORY", "Memory Action", response)
                ttsManager.speak(response, languageContext.language)
                _agentState.value = AgentState.COMPLETED
            }
            lower.contains("what do you remember") || lower.contains("saved memories") || lower.contains("saved links") -> {
                val query = lower.replace(Regex("""^(?:what do you remember about|show me|saved memories|saved links|dikhao)\s*"""), "").trim()
                val results = if (query.isNotBlank()) memoryManager.search(query, limit = 3) else emptyList()
                val response = if (results.isNotEmpty()) {
                    val items = results.joinToString("; ") { "${it.memory.title} (${it.memory.type.displayName})" }
                    if (isHindiOrHinglish) "Maine ye yaad rakha hai: $items"
                    else "Here is what I remember: $items"
                } else {
                    if (isHindiOrHinglish) "Aapne is baare mein abhi tak kuch store nahi kiya hai."
                    else "I don't have any specific memories stored for that yet."
                }
                contextManager.recordAssistantTurn(response)
                repository.log("MEMORY", "Memory Query", response)
                ttsManager.speak(response, languageContext.language)
                _agentState.value = AgentState.COMPLETED
            }
            else -> {
                // Remember / Save link
                val stored = memoryManager.extractAndStoreMemoryFromConversation(goal)
                val response = if (stored != null) {
                    if (isHindiOrHinglish) "Haan, maine \"${stored.title}\" yaad rakh liya."
                    else "Saved to memory: \"${stored.title}\"."
                } else {
                    if (isHindiOrHinglish) "Theek hai, maine note kar liya."
                    else "Got it, saved."
                }
                contextManager.recordAssistantTurn(response)
                repository.log("MEMORY", "Memory Stored", "Title: ${stored?.title ?: "Memory"}")
                ttsManager.speak(response, languageContext.language)
                _agentState.value = AgentState.COMPLETED
            }
        }
    }

    private fun isLearningCommand(lowerGoal: String): Boolean {
        return lowerGoal.startsWith("learn") || lowerGoal.startsWith("study") ||
                lowerGoal.startsWith("seekho") || lowerGoal.startsWith("sikho") ||
                lowerGoal.startsWith("samjho") || lowerGoal.contains("demonstration") ||
                lowerGoal.contains("learn what i am doing")
    }

    private suspend fun handleLearningCommand(goal: String, languageContext: LanguageDetectionResult) {
        val lower = goal.lowercase(Locale.ROOT)
        val isHindiOrHinglish = languageContext.language in listOf("hi", "hi-en")

        if (lower.contains("demonstration") || lower.contains("learn what i am doing") || lower.contains("seekho jo main kar raha")) {
            if (!learningEngine.isDemonstrationRecording) {
                learningEngine.startDemonstrationRecording()
                val response = if (isHindiOrHinglish) "Demonstration mode shuru ho gaya hai. Aap jo karenge main seekh raha hoon."
                else "Demonstration recording started. Perform the task on screen and I will learn the skill."
                contextManager.recordAssistantTurn(response)
                repository.log("LEARNING", "Demonstration Mode", "Started recording user demonstration actions")
                ttsManager.speak(response, languageContext.language)
            } else {
                val skill = learningEngine.finalizeDemonstration("Custom User Workflow")
                val response = if (isHindiOrHinglish) "Demonstration complete. Naya skill \"${skill.name}\" verify ho gaya."
                else "Demonstration complete. Acquired new verified skill: \"${skill.name}\"."
                contextManager.recordAssistantTurn(response)
                repository.log("LEARNING", "Demonstration Finalized", "Created skill: ${skill.name}")
                ttsManager.speak(response, languageContext.language)
            }
            _agentState.value = AgentState.COMPLETED
            return
        }

        // Autonomous Learning Pipeline
        val ack = if (isHindiOrHinglish) "Theek hai, main is topic ko study kar ke autonomous skill synthesize kar raha hoon..."
        else "Analyzing topic and synthesizing autonomous skill in sandbox..."
        ttsManager.speak(ack, languageContext.language)

        val report = learningEngine.learnTopic(goal)
        val response = if (isHindiOrHinglish) {
            "Seekh liya! \"${report.topic}\" par naya skill \"${report.generatedSkill?.name ?: "Skill"}\" verify ho chuka hai. Confidence ${(report.confidence * 100).toInt()}%."
        } else {
            "Learned and verified skill \"${report.generatedSkill?.name ?: "Skill"}\" for ${report.topic} with ${(report.confidence * 100).toInt()}% confidence."
        }

        contextManager.recordAssistantTurn(response)
        repository.log("LEARNING", "Topic Learned", "Skill: ${report.generatedSkill?.name}, Domain: ${report.topic}, Concepts: ${report.learnedConcepts.size}")
        ttsManager.speak(response, languageContext.language)
        _agentState.value = AgentState.COMPLETED
    }

    private suspend fun runAutonomousLoop(initialTask: AgentTask, languageContext: LanguageDetectionResult) {
        var task = initialTask
        val maxSteps = 10
        var stepCount = 0
        val historySummaries = mutableListOf<String>()
        var targetAppTracked: String? = contextManager.lastOpenedApp

        _agentState.value = AgentState.OBSERVING

        while (stepCount < maxSteps && _agentState.value != AgentState.CANCELLED && _agentState.value != AgentState.FAILED) {
            stepCount++

            // 1. OBSERVE LIVE SCREEN
            _agentState.value = AgentState.OBSERVING
            val accessibilityService = AgentAccessibilityService.instance
            val liveScreen = accessibilityService?.captureLiveScreenState() ?: ScreenState()
            val currentPkg = liveScreen.packageName.ifBlank {
                AgentAccessibilityService.currentPackage.value.ifBlank { context.packageName }
            }

            val installedApps = appDiscoveryManager.getInstalledApps().map { it.appName }

            repository.log(
                "OBSERVATION",
                "Screen Observed",
                "Package: $currentPkg, Elements: ${liveScreen.elements.size}"
            )

            // 2. QUERY NEURAL MEMORY & LEARNED SKILLS CONTEXT
            val memoryContext = memoryManager.getRelevantContextForPrompt(task.goal, limit = 3)
            val matchingSkills = learningEngine.skillRegistry.findMatchingSkills(task.goal)
            if (stepCount == 1) {
                val verifiedSkill = matchingSkills.firstOrNull {
                    it.verificationStatus == VerificationStatus.VERIFIED &&
                        it.procedures.isNotEmpty() &&
                        !it.requiresExplicitConfirmation &&
                        it.confidence >= 0.85f &&
                        it.successRate >= 0.8f
                }
                if (verifiedSkill != null && tryReplayVerifiedSkill(verifiedSkill, task, languageContext)) {
                    return
                }
            }
            val skillsContext = if (matchingSkills.isNotEmpty()) {
                "VERIFIED ACQUIRED SKILLS FOR THIS TASK:\n" + matchingSkills.joinToString("\n") {
                    "- ${it.name} (v${it.version}, status=${it.verificationStatus.displayName}): ${it.procedures.size} known execution steps"
                }
            } else ""

            // 3. PLAN WITH GEMINI USING CONVERSATION, SCREENSHOT & MEMORY CONTEXT
            _agentState.value = AgentState.PLANNING
            val prompt = PromptManager.buildPrompt(
                goal = task.goal,
                currentPackage = currentPkg,
                screenState = liveScreen,
                installedApps = installedApps,
                languageContext = languageContext,
                historySummaries = historySummaries,
                recentTurns = contextManager.getRecentTurns(6),
                personalityStyle = contextManager.personalityStyle.value,
                responseLength = contextManager.responseLength.value,
                lastOpenedApp = targetAppTracked,
                lastSearchQuery = contextManager.lastSearchQuery,
                memoryContext = memoryContext,
                skillsContext = skillsContext
            )

            repository.log("AI", "Reasoning (${contextManager.personalityStyle.value.displayName})", "Step $stepCount: Querying Gemini model...")

            val screenshotBase64 = accessibilityService?.captureScreenshotBase64()
            val decisionResult = geminiClient.reasonNextStep(prompt, screenshotBase64)
            val parsedPlan = decisionResult.getOrNull()
            if (parsedPlan == null) {
                val errorMsg = decisionResult.exceptionOrNull()?.message ?: "AI model failed to generate response"
                repository.log("ERROR", "AI Failure", errorMsg)
                handleStepFailure(task, errorMsg, languageContext)
                break
            }

            repository.log(
                "AI",
                "Decision: ${parsedPlan.status.uppercase(Locale.ROOT)}",
                "Speak: \"${parsedPlan.speakToUser ?: ""}\" | Reason: ${parsedPlan.reason}"
            )

            // 4. NATURAL SPOKEN ACKNOWLEDGEMENT
            if (!parsedPlan.speakToUser.isNullOrBlank()) {
                val targetLang = parsedPlan.detectedLanguage?.ifBlank { languageContext.language } ?: languageContext.language
                contextManager.recordAssistantTurn(parsedPlan.speakToUser)
                ttsManager.speak(parsedPlan.speakToUser, targetLang)
            }

            // Check completion status
            if (parsedPlan.status == "complete" || parsedPlan.actions.isEmpty()) {
                task = task.copy(state = AgentState.COMPLETED)
                _currentTask.value = task
                _agentState.value = AgentState.COMPLETED
                repository.log("INFO", "Task Complete", "Goal satisfied in $stepCount steps.")
                saveCompletedWorkflow(task)
                break
            }

            // 5. PROCESS ACTION STEPS
            var allStepsInPlanSuccess = true
            for (rawAction in parsedPlan.actions) {
                val action = ActionParser.toDomainAction(rawAction)
                if (_agentState.value == AgentState.CANCELLED) break

                // Security & Privacy Check
                if (ActionPermissionPolicy.requiresConfirmation(action)) {
                    repository.log("SECURITY", "High Risk Action Flagged", "Awaiting confirmation: ${action.type}")
                    _pendingConfirmationAction.value = action
                    _agentState.value = AgentState.WAITING_FOR_USER
                    return
                }

                // Privacy Data Masking
                val sanitizedAction = if (action.type == ActionType.TYPE && action.text != null) {
                    val masked = SensitiveDataFilter.maskIfSensitive(action.text)
                    if (masked != action.text) {
                        repository.log("SECURITY", "Sensitive Data Filtered", "Masked field input")
                    }
                    action.copy(text = masked)
                } else action

                // Record demonstration step if active
                if (learningEngine.isDemonstrationRecording) {
                    learningEngine.recordDemonstrationStep(
                        actionType = sanitizedAction.type.name,
                        target = sanitizedAction.target?.text ?: sanitizedAction.target?.contentDescription ?: sanitizedAction.packageName ?: "Screen",
                        params = sanitizedAction.text?.let { mapOf("text" to it) } ?: emptyMap()
                    )
                }

                // 6. EXECUTE ACTION
                _agentState.value = AgentState.EXECUTING
                val startTime = System.currentTimeMillis()
                val actionResult = actionExecutor.execute(sanitizedAction, liveScreen)
                val execTime = System.currentTimeMillis() - startTime

                repository.log(
                    if (actionResult.success) "ACTION" else "ERROR",
                    "Executed ${sanitizedAction.type}",
                    "Result: ${if (actionResult.success) "SUCCESS" else "FAILED"} (${actionResult.message}) [${execTime}ms]",
                    sanitizedAction.type.name,
                    execTime
                )

                if (sanitizedAction.type == ActionType.OPEN_APP && sanitizedAction.packageName != null) {
                    val appName = appDiscoveryManager.getAppNameFromPackage(sanitizedAction.packageName)
                    targetAppTracked = appName
                    contextManager.setLastOpenedApp(appName)
                }

                if (sanitizedAction.type == ActionType.TYPE && sanitizedAction.text != null) {
                    contextManager.setLastSearchQuery(sanitizedAction.text)
                }

                // 7. VERIFY ACTION EFFECT (Event-driven wait for UI change)
                val updatedScreen = accessibilityService?.awaitScreenChange(
                    previousTimestamp = startTime,
                    timeoutMs = 800L
                ) ?: ScreenState()
                val verification = verificationEngine.verify(sanitizedAction, actionResult, liveScreen, updatedScreen)

                if (!verification.success) {
                    repository.log("OBSERVATION", "Verification Warning", verification.message)
                    val recovery = recoveryManager.attemptRecovery(sanitizedAction, stepCount, updatedScreen)
                    if (recovery != null) {
                        val recoveryResult = actionExecutor.execute(recovery, updatedScreen)
                        repository.log(
                            if (recoveryResult.success) "ACTION" else "ERROR",
                            "Recovery ${recovery.type}",
                            recoveryResult.message,
                            recovery.type.name
                        )
                        if (!recoveryResult.success) {
                            allStepsInPlanSuccess = false
                        }
                    } else {
                        allStepsInPlanSuccess = false
                    }
                } else {
                    historySummaries.add("${sanitizedAction.type.name} on '${sanitizedAction.target?.text ?: sanitizedAction.packageName}' (${verification.message})")
                }
            }

            if (!allStepsInPlanSuccess) {
                delay(1000)
            }
        }

        if (stepCount >= maxSteps && _agentState.value != AgentState.COMPLETED) {
            val timeoutMsg = MultilingualPhrases.getTimeoutFeedback(languageContext.language)
            ttsManager.speak(timeoutMsg, languageContext.language)
            contextManager.recordAssistantTurn(timeoutMsg)
            _agentState.value = AgentState.FAILED
            repository.log("ERROR", "Task Terminated", "Max reasoning step budget ($maxSteps) reached.")
        }
    }

    private suspend fun tryReplayVerifiedSkill(
        skill: Skill,
        task: AgentTask,
        languageContext: LanguageDetectionResult
    ): Boolean {
        repository.log("LEARNING", "Fast Skill Replay", "Replaying verified skill: ${skill.name} (${skill.procedures.size} steps)")
        _agentState.value = AgentState.EXECUTING

        for (step in skill.procedures.sortedBy { it.stepIndex }) {
            if (_agentState.value == AgentState.CANCELLED) return false
            val actionType = runCatching { ActionType.valueOf(step.actionType.uppercase(Locale.ROOT)) }.getOrNull()
                ?: return false.also { learningEngine.skillRegistry.recordExecution(skill.id, false) }
            val action = AgentAction(
                type = actionType,
                target = step.target?.let { com.example.data.model.ActionTarget(text = it) },
                text = step.params["text"],
                packageName = step.params["packageName"]
            )
            if (ActionPermissionPolicy.requiresConfirmation(action)) {
                return false
            }
            val liveScreen = AgentAccessibilityService.instance?.captureLiveScreenState() ?: ScreenState()
            val result = actionExecutor.execute(action, liveScreen)
            if (!result.success) {
                learningEngine.skillRegistry.recordExecution(skill.id, false)
                repository.log("LEARNING", "Skill Replay Fallback", "Step ${step.stepIndex} failed; falling back to Gemini reasoning.")
                return false
            }
        }

        learningEngine.skillRegistry.recordExecution(skill.id, true)
        val completeFeedback = MultilingualPhrases.getTaskCompletedFeedback(languageContext.language)
        contextManager.recordAssistantTurn(completeFeedback)
        ttsManager.speak(completeFeedback, languageContext.language)
        _agentState.value = AgentState.COMPLETED
        _currentTask.value = task.copy(state = AgentState.COMPLETED)
        saveCompletedWorkflow(task)
        return true
    }

    private suspend fun executeOfflinePlan(
        task: AgentTask,
        decision: AgentStepDecision,
        languageContext: LanguageDetectionResult
    ) {
        _agentState.value = AgentState.EXECUTING

        val naturalAck = contextManager.getNaturalAcknowledgement(
            goal = task.goal,
            language = languageContext.language,
            actionDescription = decision.actions.firstOrNull()?.type
        )
        contextManager.recordAssistantTurn(naturalAck)
        ttsManager.speak(naturalAck, languageContext.language)

        for (rawAction in decision.actions) {
            val action = ActionParser.toDomainAction(rawAction)
            val startTime = System.currentTimeMillis()
            val result = actionExecutor.execute(action)
            val execTime = System.currentTimeMillis() - startTime

            repository.log(
                if (result.success) "ACTION" else "ERROR",
                "Offline: ${action.type}",
                result.message,
                action.type.name,
                execTime
            )

            if (action.type == ActionType.OPEN_APP && action.packageName != null) {
                val appName = appDiscoveryManager.getAppNameFromPackage(action.packageName)
                contextManager.setLastOpenedApp(appName)
            }
        }

        val completeFeedback = MultilingualPhrases.getTaskCompletedFeedback(languageContext.language)
        contextManager.recordAssistantTurn(completeFeedback)
        ttsManager.speak(completeFeedback, languageContext.language)

        _agentState.value = AgentState.COMPLETED
        _currentTask.value = task.copy(state = AgentState.COMPLETED)
        saveCompletedWorkflow(task)
    }

    fun confirmPendingAction() {
        val action = _pendingConfirmationAction.value ?: return
        _pendingConfirmationAction.value = null
        executionJob?.cancel()
        executionJob = scope.launch {
            repository.log("SECURITY", "Action Confirmed", "User authorized: ${action.type}")
            actionExecutor.execute(action)
            val current = _currentTask.value
            if (current != null) {
                val lang = languageDetector.detectLanguage(current.goal)
                runAutonomousLoop(current, lang)
            }
        }
    }

    fun rejectPendingAction() {
        val action = _pendingConfirmationAction.value ?: return
        _pendingConfirmationAction.value = null
        stopAgent()
        scope.launch {
            repository.log("SECURITY", "Action Rejected", "User cancelled: ${action.type}")
            ttsManager.speak("Cancelled high risk action.", "en")
        }
    }

    fun stopAgent() {
        executionJob?.cancel()
        executionJob = null
        _agentState.value = AgentState.IDLE
        _pendingConfirmationAction.value = null
    }

    private suspend fun handleStepFailure(task: AgentTask, reason: String, languageContext: LanguageDetectionResult) {
        _agentState.value = AgentState.FAILED
        _currentTask.value = task.copy(state = AgentState.FAILED)

        // Translate technical error into friendly user speech (Modules 252, 260)
        val friendlyMsg = com.example.errorboundary.FriendlyErrorTranslator.translateToFriendlyMessage(
            rawError = RuntimeException(reason),
            fallbackContext = task.goal
        )

        ttsManager.speak(friendlyMsg, languageContext.language)
        contextManager.recordAssistantTurn(friendlyMsg)

        // Observability separation (Module 263): User log gets clean feedback, Developer gets technical reason
        observabilityLogger.logUserEvent("Could not complete task: ${task.goal.take(30)}", isActionItem = true, category = "TaskFailure")
        observabilityLogger.logDeveloperEvent(
            domain = com.example.errorboundary.model.SubsystemDomain.LLM,
            technicalError = "Step execution failed on goal '${task.goal}': $reason",
            severity = com.example.errorboundary.model.ErrorSeverity.TASK_FAILURE,
            recoveryAttempted = "Friendly failure spoken to user",
            wasSilentRecovery = false
        )

        repository.log("ERROR", "Task Failed", reason)
    }

    private suspend fun saveCompletedWorkflow(task: AgentTask) {
        val workflow = WorkflowEntity(
            id = java.util.UUID.randomUUID().toString(),
            name = task.goal.take(35),
            goal = task.goal,
            triggerPattern = task.goal.lowercase(Locale.ROOT),
            stepsJson = "[]",
            targetAppPackage = null,
            executionCount = 1,
            successRate = 1.0f,
            lastUsedTimestamp = System.currentTimeMillis()
        )
        repository.saveWorkflow(workflow)
        repository.saveTask(
            TaskEntity(
                id = task.id,
                goal = task.goal,
                status = "COMPLETED",
                stepsJson = "[]",
                startTime = task.startTime,
                endTime = System.currentTimeMillis(),
                completionSummary = "Completed via autonomous flow"
            )
        )
    }

    companion object {
        private const val TAG = "AutonomousAgent"
    }
}
