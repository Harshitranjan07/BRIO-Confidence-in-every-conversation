package com.maya.callguardian

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.maya.callguardian.call.service.MayaCallGuardianService
import com.maya.callguardian.domain.models.ThemeMode
import com.maya.callguardian.ui.components.LiquidGlassBackdrop
import com.maya.callguardian.ui.navigation.BrioNavGraph
import com.maya.callguardian.ui.navigation.Screen
import com.maya.callguardian.ui.theme.BrioTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val targetRoute = MutableStateFlow<String?>(null)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Permissions updated
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MayaApplication

        requestPlatformPermissions()

        try {
            val serviceIntent = Intent(this, MayaCallGuardianService::class.java).apply {
                action = MayaCallGuardianService.ACTION_START
            }
            ContextCompat.startForegroundService(this, serviceIntent)
        } catch (e: Throwable) {
            // Service start deferred
        }

        val openScreen = intent?.getStringExtra("OPEN_SCREEN")
        val initialRoute = if (openScreen == "LIVE_CALL") Screen.LiveCall.route else Screen.Dashboard.route
        if (openScreen == "LIVE_CALL") {
            targetRoute.value = Screen.LiveCall.route
        }

        setContent {
            val themeMode by app.settingsRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)

            BrioTheme(themeMode = themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LiquidGlassBackdrop()
                    BrioNavGraph(
                        app = app,
                        currentThemeMode = themeMode,
                        initialRoute = initialRoute,
                        targetRoute = targetRoute
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val openScreen = intent.getStringExtra("OPEN_SCREEN")
        if (openScreen == "LIVE_CALL") {
            targetRoute.value = Screen.LiveCall.route
        }
    }

    private fun requestPlatformPermissions() {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.RECORD_AUDIO
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val ungranted = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (ungranted.isNotEmpty()) {
            permissionLauncher.launch(ungranted.toTypedArray())
        }
    }
}
