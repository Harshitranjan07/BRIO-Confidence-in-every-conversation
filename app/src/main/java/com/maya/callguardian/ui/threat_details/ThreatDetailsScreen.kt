package com.maya.callguardian.ui.threat_details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.domain.models.RiskLevel
import com.maya.callguardian.runtime.session_manager.SessionManager
import com.maya.callguardian.ui.components.EvidenceCard
import com.maya.callguardian.ui.components.LiquidGlassCard
import com.maya.callguardian.ui.components.LiquidGlassPill
import com.maya.callguardian.ui.components.MinimalSectionLabel
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun ThreatDetailsScreen(
    sessionManager: SessionManager,
    bottomInsetPadding: Dp = 90.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val state by sessionManager.sessionState.collectAsState()
    val scrollState = rememberScrollState()

    val badgeColor = when (state.riskAssessment.level) {
        RiskLevel.LOW -> palette.oliveAccent
        RiskLevel.MEDIUM -> palette.riskMedium
        RiskLevel.HIGH -> palette.riskHigh
        RiskLevel.CRITICAL -> palette.riskCritical
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .padding(bottom = bottomInsetPadding + 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = "Threat Analysis",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Text(
                text = "Live evidence & semantic agent reasoning",
                fontSize = 11.sp,
                color = palette.textSecondary
            )
        }

        // Top Risk Summary Glass Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            elevated = true,
            accentTint = badgeColor,
            borderAccent = if (state.riskAssessment.level == RiskLevel.LOW) null else badgeColor,
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Risk Assessment",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )

                LiquidGlassPill(
                    accent = badgeColor,
                    filled = true,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${state.riskAssessment.score} / 100 • ${state.riskAssessment.level.label}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = state.scamAssessment.category.displayName,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = state.scamAssessment.explanation,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = palette.textSecondary
            )
        }

        // Semantic Conversation Agent Findings
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.purpleAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Semantic Agent Findings", accent = palette.purpleAccent)
            Spacer(modifier = Modifier.height(10.dp))

            ObservationRow("Caller Intent", state.conversationObservation.callerIntent)
            ObservationRow("Claimed Entity", state.conversationObservation.claimedOrganization.ifBlank { "None detected" })
            ObservationRow("Urgency Level", state.conversationObservation.urgencyLevel)
            ObservationRow("Requested Action", state.conversationObservation.requestedAction)
            ObservationRow(
                "Coercive Pressure",
                if (state.conversationObservation.pressureBehavior) "Detected" else "None"
            )

            if (state.conversationObservation.userFacingWarning.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.riskCritical.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .padding(11.dp)
                ) {
                    Text(
                        text = state.conversationObservation.userFacingWarning,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.riskCritical
                    )
                }
            }
        }

        // Factor Contributions
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.skyBlueAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Contributing Factors", accent = palette.skyBlueAccent)
            Spacer(modifier = Modifier.height(10.dp))

            if (state.riskAssessment.significantExplanations.isEmpty()) {
                Text(
                    text = "No contributing threat factors identified yet.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            } else {
                state.riskAssessment.significantExplanations.forEach { exp ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(palette.skyBlueAccent)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = exp,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        // Evidence Log
        MinimalSectionLabel(
            text = "Evidence Log (${state.scamAssessment.evidenceList.size})",
            accent = palette.pinkAccent
        )

        if (state.scamAssessment.evidenceList.isEmpty()) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "No concrete evidence items collected yet.",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.scamAssessment.evidenceList.forEach { ev ->
                    EvidenceCard(evidence = ev)
                }
            }
        }

        // Safe Next Steps
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            elevated = true,
            accentTint = palette.oliveAccent,
            borderAccent = palette.oliveAccent.copy(alpha = 0.65f),
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Safe Next Steps", accent = palette.oliveAccent)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.conversationObservation.recommendedNextStep,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "If unsure, disconnect the call and verify using the official customer support number printed on your physical card or bank app.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = palette.textSecondary
            )
        }
    }
}

@Composable
private fun ObservationRow(label: String, value: String) {
    val palette = LocalBrioPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = palette.textSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}
