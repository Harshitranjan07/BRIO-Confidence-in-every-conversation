package com.maya.callguardian.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.maya.callguardian.domain.models.ThemeMode

private val BrioOledDarkColorScheme = darkColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = BrandObsidian,
    onPrimaryContainer = BrandSkyBlueLight,
    secondary = BrandSkyBlue,
    onSecondary = OledBlack,
    secondaryContainer = BrandObsidian,
    onSecondaryContainer = BrandPurpleLight,
    tertiary = BrandPink,
    onTertiary = OledBlack,
    background = OledBlack,
    onBackground = OledDarkBrioPalette.textPrimary,
    surface = ObsidianInk,
    onSurface = OledDarkBrioPalette.textPrimary,
    surfaceVariant = BrandObsidian,
    onSurfaceVariant = OledDarkBrioPalette.textSecondary,
    outline = OledDarkBrioPalette.glassBorderHighlight,
    error = RiskCriticalDark,
    onError = Color.White
)

private val BrioLightColorScheme = lightColorScheme(
    primary = BrandPurpleDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFE9FE),
    onPrimaryContainer = BrandPurpleDeep,
    secondary = BrandSkyBlueDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = BrandSkyBlueDeep,
    tertiary = BrandPinkDeep,
    onTertiary = Color.White,
    background = LightFrostBase,
    onBackground = LightGlassBrioPalette.textPrimary,
    surface = Color.White,
    onSurface = LightGlassBrioPalette.textPrimary,
    surfaceVariant = Color(0xFFEAEFF8),
    onSurfaceVariant = LightGlassBrioPalette.textSecondary,
    outline = LightGlassBrioPalette.glassBorderBase,
    error = RiskCriticalLight,
    onError = Color.White
)

@Composable
fun BrioTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.OLED_DARK -> true
        ThemeMode.LIGHT -> false
    }

    val palette = if (useDark) OledDarkBrioPalette else LightGlassBrioPalette
    val colorScheme = if (useDark) BrioOledDarkColorScheme else BrioLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(LocalBrioPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
