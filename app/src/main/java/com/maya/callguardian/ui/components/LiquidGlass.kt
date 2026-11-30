package com.maya.callguardian.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.ui.theme.LocalBrioPalette

/**
 * Full-bleed Liquid Glass ambient backdrop optimized for low-end devices.
 * Caches radial aurora brushes via drawWithCache (zero per-frame allocations or 60fps loops).
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val orbAlphaMain = if (palette.isDark) 0.16f else 0.22f
    val orbAlphaSoft = if (palette.isDark) 0.11f else 0.16f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val skyCenter = Offset(w * 0.18f, h * 0.14f)
                val purpleCenter = Offset(w * 0.85f, h * 0.26f)
                val oliveCenter = Offset(w * 0.16f, h * 0.60f)
                val pinkCenter = Offset(w * 0.80f, h * 0.84f)

                val skyRadius = (w * 0.62f).coerceAtLeast(1f)
                val purpleRadius = (w * 0.66f).coerceAtLeast(1f)
                val oliveRadius = (w * 0.56f).coerceAtLeast(1f)
                val pinkRadius = (w * 0.64f).coerceAtLeast(1f)

                val skyBrush = Brush.radialGradient(
                    colors = listOf(palette.skyBlueAccent.copy(alpha = orbAlphaMain), Color.Transparent),
                    center = skyCenter,
                    radius = skyRadius
                )
                val purpleBrush = Brush.radialGradient(
                    colors = listOf(palette.purpleAccent.copy(alpha = orbAlphaMain), Color.Transparent),
                    center = purpleCenter,
                    radius = purpleRadius
                )
                val oliveBrush = Brush.radialGradient(
                    colors = listOf(palette.oliveAccent.copy(alpha = orbAlphaSoft), Color.Transparent),
                    center = oliveCenter,
                    radius = oliveRadius
                )
                val pinkBrush = Brush.radialGradient(
                    colors = listOf(palette.pinkAccent.copy(alpha = orbAlphaSoft), Color.Transparent),
                    center = pinkCenter,
                    radius = pinkRadius
                )

                onDrawBehind {
                    drawCircle(brush = skyBrush, radius = skyRadius, center = skyCenter)
                    drawCircle(brush = purpleBrush, radius = purpleRadius, center = purpleCenter)
                    drawCircle(brush = oliveBrush, radius = oliveRadius, center = oliveCenter)
                    drawCircle(brush = pinkBrush, radius = pinkRadius, center = pinkCenter)
                }
            }
    )
}

/**
 * Lightweight Liquid Glass container with cached gradients and fast press scale feedback.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    elevated: Boolean = false,
    accentTint: Color? = null,
    borderAccent: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalBrioPalette.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val topFill = if (elevated) palette.glassElevatedTop else palette.glassFillTop
    val bottomFill = if (elevated) palette.glassElevatedBottom else palette.glassFillBottom

    val borderBrush = remember(palette, borderAccent) {
        if (borderAccent != null) {
            Brush.linearGradient(
                colors = listOf(
                    borderAccent.copy(alpha = if (palette.isDark) 0.72f else 0.65f),
                    palette.glassBorderHighlight,
                    borderAccent.copy(alpha = if (palette.isDark) 0.30f else 0.28f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    palette.glassBorderHighlight,
                    palette.skyBlueAccent.copy(alpha = if (palette.isDark) 0.24f else 0.30f),
                    palette.purpleAccent.copy(alpha = if (palette.isDark) 0.22f else 0.26f),
                    palette.pinkAccent.copy(alpha = if (palette.isDark) 0.20f else 0.22f),
                    palette.oliveAccent.copy(alpha = if (palette.isDark) 0.16f else 0.18f),
                    palette.glassBorderBase
                )
            )
        }
    }

    val interactiveMod = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.982f else 1f,
            animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
            label = "CardPressScale"
        )
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactiveMod)
            .clip(shape)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val cr = CornerRadius(radiusPx, radiusPx)
                val baseBrush = Brush.verticalGradient(colors = listOf(topFill, bottomFill))
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(
                        palette.specularSheen,
                        Color.Transparent,
                        palette.specularSheen.copy(alpha = 0.04f)
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                val accentBrush = accentTint?.let { tint ->
                    Brush.radialGradient(
                        colors = listOf(
                            tint.copy(alpha = if (palette.isDark) 0.13f else 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.15f),
                        radius = (size.maxDimension * 0.85f).coerceAtLeast(1f)
                    )
                }

                onDrawBehind {
                    drawRoundRect(brush = baseBrush, cornerRadius = cr)
                    if (accentBrush != null) {
                        drawRoundRect(brush = accentBrush, cornerRadius = cr)
                    }
                    drawRoundRect(brush = sheenBrush, cornerRadius = cr)
                }
            }
            .border(width = 1.dp, brush = borderBrush, shape = shape)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Minimal frosted glass capsule pill for badges, status tags, and compact chips.
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    filled: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalBrioPalette.current
    val activeAccent = accent ?: palette.skyBlueAccent

    val fillBrush = remember(palette, activeAccent, filled) {
        if (filled) {
            Brush.horizontalGradient(
                colors = listOf(
                    activeAccent.copy(alpha = if (palette.isDark) 0.28f else 0.22f),
                    activeAccent.copy(alpha = if (palette.isDark) 0.14f else 0.10f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(palette.glassElevatedTop, palette.glassFillBottom)
            )
        }
    }

    val borderBrush = remember(palette, activeAccent) {
        Brush.linearGradient(
            colors = listOf(
                activeAccent.copy(alpha = if (palette.isDark) 0.60f else 0.55f),
                palette.glassBorderHighlight.copy(alpha = 0.45f)
            )
        )
    }

    val clickMod = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.96f else 1f,
            animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
            label = "PillPress"
        )
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    } else Modifier

    Row(
        modifier = modifier
            .then(clickMod)
            .clip(CircleShape)
            .background(brush = fillBrush, shape = CircleShape)
            .border(1.dp, borderBrush, CircleShape)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

/**
 * Sleek primary action button crafted in Liquid Glass with fast scale feedback.
 */
@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    secondaryAccent: Color? = null,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val palette = LocalBrioPalette.current
    val primary = accent ?: palette.purpleAccent
    val secondary = secondaryAccent ?: palette.pinkAccent
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
        label = "ButtonScale"
    )

    val alphaMod = if (enabled) 1f else 0.45f
    val shape = remember { RoundedCornerShape(16.dp) }

    val bgBrush = remember(palette, primary, secondary) {
        Brush.linearGradient(
            colors = listOf(
                primary.copy(alpha = if (palette.isDark) 0.42f else 0.88f),
                secondary.copy(alpha = if (palette.isDark) 0.34f else 0.82f)
            )
        )
    }
    val borderBrush = remember(palette, primary, secondary) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.50f else 0.70f),
                primary.copy(alpha = 0.65f),
                secondary.copy(alpha = 0.55f)
            )
        )
    }

    val contentColor = if (palette.isDark) palette.textPrimary else Color.White

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = alphaMod
            }
            .clip(shape)
            .background(brush = bgBrush, shape = shape)
            .border(1.dp, borderBrush, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Lightweight smooth entrance reveal without heavy offscreen 3D projection layers.
 */
@Composable
fun Liquid3DReveal(
    visible: Boolean = true,
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180, delayMillis = delayMillis, easing = FastOutSlowInEasing)) +
                expandVertically(tween(200, delayMillis = delayMillis, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(140)) + shrinkVertically(tween(160))
    ) {
        content()
    }
}

/**
 * Clean minimal section eyebrow text.
 */
@Composable
fun MinimalSectionLabel(
    text: String,
    accent: Color? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.1.sp,
        color = accent ?: palette.textTertiary,
        modifier = modifier.padding(horizontal = 4.dp)
    )
}
