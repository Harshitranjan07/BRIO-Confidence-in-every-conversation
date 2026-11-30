package com.maya.callguardian.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.domain.models.RiskLevel
import com.maya.callguardian.domain.models.SecurityPolicyDecision
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun SecurityBanner(
    policy: SecurityPolicyDecision,
    onTakeOverClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current

    val (targetAccent, title, icon) = when (policy.level) {
        RiskLevel.LOW -> Triple(palette.oliveAccent, "Confidence Shield Active", Icons.Rounded.GppGood)
        RiskLevel.MEDIUM -> Triple(palette.riskMedium, "Caution Advisory", Icons.Rounded.GppMaybe)
        RiskLevel.HIGH -> Triple(palette.riskHigh, "High Risk Warning", Icons.Rounded.WarningAmber)
        RiskLevel.CRITICAL -> Triple(palette.riskCritical, "Critical Protection Enforced", Icons.Rounded.Shield)
    }

    val accentColor by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(400),
        label = "BannerAccent"
    )

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        elevated = policy.level != RiskLevel.LOW,
        accentTint = accentColor,
        borderAccent = if (policy.level == RiskLevel.LOW) null else accentColor,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(accentColor.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            }

            if (policy.showTakeOverAction && onTakeOverClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                LiquidGlassPill(
                    accent = accentColor,
                    filled = true,
                    onClick = onTakeOverClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Take Over",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = policy.immediateSafetyWarning ?: policy.bannerMessage,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (policy.level == RiskLevel.CRITICAL) FontWeight.SemiBold else FontWeight.Normal,
            color = palette.textPrimary
        )
    }
}
