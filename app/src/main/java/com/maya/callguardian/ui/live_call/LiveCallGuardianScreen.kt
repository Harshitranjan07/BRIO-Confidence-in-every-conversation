package com.maya.callguardian.ui.live_call

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.maya.callguardian.domain.models.CallState
import com.maya.callguardian.domain.models.OperationMode
import com.maya.callguardian.domain.models.SignalType
import com.maya.callguardian.runtime.session_manager.SessionManager
import com.maya.callguardian.ui.components.*
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun LiveCallGuardianScreen(
    sessionManager: SessionManager,
    onNavigateToThreatDetails: () -> Unit,
    bottomInsetPadding: Dp = 90.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val context = LocalContext.current
    val state by sessionManager.sessionState.collectAsState()
    val simStatus by sessionManager.simulationStatus.collectAsState()
    val statusNotice by sessionManager.statusNotice.collectAsState()
    val scrollState = rememberScrollState()
    var manualInput by remember { mutableStateOf("") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sessionManager.startMicrophoneSession()
        }
    }

    val isCallActive = state.callState == CallState.ACTIVE || state.callState == CallState.RINGING

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .padding(bottom = bottomInsetPadding + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Screen Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Live Guard",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = "BRIO - Confidence in every conversation",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }

            LiquidGlassPill(
                accent = palette.purpleAccent,
                filled = true,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = when (state.operationMode) {
                        OperationMode.SIMULATED_DEMO -> "Simulated"
                        OperationMode.MICROPHONE_TEST -> "Live Mic"
                        OperationMode.REAL_CALL_MONITOR -> "Call Monitor"
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.purpleAccent
                )
            }
        }

        // Caller Details Glass Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.skyBlueAccent,
            contentPadding = PaddingValues(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.callerInfo.displayName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.callerInfo.formattedNumber.ifBlank {
                            state.callerInfo.phoneNumber.ifBlank { "No Caller ID" }
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.skyBlueAccent
                    )
                }

                if (state.operationMode == OperationMode.SIMULATED_DEMO && isCallActive) {
                    LiquidGlassPill(
                        accent = palette.oliveAccent,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Step ${simStatus.completedSteps}/${simStatus.totalSteps}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.oliveAccent
                        )
                    }
                }
            }

            if (state.callerIntelligence.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.callerIntelligence.notes,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = palette.textSecondary
                )
            }

            if (state.operationMode == OperationMode.REAL_CALL_MONITOR) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.skyBlueAccent.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Speakerphone",
                        tint = palette.skyBlueAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enable Speakerphone so BRIO can transcribe and evaluate live audio.",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = palette.textPrimary
                    )
                }
            }
        }

        // Concurrent AI Agent Pulse Indicator
        Liquid3DReveal(
            visible = state.agentExecutionState.isScamDetectorRunning || state.agentExecutionState.isConversationAgentRunning
        ) {
            LiquidGlassPill(
                accent = palette.skyBlueAccent,
                filled = true,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(13.dp),
                    strokeWidth = 2.dp,
                    color = palette.skyBlueAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI agents analyzing live speech & caller intent...",
                    fontSize = 11.sp,
                    color = palette.textPrimary
                )
            }
        }

        // Speech Recognition or Operational Notice
        Liquid3DReveal(visible = statusNotice != null) {
            statusNotice?.let { notice ->
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    accentTint = palette.riskMedium,
                    borderAccent = palette.riskMedium,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notice,
                            fontSize = 12.sp,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = palette.textSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { sessionManager.clearStatusNotice() }
                        )
                    }
                }
            }
        }

        // Compact Live Risk Gauge Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            elevated = true,
            accentTint = palette.purpleAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RiskMeter(
                    score = state.riskAssessment.score,
                    level = state.riskAssessment.level,
                    size = 154
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.riskAssessment.primaryThreat,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Confidence ${(state.riskAssessment.confidence * 100).toInt()}% • ${state.scamAssessment.detectedSignals.size} signals",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }
        }

        // Policy Shield Banner
        SecurityBanner(
            policy = state.securityPolicy,
            onTakeOverClick = { sessionManager.userIntervene("USER_TOOK_OVER") }
        )

        // Takeover Active Protective Script Card (when user clicks "Take Over")
        Liquid3DReveal(visible = state.isUserIntervened) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                elevated = true,
                accentTint = palette.pinkAccent,
                borderAccent = palette.pinkAccent,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BRIO Takeover Active",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.pinkAccent
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss takeover",
                        tint = palette.textSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { sessionManager.userIntervene("DISMISS_TAKEOVER") }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Safe response script:",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "“${state.conversationObservation.conversationalResponse ?: "I am protected by BRIO. I will not share any OTP, PIN, or banking details and will verify directly through official channels."}”",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary
                )
                if (isCallActive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LiquidGlassButton(
                        text = "End Call Safely",
                        onClick = { sessionManager.endCall() },
                        accent = palette.riskCritical,
                        secondaryAccent = palette.pinkAccent,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Detected Signals Strip
        if (state.scamAssessment.detectedSignals.isNotEmpty()) {
            MinimalSectionLabel(text = "Detected Signals", accent = palette.pinkAccent)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.scamAssessment.detectedSignals) { signal ->
                    val isSevere = signal == SignalType.OTP_REQUEST ||
                            signal == SignalType.DIGITAL_ARREST_THREAT ||
                            signal == SignalType.UPI_PIN_REQUEST
                    val chipAccent = if (isSevere) palette.riskCritical else palette.purpleAccent
                    LiquidGlassPill(
                        accent = chipAccent,
                        filled = true,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = signal.name.replace("_", " "),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = chipAccent
                        )
                    }
                }
            }
        }

        // Live Speech Transcript
        MinimalSectionLabel(text = "Speech Transcript", accent = palette.skyBlueAccent)
        TranscriptStream(transcripts = state.transcriptEvents)

        // Session Controls Dock Card (kept right below transcript for instant reach)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = if (state.operationMode == OperationMode.REAL_CALL_MONITOR) "Call Controls" else "Simulation Controls",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.operationMode == OperationMode.REAL_CALL_MONITOR) {
                    LiquidGlassButton(
                        text = "Listen",
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                sessionManager.startSpeechRecognition()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        accent = palette.skyBlueAccent,
                        secondaryAccent = palette.purpleAccent,
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                    LiquidGlassButton(
                        text = "End Call",
                        onClick = { sessionManager.endCall() },
                        enabled = isCallActive,
                        accent = palette.riskCritical,
                        secondaryAccent = palette.pinkAccent,
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.CallEnd, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                } else {
                    if (simStatus.isAutoRunning && !simStatus.isCompleted) {
                        LiquidGlassButton(
                            text = if (simStatus.isPaused) "Resume" else "Pause",
                            onClick = {
                                if (simStatus.isPaused) sessionManager.resumeSimulation()
                                else sessionManager.pauseSimulation()
                            },
                            accent = palette.oliveAccent,
                            secondaryAccent = palette.skyBlueAccent,
                            modifier = Modifier.weight(1f),
                            leadingIcon = {
                                Icon(
                                    imageVector = if (simStatus.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    } else {
                        LiquidGlassButton(
                            text = if (simStatus.isCompleted && isCallActive) "Restart" else "Next Step",
                            onClick = {
                                if (simStatus.isCompleted && isCallActive) {
                                    sessionManager.startSimulation(autoAdvance = false)
                                } else {
                                    sessionManager.stepSimulation()
                                }
                            },
                            accent = palette.skyBlueAccent,
                            secondaryAccent = palette.oliveAccent,
                            modifier = Modifier.weight(1f),
                            leadingIcon = {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }

                    LiquidGlassButton(
                        text = "Auto",
                        onClick = { sessionManager.startSimulation(autoAdvance = true) },
                        accent = palette.purpleAccent,
                        secondaryAccent = palette.pinkAccent,
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )

                    LiquidGlassButton(
                        text = "End",
                        onClick = { sessionManager.endCall() },
                        enabled = isCallActive,
                        accent = palette.riskCritical,
                        secondaryAccent = palette.pinkAccent,
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.CallEnd, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }
        }

        // Interactive Test Speech & Live Mic Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.oliveAccent,
            contentPadding = PaddingValues(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Test Speech & Live Mic",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Instant AI check",
                    fontSize = 11.sp,
                    color = palette.oliveAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = manualInput,
                    onValueChange = { manualInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Enter caller phrase (e.g. share OTP)...",
                            fontSize = 12.sp,
                            color = palette.textTertiary
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.skyBlueAccent,
                        unfocusedBorderColor = palette.divider,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedContainerColor = palette.inputSurface,
                        unfocusedContainerColor = palette.inputSurface
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                LiquidGlassButton(
                    text = "Check",
                    onClick = {
                        if (manualInput.isNotBlank()) {
                            sessionManager.injectTranscript(manualInput)
                            manualInput = ""
                        }
                    },
                    accent = palette.purpleAccent,
                    secondaryAccent = palette.skyBlueAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Microphone Toggle with Permission Guard
            val isMicActive = state.agentExecutionState.isTranscribing
            LiquidGlassButton(
                text = if (isMicActive) "Listening Live — Tap to Stop" else "Start Live Mic Listening",
                onClick = {
                    if (isMicActive) {
                        sessionManager.stopSpeechRecognition()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            sessionManager.startMicrophoneSession()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                accent = if (isMicActive) palette.riskCritical else palette.skyBlueAccent,
                secondaryAccent = if (isMicActive) palette.pinkAccent else palette.oliveAccent,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = if (isMicActive) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = "Microphone",
                        modifier = Modifier.size(17.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Clean Single-Row Scrollable Quick Scam Triggers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickPhraseChip(
                    label = "OTP Request",
                    accent = palette.pinkAccent,
                    onClick = {
                        sessionManager.injectTranscript("Sir, please share your 6-digit OTP and bank account details immediately.")
                    }
                )
                QuickPhraseChip(
                    label = "Account Block",
                    accent = palette.riskHigh,
                    onClick = {
                        sessionManager.injectTranscript("Your bank account will be blocked within 15 minutes unless KYC is updated.")
                    }
                )
                QuickPhraseChip(
                    label = "Digital Arrest",
                    accent = palette.purpleAccent,
                    onClick = {
                        sessionManager.injectTranscript("This is CBI Cyber Cell. You are placed under digital arrest for illegal money laundering.")
                    }
                )
                QuickPhraseChip(
                    label = "Remote App",
                    accent = palette.skyBlueAccent,
                    onClick = {
                        sessionManager.injectTranscript("Install AnyDesk QuickSupport app on your mobile right now.")
                    }
                )
            }
        }

        // Inspect Threat Details Pill
        LiquidGlassPill(
            accent = palette.skyBlueAccent,
            onClick = onNavigateToThreatDetails,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = palette.skyBlueAccent,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Inspect Detailed Evidence & Analysis",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
private fun QuickPhraseChip(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    LiquidGlassPill(
        accent = accent,
        filled = true,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
    }
}
