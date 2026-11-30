package com.maya.callguardian.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.maya.callguardian.MayaApplication
import com.maya.callguardian.domain.models.ThemeMode
import com.maya.callguardian.ui.capability.CapabilityScreen
import com.maya.callguardian.ui.dashboard.DashboardScreen
import com.maya.callguardian.ui.history.CallHistoryScreen
import com.maya.callguardian.ui.live_call.LiveCallGuardianScreen
import com.maya.callguardian.ui.settings.SettingsScreen
import com.maya.callguardian.ui.threat_details.ThreatDetailsScreen
import com.maya.callguardian.ui.theme.LocalBrioPalette
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String, val icon: ImageVector, val order: Int) {
    object Dashboard : Screen("dashboard", "Home", Icons.Rounded.SpaceDashboard, 0)
    object LiveCall : Screen("live_call", "Guard", Icons.Rounded.PhoneInTalk, 1)
    object ThreatDetails : Screen("threat_details", "Threats", Icons.Rounded.Shield, 2)
    object History : Screen("history", "Logs", Icons.Rounded.History, 3)
    object Settings : Screen("settings", "Settings", Icons.Rounded.Tune, 4)
    object Capabilities : Screen("capabilities", "Diagnostics", Icons.Rounded.VerifiedUser, 5)
}

@Composable
fun BrioNavGraph(
    app: MayaApplication,
    currentThemeMode: ThemeMode,
    initialRoute: String = Screen.Dashboard.route,
    targetRoute: StateFlow<String?>? = null,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val coroutineScope = rememberCoroutineScope()

    targetRoute?.let { flow ->
        val routeToOpen by flow.collectAsState()
        LaunchedEffect(routeToOpen) {
            routeToOpen?.let { dest ->
                navController.navigate(dest) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                }
            }
        }
    }

    val bottomNavItems = remember {
        listOf(
            Screen.Dashboard,
            Screen.LiveCall,
            Screen.ThreatDetails,
            Screen.History,
            Screen.Settings
        )
    }

    val routeOrder = remember {
        mapOf(
            Screen.Dashboard.route to 0,
            Screen.LiveCall.route to 1,
            Screen.ThreatDetails.route to 2,
            Screen.History.route to 3,
            Screen.Settings.route to 4,
            Screen.Capabilities.route to 5
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomDock = currentRoute != Screen.Capabilities.route

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomDock) {
                LiquidFloatingDock(
                    items = bottomNavItems,
                    currentRoute = currentRoute,
                    onSelect = ::navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = initialRoute,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                val fromOrder = routeOrder[initialState.destination.route] ?: 0
                val toOrder = routeOrder[targetState.destination.route] ?: 0
                val forward = toOrder >= fromOrder
                fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                            initialOffsetX = { fullWidth -> if (forward) fullWidth / 14 else -fullWidth / 14 }
                        ) +
                        scaleIn(
                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                            initialScale = 0.98f
                        )
            },
            exitTransition = {
                fadeOut(tween(120, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                            initialOffsetX = { -it / 14 }
                        ) +
                        scaleIn(
                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                            initialScale = 0.98f
                        )
            },
            popExitTransition = {
                fadeOut(tween(120, easing = FastOutSlowInEasing))
            }
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    sessionManager = app.sessionManager,
                    currentThemeMode = currentThemeMode,
                    onCycleTheme = {
                        val next = when (currentThemeMode) {
                            ThemeMode.SYSTEM -> ThemeMode.OLED_DARK
                            ThemeMode.OLED_DARK -> ThemeMode.LIGHT
                            ThemeMode.LIGHT -> ThemeMode.SYSTEM
                        }
                        coroutineScope.launch { app.settingsRepository.setThemeMode(next) }
                    },
                    onNavigateToLiveCall = { navigateToTab(Screen.LiveCall.route) },
                    onNavigateToThreatDetails = { navigateToTab(Screen.ThreatDetails.route) },
                    onNavigateToCapabilities = { navController.navigate(Screen.Capabilities.route) },
                    bottomInsetPadding = innerPadding.calculateBottomPadding()
                )
            }

            composable(Screen.LiveCall.route) {
                LiveCallGuardianScreen(
                    sessionManager = app.sessionManager,
                    onNavigateToThreatDetails = { navigateToTab(Screen.ThreatDetails.route) },
                    bottomInsetPadding = innerPadding.calculateBottomPadding()
                )
            }

            composable(Screen.ThreatDetails.route) {
                ThreatDetailsScreen(
                    sessionManager = app.sessionManager,
                    bottomInsetPadding = innerPadding.calculateBottomPadding()
                )
            }

            composable(Screen.History.route) {
                CallHistoryScreen(
                    historyRepository = app.historyRepository,
                    bottomInsetPadding = innerPadding.calculateBottomPadding()
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    settingsRepository = app.settingsRepository,
                    modelRegistry = app.modelRegistry,
                    bottomInsetPadding = innerPadding.calculateBottomPadding()
                )
            }

            composable(Screen.Capabilities.route) {
                CapabilityScreen(
                    capabilityDetector = app.capabilityDetector,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

/**
 * Lightweight Floating Liquid Glass capsule navigation dock.
 */
@Composable
private fun LiquidFloatingDock(
    items: List<Screen>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val palette = LocalBrioPalette.current
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    val tabAccents = remember(palette) {
        listOf(
            palette.skyBlueAccent,
            palette.purpleAccent,
            palette.pinkAccent,
            palette.oliveAccent,
            palette.skyBlueAccent
        )
    }

    val fadeBackdrop = remember(palette) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                palette.background.copy(alpha = 0.72f),
                palette.background.copy(alpha = 0.94f)
            )
        )
    }
    val dockFillBrush = remember(palette) {
        Brush.verticalGradient(colors = listOf(palette.dockFillTop, palette.dockFillBottom))
    }
    val dockBorderBrush = remember(palette) {
        Brush.linearGradient(
            colors = listOf(
                palette.glassBorderHighlight,
                palette.skyBlueAccent.copy(alpha = 0.28f),
                palette.purpleAccent.copy(alpha = 0.25f),
                palette.pinkAccent.copy(alpha = 0.22f),
                palette.oliveAccent.copy(alpha = 0.20f)
            )
        )
    }
    val dockShape = remember { RoundedCornerShape(30.dp) }
    val capsuleShape = remember { RoundedCornerShape(24.dp) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(brush = fadeBackdrop)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(dockShape)
                .background(brush = dockFillBrush, shape = dockShape)
                .border(width = 1.dp, brush = dockBorderBrush, shape = dockShape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                label = "DockIndicatorOffset"
            )
            val activeAccent by animateColorAsState(
                targetValue = tabAccents[selectedIndex],
                animationSpec = tween(180),
                label = "DockAccentColor"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp)
                    .background(
                        color = activeAccent.copy(alpha = if (palette.isDark) 0.19f else 0.14f),
                        shape = capsuleShape
                    )
                    .border(
                        width = 1.dp,
                        color = activeAccent.copy(alpha = if (palette.isDark) 0.45f else 0.35f),
                        shape = capsuleShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, screen ->
                    val selected = index == selectedIndex
                    val tintColor = if (selected) tabAccents[index] else palette.textTertiary

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(screen.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title,
                            tint = tintColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = screen.title,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) palette.textPrimary else palette.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
