package com.maya.callguardian.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.domain.models.EvidenceItem
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun EvidenceCard(
    evidence: EvidenceItem,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        accentTint = palette.purpleAccent,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassPill(
                accent = palette.pinkAccent,
                filled = true,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = evidence.signal.name.replace("_", " "),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.pinkAccent
                )
            }

            Text(
                text = evidence.source,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = palette.textTertiary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "“${evidence.excerpt}”",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = palette.textPrimary
        )
    }
}
