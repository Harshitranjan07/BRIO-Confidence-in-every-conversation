package com.maya.callguardian.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Pure OLED & Frosted Surfaces
val OledBlack = Color(0xFF000000)
val ObsidianInk = Color(0xFF0A0A0F)
val LightFrostBase = Color(0xFFF3F5FB)

// 5 Signature Brand Accents: Black, Purple, Pink, Olive, SkyBlue
val BrandBlack = Color(0xFF000000)
val BrandObsidian = Color(0xFF14141D)

val BrandPurple = Color(0xFF8B5CF6)
val BrandPurpleLight = Color(0xFFC4B5FD)
val BrandPurpleDeep = Color(0xFF6D28D9)

val BrandPink = Color(0xFFEC4899)
val BrandPinkLight = Color(0xFFF9A8D4)
val BrandPinkDeep = Color(0xFFDB2777)

val BrandOlive = Color(0xFF849B4E)
val BrandOliveLight = Color(0xFFAEC772)
val BrandOliveDeep = Color(0xFF5D7032)

val BrandSkyBlue = Color(0xFF38BDF8)
val BrandSkyBlueLight = Color(0xFFBAE6FD)
val BrandSkyBlueDeep = Color(0xFF0284C7)

// Semantic Risk Colors
val RiskLowDark = Color(0xFF9AC24C)
val RiskLowLight = Color(0xFF537320)

val RiskMediumDark = Color(0xFFFBBF24)
val RiskMediumLight = Color(0xFFD97706)

val RiskHighDark = Color(0xFFFB7185)
val RiskHighLight = Color(0xFFEA580C)

val RiskCriticalDark = Color(0xFFFF2E79)
val RiskCriticalLight = Color(0xFFE11D48)

@Immutable
data class BrioPalette(
    val isDark: Boolean,
    val background: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassElevatedTop: Color,
    val glassElevatedBottom: Color,
    val glassBorderHighlight: Color,
    val glassBorderBase: Color,
    val specularSheen: Color,
    val dockFillTop: Color,
    val dockFillBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val blackAccent: Color,
    val purpleAccent: Color,
    val pinkAccent: Color,
    val oliveAccent: Color,
    val skyBlueAccent: Color,
    val riskLow: Color,
    val riskMedium: Color,
    val riskHigh: Color,
    val riskCritical: Color,
    val divider: Color,
    val inputSurface: Color
)

val OledDarkBrioPalette = BrioPalette(
    isDark = true,
    background = OledBlack,
    glassFillTop = Color(0xAA12121A),
    glassFillBottom = Color(0x8807070B),
    glassElevatedTop = Color(0xCC1B1B27),
    glassElevatedBottom = Color(0x9E0D0D14),
    glassBorderHighlight = Color(0x42FFFFFF),
    glassBorderBase = Color(0x16FFFFFF),
    specularSheen = Color(0x18FFFFFF),
    dockFillTop = Color(0xF20D0D14),
    dockFillBottom = Color(0xEB050508),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFA6B0C3),
    textTertiary = Color(0xFF6B7280),
    blackAccent = Color(0xFF000000),
    purpleAccent = Color(0xFFA78BFA),
    pinkAccent = Color(0xFFF472B6),
    oliveAccent = Color(0xFFAEC772),
    skyBlueAccent = Color(0xFF38BDF8),
    riskLow = RiskLowDark,
    riskMedium = RiskMediumDark,
    riskHigh = RiskHighDark,
    riskCritical = RiskCriticalDark,
    divider = Color(0x1EFFFFFF),
    inputSurface = Color(0x8008080D)
)

val LightGlassBrioPalette = BrioPalette(
    isDark = false,
    background = LightFrostBase,
    glassFillTop = Color(0xD9FFFFFF),
    glassFillBottom = Color(0x99F5F7FC),
    glassElevatedTop = Color(0xEBFFFFFF),
    glassElevatedBottom = Color(0xBFEFF4FC),
    glassBorderHighlight = Color(0xF2FFFFFF),
    glassBorderBase = Color(0x300B0B10),
    specularSheen = Color(0x52FFFFFF),
    dockFillTop = Color(0xF7FFFFFF),
    dockFillBottom = Color(0xEDF3F6FC),
    textPrimary = Color(0xFF09090D),
    textSecondary = Color(0xFF475569),
    textTertiary = Color(0xFF64748B),
    blackAccent = Color(0xFF0B0B10),
    purpleAccent = BrandPurpleDeep,
    pinkAccent = BrandPinkDeep,
    oliveAccent = BrandOliveDeep,
    skyBlueAccent = BrandSkyBlueDeep,
    riskLow = RiskLowLight,
    riskMedium = RiskMediumLight,
    riskHigh = RiskHighLight,
    riskCritical = RiskCriticalLight,
    divider = Color(0x1A0B0B10),
    inputSurface = Color(0xB3FFFFFF)
)

val LocalBrioPalette = staticCompositionLocalOf { OledDarkBrioPalette }
