package com.maya.callguardian.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.maya.callguardian.data.database.CallHistoryEntity
import com.maya.callguardian.data.repositories.CallHistoryRepository
import com.maya.callguardian.domain.models.RiskLevel
import com.maya.callguardian.ui.components.BrioLogoMark
import com.maya.callguardian.ui.components.LiquidGlassButton
import com.maya.callguardian.ui.components.LiquidGlassCard
import com.maya.callguardian.ui.components.LiquidGlassPill
import com.maya.callguardian.ui.theme.LocalBrioPalette
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CallHistoryScreen(
    historyRepository: CallHistoryRepository,
    bottomInsetPadding: Dp = 90.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val sessions by historyRepository.allSessions.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var showClearConfirm by remember { mutableStateOf(false) }
    var selectedSession by remember { mutableStateOf<CallHistoryEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Call Logs",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = "${sessions.size} ${if (sessions.size == 1) "session" else "sessions"} stored locally",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }

            if (sessions.isNotEmpty()) {
                LiquidGlassPill(
                    accent = palette.pinkAccent,
                    onClick = { showClearConfirm = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear All History",
                        tint = palette.pinkAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Clear",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.pinkAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomInsetPadding),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    accentTint = palette.oliveAccent,
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BrioLogoMark(size = 52.dp, animated = false)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No Call Logs Yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Completed simulations, live mic tests, and protected calls will appear here.",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = bottomInsetPadding + 16.dp)
            ) {
                items(sessions, key = { it.sessionId }) { session ->
                    HistoryItemCard(
                        session = session,
                        onClick = { selectedSession = session },
                        onDeleteClick = {
                            coroutineScope.launch {
                                historyRepository.deleteSession(session.sessionId)
                            }
                        }
                    )
                }
            }
        }
    }

    selectedSession?.let { session ->
        SessionDetailModal(
            session = session,
            onDismiss = { selectedSession = null },
            onDelete = {
                coroutineScope.launch {
                    historyRepository.deleteSession(session.sessionId)
                    selectedSession = null
                }
            }
        )
    }

    if (showClearConfirm) {
        Dialog(onDismissRequest = { showClearConfirm = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevated = true,
                accentTint = palette.riskCritical,
                borderAccent = palette.riskCritical,
                contentPadding = PaddingValues(20.dp)
            ) {
                Text(
                    text = "Clear All Call History?",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This permanently deletes all saved session scores and evidence summaries from this device.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassButton(
                        text = "Cancel",
                        onClick = { showClearConfirm = false },
                        accent = palette.skyBlueAccent,
                        secondaryAccent = palette.purpleAccent,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Clear All",
                        onClick = {
                            coroutineScope.launch {
                                historyRepository.clearHistory()
                                showClearConfirm = false
                            }
                        },
                        accent = palette.riskCritical,
                        secondaryAccent = palette.pinkAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    session: CallHistoryEntity,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val palette = LocalBrioPalette.current
    val level = try {
        RiskLevel.valueOf(session.finalRiskLevel)
    } catch (_: Exception) {
        RiskLevel.LOW
    }

    val badgeColor = when (level) {
        RiskLevel.LOW -> palette.oliveAccent
        RiskLevel.MEDIUM -> palette.riskMedium
        RiskLevel.HIGH -> palette.riskHigh
        RiskLevel.CRITICAL -> palette.riskCritical
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val dateStr = remember(session.startTimeMs) { dateFormat.format(Date(session.startTimeMs)) }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        accentTint = badgeColor,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassPill(
                        accent = badgeColor,
                        filled = true,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${session.finalRiskScore}/100",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = session.callerName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${session.scamCategory} • ${session.durationSeconds}s",
                    fontSize = 12.sp,
                    color = palette.skyBlueAccent
                )

                Text(
                    text = "$dateStr • ${session.operationMode.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }}",
                    fontSize = 11.sp,
                    color = palette.textTertiary
                )
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete Record",
                    tint = palette.textTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SessionDetailModal(
    session: CallHistoryEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalBrioPalette.current
    val signals = remember(session.detectedSignalsJson) {
        session.detectedSignalsJson.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            elevated = true,
            accentTint = palette.purpleAccent,
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = session.callerName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Text(
                text = session.phoneNumber.ifBlank { "Unlisted number" },
                fontSize = 12.sp,
                color = palette.skyBlueAccent
            )

            Spacer(modifier = Modifier.height(12.dp))

            DetailRow("Category", session.scamCategory)
            DetailRow("Risk Score", "${session.finalRiskScore} / 100 (${session.finalRiskLevel})")
            DetailRow("Evidence Items", "${session.evidenceCount}")
            DetailRow("Duration", "${session.durationSeconds}s")
            DetailRow("Primary Assessment", session.primaryExplanation)

            if (signals.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Triggered Signals",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    signals.forEach { sig ->
                        LiquidGlassPill(
                            accent = palette.pinkAccent,
                            filled = true,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = sig.replace("_", " "),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.pinkAccent
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassButton(
                    text = "Delete",
                    onClick = onDelete,
                    accent = palette.riskCritical,
                    secondaryAccent = palette.pinkAccent,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Close",
                    onClick = onDismiss,
                    accent = palette.purpleAccent,
                    secondaryAccent = palette.skyBlueAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val palette = LocalBrioPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = palette.textSecondary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}
