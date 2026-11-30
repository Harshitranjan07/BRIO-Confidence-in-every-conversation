package com.maya.callguardian.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.domain.models.RiskLevel
import com.maya.callguardian.ui.theme.LocalBrioPalette

/**
 * Lightweight Liquid Glass Risk Gauge.
 * Animates only when risk score or level changes (no idle infinite loops).
 */
@Composable
fun RiskMeter(
    score: Int,
    level: RiskLevel,
    modifier: Modifier = Modifier,
    size: Int = 166
) {
    val palette = LocalBrioPalette.current

    val targetColor = when (level) {
        RiskLevel.LOW -> palette.oliveAccent
        RiskLevel.MEDIUM -> palette.riskMedium
        RiskLevel.HIGH -> palette.riskHigh
        RiskLevel.CRITICAL -> palette.riskCritical
    }

    val secondaryArcColor = when (level) {
        RiskLevel.LOW -> palette.skyBlueAccent
        RiskLevel.MEDIUM -> palette.purpleAccent
        RiskLevel.HIGH -> palette.pinkAccent
        RiskLevel.CRITICAL -> palette.purpleAccent
    }

    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "RiskColor"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryArcColor,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "RiskSecondaryColor"
    )

    val progress = (score / 100f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "RiskProgress"
    )

    val discFillBrush = remember(palette, animatedColor) {
        Brush.radialGradient(
            colors = listOf(
                animatedColor.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                palette.glassElevatedTop,
                palette.glassFillBottom
            )
        )
    }

    val discBorderBrush = remember(palette, animatedColor, animatedSecondary) {
        Brush.linearGradient(
            colors = listOf(
                palette.glassBorderHighlight,
                animatedSecondary.copy(alpha = 0.35f),
                animatedColor.copy(alpha = 0.25f)
            )
        )
    }

    val trackColor = if (palette.isDark) Color(0x26FFFFFF) else Color(0x1F0B0B10)

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.74f)
                .background(brush = discFillBrush, shape = CircleShape)
                .border(width = 1.dp, brush = discBorderBrush, shape = CircleShape)
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            val strokeWidth = 10.dp.toPx()

            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            val sweep = (270f * animatedProgress).coerceAtLeast(if (score > 0) 6f else 0f)
            if (sweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(animatedSecondary, animatedColor, animatedColor)
                    ),
                    startAngle = 135f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$score",
                fontSize = if (size >= 155) 36.sp else 26.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Text(
                text = "of 100",
                fontSize = 11.sp,
                color = palette.textTertiary
            )
            Spacer(modifier = Modifier.height(6.dp))
            val shortBadge = when (level) {
                RiskLevel.LOW -> "LOW RISK"
                RiskLevel.MEDIUM -> "SUSPICIOUS"
                RiskLevel.HIGH -> "HIGH RISK"
                RiskLevel.CRITICAL -> "CRITICAL"
            }
            LiquidGlassPill(
                accent = animatedColor,
                filled = true,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = shortBadge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = animatedColor,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}
