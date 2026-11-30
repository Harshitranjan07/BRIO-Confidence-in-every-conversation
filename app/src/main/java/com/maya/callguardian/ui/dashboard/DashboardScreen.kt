package com.maya.callguardian.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.domain.models.CallState
import com.maya.callguardian.domain.models.ThemeMode
import com.maya.callguardian.runtime.session_manager.SessionManager
import com.maya.callguardian.ui.components.*
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun DashboardScreen(
    sessionManager: SessionManager,
    currentThemeMode: ThemeMode,
    onCycleTheme: () -> Unit,
    onNavigateToLiveCall: () -> Unit,
    onNavigateToThreatDetails: () -> Unit,
    onNavigateToCapabilities: () -> Unit,
    bottomInsetPadding: Dp = 90.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val state by sessionManager.sessionState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .padding(bottom = bottomInsetPadding + 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                BrioLogoMark(size = 42.dp, animated = false)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "BRIO",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Confidence in every conversation",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val themeIcon = when (currentThemeMode) {
                    ThemeMode.SYSTEM -> Icons.Rounded.AutoAwesome
                    ThemeMode.OLED_DARK -> Icons.Rounded.DarkMode
                    ThemeMode.LIGHT -> Icons.Rounded.LightMode
                }
                LiquidGlassPill(
                    accent = palette.purpleAccent,
                    onClick = onCycleTheme,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = themeIcon,
                        contentDescription = "Theme: ${currentThemeMode.label}",
                        tint = palette.purpleAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }

                LiquidGlassPill(
                    accent = palette.oliveAccent,
                    filled = true,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.oliveAccent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = palette.oliveAccent
                    )
                }
            }
        }

        // Security Status Banner
        SecurityBanner(
            policy = state.securityPolicy,
            onTakeOverClick = if (state.callState == CallState.ACTIVE) {
                { onNavigateToLiveCall() }
            } else null
        )

        // Hero Confidence & Risk Glass Card
        val isLive = state.callState == CallState.ACTIVE || state.callState == CallState.RINGING
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            elevated = true,
            accentTint = if (isLive) palette.skyBlueAccent else palette.purpleAccent,
            contentPadding = PaddingValues(18.dp),
            onClick = onNavigateToLiveCall
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill(
                    accent = if (isLive) palette.skyBlueAccent else palette.oliveAccent,
                    filled = isLive,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (state.callState) {
                            CallState.RINGING -> "Incoming Call"
                            CallState.ACTIVE -> "Live Guard Active"
                            else -> "Standby Monitor"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLive) palette.skyBlueAccent else palette.textSecondary
                    )
                }

                Text(
                    text = state.operationMode.name.replace("_", " ").lowercase()
                        .replaceFirstChar { it.uppercase() },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.purpleAccent
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                RiskMeter(
                    score = state.riskAssessment.score,
                    level = state.riskAssessment.level,
                    size = 166
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.riskAssessment.primaryThreat,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )

                if (isLive) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${state.callerInfo.displayName} • ${state.callerInfo.formattedNumber.ifBlank { state.callerInfo.phoneNumber }}",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LiquidGlassButton(
                        text = "Open Live Guard",
                        onClick = onNavigateToLiveCall,
                        accent = palette.purpleAccent,
                        secondaryAccent = palette.skyBlueAccent,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PhoneInTalk,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap to open live speech & call protection",
                        fontSize = 12.sp,
                        color = palette.textTertiary
                    )
                }
            }
        }

        MinimalSectionLabel(text = "Quick Actions")

        // Minimal 2x2 Accent-Harmonized Action Tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MinimalGlassActionTile(
                title = "Simulate Call",
                subtitle = "Auto demo flow",
                icon = Icons.Rounded.PlayArrow,
                accentColor = palette.skyBlueAccent,
                modifier = Modifier.weight(1f),
                onClick = {
                    sessionManager.startSimulation(autoAdvance = true)
                    onNavigateToLiveCall()
                }
            )
            MinimalGlassActionTile(
                title = "Step Demo",
                subtitle = "Manual stages",
                icon = Icons.Rounded.SkipNext,
                accentColor = palette.purpleAccent,
                modifier = Modifier.weight(1f),
                onClick = {
                    sessionManager.stepSimulation()
                    onNavigateToLiveCall()
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MinimalGlassActionTile(
                title = "Threat Intel",
                subtitle = "Signals & proof",
                icon = Icons.Rounded.Shield,
                accentColor = palette.pinkAccent,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToThreatDetails
            )
            MinimalGlassActionTile(
                title = "Diagnostics",
                subtitle = "Device & audio",
                icon = Icons.Rounded.VerifiedUser,
                accentColor = palette.oliveAccent,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToCapabilities
            )
        }
    }
}

@Composable
private fun MinimalGlassActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current

    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        accentTint = accentColor,
        contentPadding = PaddingValues(15.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = palette.textSecondary
        )
    }
}
