package com.maya.callguardian.runtime.session_manager

import com.maya.callguardian.audio.transcription.SpeechRecognitionEngine
import com.maya.callguardian.data.preferences.SettingsRepository
import com.maya.callguardian.data.repositories.CallHistoryRepository
import com.maya.callguardian.domain.events.SessionEvent
import com.maya.callguardian.domain.models.*
import com.maya.callguardian.intelligence.caller_intelligence.CallerIntelligenceEngine
import com.maya.callguardian.intelligence.conversation_agent.ConversationAgent
import com.maya.callguardian.intelligence.conversation_agent.HeuristicSemanticAgent
import com.maya.callguardian.intelligence.scam_detection.ScamDetectionEngine
import com.maya.callguardian.intelligence.voice_authenticity.DefaultVoiceAuthenticityEngine
import com.maya.callguardian.intelligence.voice_authenticity.VoiceAuthenticityEngine
import com.maya.callguardian.notifications.MayaNotificationManager
import com.maya.callguardian.runtime.shared_state.CallSessionStateStore
import com.maya.callguardian.testing.simulated_calls.SimulatedCallScenario
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

data class SimulationStatus(
    val isAutoRunning: Boolean = false,
    val isPaused: Boolean = false,
    val completedSteps: Int = 0,
    val totalSteps: Int = SimulatedCallScenario.steps.size
) {
    val isCompleted: Boolean get() = completedSteps >= totalSteps
}

/**
 * Orchestrates call sessions, concurrent AI agents, the continuous feedback loop,
 * persistence, and notification dispatching for BRIO Confidence.
 */
class SessionManager(
    val stateStore: CallSessionStateStore = CallSessionStateStore(),
    private val callerIntelligenceEngine: CallerIntelligenceEngine = CallerIntelligenceEngine(),
    private val scamDetectionEngine: ScamDetectionEngine = ScamDetectionEngine(),
    private val conversationAgent: ConversationAgent = HeuristicSemanticAgent(),
    private val voiceAuthenticityEngine: VoiceAuthenticityEngine = DefaultVoiceAuthenticityEngine(),
    private val speechRecognitionEngine: SpeechRecognitionEngine? = null,
    private val historyRepository: CallHistoryRepository? = null,
    private val settingsRepository: SettingsRepository? = null,
    private val notificationManager: MayaNotificationManager? = null,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {

    val sessionState: StateFlow<CallSessionState> = stateStore.state

    private val _simulationStatus = MutableStateFlow(SimulationStatus())
    val simulationStatus: StateFlow<SimulationStatus> = _simulationStatus.asStateFlow()

    private val _statusNotice = MutableStateFlow<String?>(null)
    val statusNotice: StateFlow<String?> = _statusNotice.asStateFlow()

    // Simulation state
    private var simulationJob: Job? = null
    private var currentSimStepIndex: Int = 0
    private var isSimPaused: Boolean = false
    private var isListeningToSpeech: Boolean = false

    fun clearStatusNotice() {
        _statusNotice.value = null
    }

    /**
     * Starts a simulated call demonstration.
     */
    fun startSimulation(autoAdvance: Boolean = true) {
        stopSimulation()
        stopSpeechRecognition()
        _statusNotice.value = null
        currentSimStepIndex = 0
        isSimPaused = false
        _simulationStatus.value = SimulationStatus(
            isAutoRunning = autoAdvance,
            isPaused = false,
            completedSteps = 0,
            totalSteps = SimulatedCallScenario.steps.size
        )

        coroutineScope.launch {
            startSimulationInternal()
            if (autoAdvance) {
                runAutomatedSimulation()
            }
        }
    }

    suspend fun startSimulationInternal() {
        val sessionId = "sim_" + System.currentTimeMillis()
        val caller = CallerInfo(
            phoneNumber = SimulatedCallScenario.DEMO_CALLER_NUMBER,
            displayName = SimulatedCallScenario.DEMO_CALLER_NAME,
            contactStatus = ContactStatus.UNKNOWN,
            countryCode = "+91",
            formattedNumber = callerIntelligenceEngine.formatDisplayNumber(SimulatedCallScenario.DEMO_CALLER_NUMBER)
        )

        stateStore.reduce(
            SessionEvent.CallStarted(
                sessionId = sessionId,
                mode = OperationMode.SIMULATED_DEMO,
                callerInfo = caller
            )
        )

        val intelResult = callerIntelligenceEngine.analyze(
            rawNumber = caller.phoneNumber,
            isSavedContact = false
        )
        stateStore.reduce(SessionEvent.CallerIntelligenceEvaluated(intelResult))
    }

    private fun runAutomatedSimulation() {
        simulationJob = coroutineScope.launch {
            while (currentSimStepIndex < SimulatedCallScenario.steps.size) {
                if (!isSimPaused) {
                    val step = SimulatedCallScenario.steps[currentSimStepIndex]
                    processTranscriptEvent(step.transcript)
                    currentSimStepIndex++
                    _simulationStatus.value = _simulationStatus.value.copy(
                        completedSteps = currentSimStepIndex,
                        isAutoRunning = currentSimStepIndex < SimulatedCallScenario.steps.size
                    )
                }
                if (currentSimStepIndex < SimulatedCallScenario.steps.size) {
                    delay(3200)
                }
            }
            _simulationStatus.value = _simulationStatus.value.copy(isAutoRunning = false)
        }
    }

    /**
     * Advances a single step in simulation mode (or initializes & executes step 1 when idle).
     */
    fun stepSimulation() {
        _statusNotice.value = null
        val currentState = sessionState.value
        if (currentState.callState != CallState.ACTIVE || currentState.operationMode != OperationMode.SIMULATED_DEMO) {
            stopSimulation()
            stopSpeechRecognition()
            currentSimStepIndex = 0
            isSimPaused = false
            _simulationStatus.value = SimulationStatus(isAutoRunning = false, isPaused = false, completedSteps = 0)
            coroutineScope.launch {
                startSimulationInternal()
                val firstStep = SimulatedCallScenario.steps.firstOrNull()
                if (firstStep != null) {
                    processTranscriptEvent(firstStep.transcript)
                    currentSimStepIndex = 1
                    _simulationStatus.value = _simulationStatus.value.copy(completedSteps = 1)
                }
            }
            return
        }

        // If auto-simulation is paused or running, stepping manually pauses auto-advance cleanly
        if (_simulationStatus.value.isAutoRunning && !isSimPaused) {
            pauseSimulation()
        }

        if (currentSimStepIndex < SimulatedCallScenario.steps.size) {
            val step = SimulatedCallScenario.steps[currentSimStepIndex]
            coroutineScope.launch {
                processTranscriptEvent(step.transcript)
                currentSimStepIndex++
                _simulationStatus.value = _simulationStatus.value.copy(
                    completedSteps = currentSimStepIndex,
                    isAutoRunning = false
                )
            }
        }
    }

    fun pauseSimulation() {
        isSimPaused = true
        _simulationStatus.value = _simulationStatus.value.copy(isPaused = true)
    }

    fun resumeSimulation() {
        isSimPaused = false
        _simulationStatus.value = _simulationStatus.value.copy(isPaused = false)
        if (simulationJob?.isActive != true && currentSimStepIndex < SimulatedCallScenario.steps.size) {
            _simulationStatus.value = _simulationStatus.value.copy(isAutoRunning = true)
            runAutomatedSimulation()
        }
    }

    fun resetSimulation() {
        stopSimulation()
        stopSpeechRecognition()
        currentSimStepIndex = 0
        isSimPaused = false
        _statusNotice.value = null
        _simulationStatus.value = SimulationStatus()
        coroutineScope.launch {
            stateStore.reduce(SessionEvent.ResetSession)
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        _simulationStatus.value = _simulationStatus.value.copy(isAutoRunning = false, isPaused = false)
    }

    /**
     * Start passive or active real call monitoring with actual caller ID from Telephony.
     */
    fun startRealCall(
        rawNumber: String,
        isContact: Boolean,
        contactName: String? = null
    ) {
        stopSimulation()
        stopSpeechRecognition()
        _statusNotice.value = null

        coroutineScope.launch {
            val sessionId = "real_" + System.currentTimeMillis()
            val formatted = callerIntelligenceEngine.formatDisplayNumber(rawNumber)
            val displayName = contactName ?: if (rawNumber.isNotBlank() && !rawNumber.contains("Unknown")) formatted else "Incoming Caller"

            val caller = CallerInfo(
                phoneNumber = rawNumber,
                displayName = displayName,
                contactStatus = if (isContact) ContactStatus.SAVED else ContactStatus.UNKNOWN,
                formattedNumber = formatted
            )

            stateStore.reduce(
                SessionEvent.CallStarted(
                    sessionId = sessionId,
                    mode = OperationMode.REAL_CALL_MONITOR,
                    callerInfo = caller
                )
            )

            val intelResult = callerIntelligenceEngine.analyze(
                rawNumber = rawNumber,
                isSavedContact = isContact,
                contactName = contactName
            )
            stateStore.reduce(SessionEvent.CallerIntelligenceEvaluated(intelResult))
        }
    }

    /**
     * Called when the incoming or outgoing call is connected / answered.
     */
    fun onCallConnected() {
        if (sessionState.value.operationMode == OperationMode.REAL_CALL_MONITOR) {
            coroutineScope.launch {
                val audioEnabled = settingsRepository?.isAudioInspectionEnabled?.first() ?: true
                if (audioEnabled) {
                    startSpeechRecognition()
                }
            }
        }
    }

    /**
     * Activates live speech recognition (microphone / speakerphone stream).
     */
    fun startSpeechRecognition() {
        if (isListeningToSpeech) return
        val engine = speechRecognitionEngine
        if (engine == null || !engine.isSupportedOnDevice) {
            _statusNotice.value = "Speech recognition service is unavailable on this device. Use manual text or preset phrases below."
            return
        }

        _statusNotice.value = null
        isListeningToSpeech = true

        coroutineScope.launch {
            stateStore.reduce(
                SessionEvent.AgentStatusChanged(isTranscribing = true)
            )
            engine.startListening(
                onTranscriptChunk = { transcript ->
                    processTranscriptEvent(transcript)
                },
                onError = { errorMsg ->
                    isListeningToSpeech = false
                    coroutineScope.launch {
                        stateStore.reduce(SessionEvent.AgentStatusChanged(isTranscribing = false))
                        _statusNotice.value = errorMsg
                    }
                }
            )
        }
    }

    /**
     * Stops live speech recognition safely.
     */
    fun stopSpeechRecognition() {
        if (!isListeningToSpeech) return
        isListeningToSpeech = false
        coroutineScope.launch {
            speechRecognitionEngine?.stopListening()
            stateStore.reduce(
                SessionEvent.AgentStatusChanged(isTranscribing = false)
            )
        }
    }

    /**
     * Start live microphone monitoring mode.
     */
    fun startMicrophoneSession() {
        stopSimulation()
        stopSpeechRecognition()
        _statusNotice.value = null

        coroutineScope.launch {
            val audioEnabled = settingsRepository?.isAudioInspectionEnabled?.first() ?: true
            if (!audioEnabled) {
                _statusNotice.value = "Speech-to-text inspection is disabled in Settings."
                return@launch
            }

            val sessionId = "mic_" + System.currentTimeMillis()
            val caller = CallerInfo(
                phoneNumber = "Mic Live Input",
                displayName = "Microphone Test Mode",
                contactStatus = ContactStatus.UNKNOWN,
                formattedNumber = "Direct Mic Stream"
            )

            stateStore.reduce(
                SessionEvent.CallStarted(
                    sessionId = sessionId,
                    mode = OperationMode.MICROPHONE_TEST,
                    callerInfo = caller
                )
            )

            startSpeechRecognition()
        }
    }

    /**
     * Injects a spoken or reported dialogue turn directly into the AI analysis pipeline.
     */
    fun injectTranscript(text: String, speaker: Speaker = Speaker.CALLER) {
        if (text.isBlank()) return
        _statusNotice.value = null
        coroutineScope.launch {
            if (sessionState.value.callState != CallState.ACTIVE) {
                stopSimulation()
                val sessionId = "active_" + System.currentTimeMillis()
                val caller = CallerInfo(
                    phoneNumber = "+91 98765 43210",
                    displayName = "Caller Speech Input",
                    contactStatus = ContactStatus.UNKNOWN,
                    formattedNumber = "+91 98765 43210"
                )
                stateStore.reduce(
                    SessionEvent.CallStarted(
                        sessionId = sessionId,
                        mode = OperationMode.REAL_CALL_MONITOR,
                        callerInfo = caller
                    )
                )
                val intelResult = callerIntelligenceEngine.analyze(
                    rawNumber = "+91 98765 43210",
                    isSavedContact = false,
                    contactName = null
                )
                stateStore.reduce(SessionEvent.CallerIntelligenceEvaluated(intelResult))
            }

            processTranscriptEvent(
                TranscriptEvent(
                    speaker = speaker,
                    text = text.trim(),
                    timestampMs = System.currentTimeMillis(),
                    isFinal = true
                )
            )
        }
    }

    /**
     * Ingests a new transcript chunk and executes the concurrent feedback loop.
     */
    suspend fun processTranscriptEvent(transcript: TranscriptEvent) {
        stateStore.reduce(SessionEvent.TranscriptChunkReceived(transcript))

        val current = sessionState.value
        val transcripts = current.transcriptEvents

        executeConcurrentFeedbackPipeline(transcripts)
    }

    /**
     * The Continuous Feedback Loop:
     * Scam Intelligence and Conversation Agent exchange observations asynchronously.
     */
    private suspend fun executeConcurrentFeedbackPipeline(transcripts: List<TranscriptEvent>) {
        val currentSnapshot = sessionState.value
        val sequenceNum = stateStore.nextSequenceNumber()

        stateStore.reduce(
            SessionEvent.AgentStatusChanged(
                isScamDetectorRunning = true,
                isConversationAgentRunning = true
            )
        )

        val scamDeferred = coroutineScope.async {
            scamDetectionEngine.evaluate(
                transcripts = transcripts,
                observation = currentSnapshot.conversationObservation
            )
        }

        val conversationDeferred = coroutineScope.async {
            conversationAgent.analyze(
                recentTranscripts = transcripts.takeLast(4),
                callerInfo = currentSnapshot.callerInfo,
                currentSignals = currentSnapshot.scamAssessment.detectedSignals,
                currentRiskLevel = currentSnapshot.riskAssessment.level,
                previousObservation = currentSnapshot.conversationObservation
            )
        }

        val scamResult = scamDeferred.await()
        val convObservation = conversationDeferred.await()

        val feedbackScamResult = scamDetectionEngine.evaluate(
            transcripts = transcripts,
            observation = convObservation
        )

        stateStore.reduce(
            SessionEvent.ConversationObservationProduced(
                observation = convObservation,
                sequenceNumber = sequenceNum
            )
        )

        stateStore.reduce(
            SessionEvent.ScamAssessmentUpdated(
                assessment = feedbackScamResult,
                sequenceNumber = sequenceNum
            )
        )

        val updatedRisk = sessionState.value.riskAssessment
        val threshold = settingsRepository?.sensitivityThreshold?.first() ?: 60
        if (updatedRisk.score >= threshold && updatedRisk.level != RiskLevel.LOW) {
            val shouldNotify = settingsRepository?.isNotificationsEnabled?.first() ?: true
            if (shouldNotify) {
                notificationManager?.showRiskAlert(
                    riskLevel = updatedRisk.level,
                    threatReason = updatedRisk.primaryThreat,
                    score = updatedRisk.score
                )
            }
        }
    }

    /**
     * Ends the current active session and commits to Room database if enabled.
     */
    suspend fun endCallSync() {
        stopSimulation()
        stopSpeechRecognition()

        val currentState = sessionState.value
        if (currentState.callState == CallState.IDLE || currentState.callState == CallState.DISCONNECTED) {
            return
        }

        stateStore.reduce(SessionEvent.CallEnded())
        val finalSession = sessionState.value

        val shouldRetain = settingsRepository?.isHistoryRetentionEnabled?.first() ?: true
        if (shouldRetain && historyRepository != null) {
            historyRepository.saveSession(finalSession)
        }
    }

    fun endCall() {
        coroutineScope.launch {
            endCallSync()
        }
    }

    /**
     * User intervention button ("Take Over" / "Dismiss").
     */
    fun userIntervene(action: String) {
        coroutineScope.launch {
            stateStore.reduce(SessionEvent.UserIntervened(action))
        }
    }
}
