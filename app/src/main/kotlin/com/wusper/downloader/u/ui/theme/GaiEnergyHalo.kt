package com.wusper.downloader.u.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.SweepGradient
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Zero-flicker wide feathered dynamic rotating border halo (大範圍羽化動態旋轉光暈).
 *
 * - Supports interactive `boostLevel` (0f..1f): when tapped, glow intensifies,
 *   expands outward, and accelerates rotation smoothly for 3s before gently decaying.
 * - Rotation angle is accumulated continuously in DrawScope only so inner containers
 *   and text fields never recompose or flicker.
 */
@Composable
fun GaiFeatheredBorderHalo(
    state: GaiEnergyState,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GaiRadii.Composer,
    isFocused: Boolean = false,
    boostLevel: Float = 0f,
    maxWidth: Dp = Dp.Unspecified,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = GaiTheme.themeMode == GaiThemeMode.Dark
    val reducedMotion = GaiTheme.reducedMotion

    val isActive = isFocused || state == GaiEnergyState.Listening
    val baseIntensity = when {
        state == GaiEnergyState.Thinking -> if (isDark) 0.90f else 0.78f
        isActive -> if (isDark) 0.78f else 0.66f
        state == GaiEnergyState.Responding -> if (isDark) 0.60f else 0.48f
        else -> if (isDark) 0.66f else 0.54f
    }
    val effectiveTargetIntensity = lerp(baseIntensity, 1.0f, boostLevel.coerceIn(0f, 1f))

    val intensity by animateFloatAsState(
        targetValue = effectiveTargetIntensity,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else 280,
            easing = GaiMotion.EaseCalm,
        ),
        label = "borderHaloIntensity",
    )

    // Base angular speed in deg/sec, smoothly accelerated by boostLevel (no jumps!)
    val baseDegPerSec = when {
        state == GaiEnergyState.Thinking -> 130f
        isActive -> 72f
        else -> 44f
    }
    val currentDegPerSec = lerp(baseDegPerSec, 250f, boostLevel.coerceIn(0f, 1f))

    val speedRef = remember { mutableFloatStateOf(currentDegPerSec) }
    speedRef.floatValue = currentDegPerSec

    val angleState = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    angleState.floatValue = (angleState.floatValue + speedRef.floatValue * dt) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    val customHaloTint = GaiTheme.customHaloTint
    val spectrumColors = remember(customHaloTint) {
        if (customHaloTint != null) {
            val baseArgb = customHaloTint.toArgb()
            val softArgb = customHaloTint.copy(alpha = 0.55f).toArgb()
            val brightArgb = Color(
                red = (customHaloTint.red + 0.25f).coerceAtMost(1f),
                green = (customHaloTint.green + 0.25f).coerceAtMost(1f),
                blue = (customHaloTint.blue + 0.25f).coerceAtMost(1f),
                alpha = 1f,
            ).toArgb()
            intArrayOf(baseArgb, brightArgb, softArgb, baseArgb, brightArgb, softArgb, baseArgb, baseArgb)
        } else {
            intArrayOf(
                GaiEnergySpectrum.Blue.toArgb(),
                GaiEnergySpectrum.Sky.toArgb(),
                GaiEnergySpectrum.Mint.toArgb(),
                GaiEnergySpectrum.Yellow.toArgb(),
                GaiEnergySpectrum.Coral.toArgb(),
                GaiEnergySpectrum.Rose.toArgb(),
                GaiEnergySpectrum.Periwinkle.toArgb(),
                GaiEnergySpectrum.Blue.toArgb(),
            )
        }
    }
    val spectrumPositions = remember {
        floatArrayOf(
            0f / 360f,
            65f / 360f,
            120f / 360f,
            175f / 360f,
            228f / 360f,
            272f / 360f,
            318f / 360f,
            1f,
        )
    }

    val wideAuraPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE } }
    val midAuraPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE } }
    val rimPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE } }
    val shaderMatrix = remember { Matrix() }

    Box(
        modifier = modifier
            .then(if (maxWidth != Dp.Unspecified) Modifier.fillMaxWidth().widthIn(max = maxWidth) else Modifier),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val cx = w * 0.5f
            val cy = h * 0.5f
            val cr = cornerRadius.toPx()
            val angle = angleState.floatValue
            val b = boostLevel.coerceIn(0f, 1f)

            val shader = SweepGradient(cx, cy, spectrumColors, spectrumPositions)
            shaderMatrix.reset()
            shaderMatrix.setRotate(angle - 90f, cx, cy)
            shader.setLocalMatrix(shaderMatrix)

            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas

                // Layer 1: Wide atmospheric feathered aura (expanded generously outward)
                val wideExpand = lerp(6f, 11f, b).dp.toPx()
                val wideBlur = lerp(30f, 42f, b).dp.toPx()
                wideAuraPaint.shader = shader
                wideAuraPaint.strokeWidth = lerp(18f, 26f, b).dp.toPx()
                wideAuraPaint.maskFilter = BlurMaskFilter(wideBlur, BlurMaskFilter.Blur.NORMAL)
                wideAuraPaint.alpha = (intensity * lerp(155f, 235f, b)).toInt().coerceIn(0, 255)
                native.drawRoundRect(
                    -wideExpand,
                    -wideExpand,
                    w + wideExpand,
                    h + wideExpand,
                    cr + wideExpand,
                    cr + wideExpand,
                    wideAuraPaint,
                )

                // Layer 2: Mid vivid feathered glow
                val midExpand = lerp(2.5f, 5f, b).dp.toPx()
                val midBlur = lerp(14f, 20f, b).dp.toPx()
                midAuraPaint.shader = shader
                midAuraPaint.strokeWidth = lerp(9f, 14f, b).dp.toPx()
                midAuraPaint.maskFilter = BlurMaskFilter(midBlur, BlurMaskFilter.Blur.NORMAL)
                midAuraPaint.alpha = (intensity * lerp(185f, 245f, b)).toInt().coerceIn(0, 255)
                native.drawRoundRect(
                    -midExpand,
                    -midExpand,
                    w + midExpand,
                    h + midExpand,
                    cr + midExpand,
                    cr + midExpand,
                    midAuraPaint,
                )

                // Layer 3: Tight luminous feathered rim hugging the border
                val rimExpand = 0.6.dp.toPx()
                rimPaint.shader = shader
                rimPaint.strokeWidth = lerp(3.0f, 4.5f, b).dp.toPx()
                rimPaint.maskFilter = BlurMaskFilter(lerp(5f, 7f, b).dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                rimPaint.alpha = (intensity * lerp(200f, 255f, b)).toInt().coerceIn(0, 255)
                native.drawRoundRect(
                    -rimExpand,
                    -rimExpand,
                    w + rimExpand,
                    h + rimExpand,
                    cr,
                    cr,
                    rimPaint,
                )
            }
        }

        content()
    }
}

/**
 * Creative Liquid-Pulse Capsule Progress Bar.
 * Replaces the loud rainbow bar with a refined, matte-harmonious liquid oceanic cobalt
 * stream, gentle flowing light sheen, and a breathing comet droplet at the leading edge.
 */
@Composable
fun WusperCreativeProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
) {
    val colors = GaiTheme.colors
    val isDark = GaiTheme.themeMode == GaiThemeMode.Dark
    val reducedMotion = GaiTheme.reducedMotion

    val smoothProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.04f, 1f),
        animationSpec = tween(durationMillis = 420, easing = GaiMotion.EaseCalm),
        label = "creativeProgressFill",
    )

    val flowPhase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    flowPhase.floatValue = (flowPhase.floatValue + dt * 0.65f) % 1f
                }
                lastNanos = frameNanos
            }
        }
    }

    val deepTone = if (isDark) Color(0xFF2B5CD9) else Color(0xFF0A4B78)
    val midTone = if (isDark) Color(0xFF5D9BFF) else Color(0xFF2B7FFF)
    val tipTone = if (isDark) Color(0xFFAAD4FF) else Color(0xFF63C5FF)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(GaiRadii.PillShape)
            .background(colors.bgSurface)
            .border(1.dp, colors.lineWhisper, GaiRadii.PillShape),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val fillW = (w * smoothProgress).coerceAtLeast(h)
            val radius = h * 0.5f
            val phase = flowPhase.floatValue

            // Base refined liquid gradient
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(deepTone, midTone, tipTone),
                    startX = 0f,
                    endX = fillW,
                ),
                topLeft = Offset.Zero,
                size = Size(fillW, h),
                cornerRadius = CornerRadius(radius, radius),
            )

            // Flowing soft liquid highlight sheen traveling across the filled bar
            val sheenCenter = lerp(-fillW * 0.25f, fillW * 1.25f, phase)
            val sheenRadius = (fillW * 0.32f).coerceAtLeast(h * 2.5f)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (isDark) 0.34f else 0.42f),
                        Color.Transparent,
                    ),
                    startX = sheenCenter - sheenRadius,
                    endX = sheenCenter + sheenRadius,
                ),
                topLeft = Offset.Zero,
                size = Size(fillW, h),
                cornerRadius = CornerRadius(radius, radius),
            )

            // Breathing luminous bead right at the leading edge
            val pulse = 0.72f + 0.28f * sin(phase * 2.0 * PI).toFloat()
            val beadCenter = Offset((fillW - radius).coerceAtLeast(radius), h * 0.5f)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * pulse),
                radius = radius * 0.46f * pulse,
                center = beadCenter,
            )
        }
    }
}
