package com.maya.callguardian.ui.capability

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.call.integration.CapabilityDetector
import com.maya.callguardian.ui.components.LiquidGlassButton
import com.maya.callguardian.ui.components.LiquidGlassCard
import com.maya.callguardian.ui.components.LiquidGlassPill
import com.maya.callguardian.ui.components.MinimalSectionLabel
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun CapabilityScreen(
    capabilityDetector: CapabilityDetector,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    var report by remember { mutableStateOf(capabilityDetector.detectCapabilities()) }
    val scrollState = rememberScrollState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        report = capabilityDetector.detectCapabilities()
    }

    val missingPermissions = remember(report) {
        buildList {
            if (!report.phoneStatePermissionGranted) add(Manifest.permission.READ_PHONE_STATE)
            if (!report.callLogPermissionGranted) add(Manifest.permission.READ_CALL_LOG)
            if (!report.contactsPermissionGranted) add(Manifest.permission.READ_CONTACTS)
            if (!report.audioRecordPermissionGranted) add(Manifest.permission.RECORD_AUDIO)
            if (!report.notificationPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassPill(
                accent = palette.skyBlueAccent,
                onClick = onBack,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Back",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Diagnostics",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Hardware audit & OS boundaries",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }
        }

        // Platform Audio Limitation Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.riskMedium,
            borderAccent = palette.riskMedium.copy(alpha = 0.65f),
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Cellular Audio Boundary", accent = palette.riskMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = report.cellularAudioCaptureLimitationReason,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BRIO provides a full-fidelity Simulated Call Mode and a Live Microphone Mode to inspect speech safely within Android rules.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = palette.skyBlueAccent
            )
        }

        // Hardware & Permissions Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            accentTint = palette.purpleAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Hardware & Permissions", accent = palette.purpleAccent)
            Spacer(modifier = Modifier.height(10.dp))

            CapabilityRow("Android OS", "${report.androidVersion} (API ${report.apiLevel})", true)
            CapabilityRow("Telephony", if (report.hasTelephonyHardware) "Available" else "Emulator / Tablet", report.hasTelephonyHardware)
            CapabilityRow("Phone State", if (report.phoneStatePermissionGranted) "Granted" else "Needs Access", report.phoneStatePermissionGranted)
            CapabilityRow("Caller ID & Logs", if (report.callLogPermissionGranted) "Granted" else "Needs Access", report.callLogPermissionGranted)
            CapabilityRow("Saved Contacts", if (report.contactsPermissionGranted) "Granted" else "Needs Access", report.contactsPermissionGranted)
            CapabilityRow("Live Microphone", if (report.audioRecordPermissionGranted) "Granted" else "Needs Access", report.audioRecordPermissionGranted)
            CapabilityRow("Notifications", if (report.notificationPermissionGranted) "Granted" else "Needs Access", report.notificationPermissionGranted)
            CapabilityRow("Speech Recognizer", if (report.speechRecognitionAvailable) "Active" else "Unavailable", report.speechRecognitionAvailable)

            if (missingPermissions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                LiquidGlassButton(
                    text = "Grant Missing Permissions (${missingPermissions.size})",
                    onClick = { permissionLauncher.launch(missingPermissions.toTypedArray()) },
                    accent = palette.purpleAccent,
                    secondaryAccent = palette.skyBlueAccent,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Feature Capability Matrix Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            elevated = true,
            accentTint = palette.oliveAccent,
            contentPadding = PaddingValues(16.dp)
        ) {
            MinimalSectionLabel(text = "Feature Matrix", accent = palette.oliveAccent)
            Spacer(modifier = Modifier.height(10.dp))

            MatrixItem("Deterministic Risk Engine (0–100)", "On-device scoring", true)
            MatrixItem("Rule-Based Scam Detector (EN/HI)", "On-device heuristics", true)
            MatrixItem("Immutable Security Policy Shield", "Zero credential override", true)
            MatrixItem("Simulated Call Demo", "Interactive progression", true)
            MatrixItem("Room Logs & Deletion Controls", "Local encrypted storage", true)
            MatrixItem("Concurrent Agent Feedback Loop", "Coroutines & StateFlow", true)
            MatrixItem("Gemma Conversation Agent", "Fallback semantic analyzer", true)
            MatrixItem("Voice Clone / Deepfake Check", "Awaiting certified model", false)
        }
    }
}

@Composable
private fun CapabilityRow(title: String, status: String, isOk: Boolean) {
    val palette = LocalBrioPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 12.sp, color = palette.textPrimary)
        LiquidGlassPill(
            accent = if (isOk) palette.oliveAccent else palette.riskMedium,
            filled = true,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = status,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isOk) palette.oliveAccent else palette.riskMedium
            )
        }
    }
}

@Composable
private fun MatrixItem(title: String, status: String, isImplemented: Boolean) {
    val palette = LocalBrioPalette.current
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isImplemented) "READY" else "RESTRICTED",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isImplemented) palette.oliveAccent else palette.pinkAccent
            )
        }
        Text(text = status, fontSize = 11.sp, color = palette.textSecondary)
    }
}
