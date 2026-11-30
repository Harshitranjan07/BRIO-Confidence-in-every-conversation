package com.maya.callguardian.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maya.callguardian.R
import com.maya.callguardian.ui.theme.LocalBrioPalette

/**
 * Renders the BRIO brand emblem inside a liquid-glass rimmed squircle.
 */
@Composable
fun BrioLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    @Suppress("UNUSED_PARAMETER") animated: Boolean = false
) {
    val palette = LocalBrioPalette.current
    val shape = remember(size) { RoundedCornerShape(size * 0.24f) }
    val rimBrush = remember(palette) {
        Brush.linearGradient(
            colors = listOf(
                palette.glassBorderHighlight,
                palette.skyBlueAccent.copy(alpha = 0.45f),
                palette.purpleAccent.copy(alpha = 0.35f)
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
    ) {
        Image(
            painter = painterResource(id = R.drawable.brio_brand_logo),
            contentDescription = "BRIO Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
