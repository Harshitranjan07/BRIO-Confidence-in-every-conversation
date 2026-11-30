package com.maya.callguardian.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.ai.model_registry.ModelRegistry
import com.maya.callguardian.data.preferences.SettingsRepository
import com.maya.callguardian.domain.models.ModelStatus
import com.maya.callguardian.domain.models.ThemeMode
import com.maya.callguardian.ui.components.LiquidGlassCard
import com.maya.callguardian.ui.components.LiquidGlassPill
import com.maya.callguardian.ui.components.MinimalSectionLabel
import com.maya.callguardian.ui.theme.LocalBrioPalette
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    modelRegistry: ModelRegistry,
    bottomInsetPadding: Dp = 90.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val localOnly by settingsRepository.isLocalOnlyProcessing.collectAsState(initial = true)
    val historyRetention by settingsRepository.isHistoryRetentionEnabled.collectAsState(initial = true)
    val notifications by settingsRepository.isNotificationsEnabled.collectAsState(initial = true)
    val audioInspection by settingsRepository.isAudioInspectionEnabled.collectAsState(initial = true)
    val sensitivityThreshold by settingsRepository.sensitivityThreshold.collectAsState(initial = 60)
    val themeMode by settingsRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)

    val models = remember { modelRegistry.getRegisteredModels() }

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
                text = "Settings",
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

        // Appearance / OLED Dark Mode Selector
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.purpleAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Liquid Glass Appearance", accent = palette.purpleAccent)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Dark mode renders in true OLED Black with translucent glass refraction.",
                fontSize = 12.sp,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = themeMode == mode
                    val pillAccent = when (mode) {
                        ThemeMode.SYSTEM -> palette.skyBlueAccent
                        ThemeMode.OLED_DARK -> palette.purpleAccent
                        ThemeMode.LIGHT -> palette.pinkAccent
                    }
                    LiquidGlassPill(
                        accent = pillAccent,
                        filled = selected,
                        onClick = {
                            coroutineScope.launch { settingsRepository.setThemeMode(mode) }
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = mode.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) pillAccent else palette.textSecondary
                        )
                    }
                }
            }
        }

        // Privacy & Sensitivity Controls Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.skyBlueAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Privacy & Protection", accent = palette.skyBlueAccent)
            Spacer(modifier = Modifier.height(12.dp))

            SettingToggleRow(
                title = "Strict Local-Only Processing",
                subtitle = "Keep all transcription and scam reasoning strictly on this device.",
                checked = localOnly,
                onCheckedChange = { coroutineScope.launch { settingsRepository.setLocalOnlyProcessing(it) } }
            )

            HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 12.dp))

            SettingToggleRow(
                title = "Retain Call Logs Locally",
                subtitle = "Save analyzed call risk scores and signals in local Room storage.",
                checked = historyRetention,
                onCheckedChange = { coroutineScope.launch { settingsRepository.setHistoryRetentionEnabled(it) } }
            )

            HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 12.dp))

            SettingToggleRow(
                title = "High-Priority Threat Alerts",
                subtitle = "Notify immediately when call risk crosses your threshold.",
                checked = notifications,
                onCheckedChange = { coroutineScope.launch { settingsRepository.setNotificationsEnabled(it) } }
            )

            HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 12.dp))

            SettingToggleRow(
                title = "Speech-To-Text Inspection",
                subtitle = "Enable live transcription when microphone listening starts.",
                checked = audioInspection,
                onCheckedChange = { coroutineScope.launch { settingsRepository.setAudioInspectionEnabled(it) } }
            )

            HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alert Threshold",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                LiquidGlassPill(
                    accent = palette.pinkAccent,
                    filled = true,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$sensitivityThreshold / 100",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.pinkAccent
                    )
                }
            }
            Slider(
                value = sensitivityThreshold.toFloat(),
                onValueChange = { value ->
                    coroutineScope.launch {
                        settingsRepository.setSensitivityThreshold((value / 5f).roundToInt() * 5)
                    }
                },
                valueRange = 30f..85f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.pinkAccent,
                    activeTrackColor = palette.purpleAccent,
                    inactiveTrackColor = palette.divider
                )
            )
            Text(
                text = "Notifications trigger when risk score reaches $sensitivityThreshold or higher.",
                fontSize = 11.sp,
                color = palette.textTertiary
            )
        }

        // AI Model Registry Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.oliveAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "AI Engine Registry", accent = palette.oliveAccent)
            Spacer(modifier = Modifier.height(10.dp))

            models.forEachIndexed { idx, model ->
                val statusColor = when (model.status) {
                    ModelStatus.ACTIVE -> palette.oliveAccent
                    ModelStatus.FALLBACK_ACTIVE -> palette.skyBlueAccent
                    else -> palette.pinkAccent
                }

                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = model.displayName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        LiquidGlassPill(
                            accent = statusColor,
                            filled = true,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = model.status.name.replace("_", " "),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${model.taskType} • ${model.runtime}",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                    Text(
                        text = model.fallbackStrategy,
                        fontSize = 11.sp,
                        color = palette.skyBlueAccent
                    )
                }

                if (idx < models.lastIndex) {
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }

        // Privacy & Compliance Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            elevated = true,
            accentTint = palette.oliveAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Security Guarantee", accent = palette.oliveAccent)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "BRIO complies strictly with Android platform privacy rules. It never captures cellular call audio silently, never uploads raw audio to external servers by default, and never lets AI models override deterministic credential shields.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = palette.textSecondary
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalBrioPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.skyBlueAccent,
                checkedTrackColor = palette.purpleAccent.copy(alpha = 0.65f),
                uncheckedThumbColor = palette.textTertiary,
                uncheckedTrackColor = palette.inputSurface
            )
        )
    }
}
