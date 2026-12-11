package com.wusper.downloader.u.ui.liquidglass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class GlassMaterial {
    Frosted,
    Clear,
    Elevated,
    Tinted,
    Success,
    Danger,
}

/**
 * Core Liquid Glass optical surface modifier:
 * Draws a multi-stop translucent glass body, convex top specular sheen,
 * and chromatic refracting rim border (inspired by liquidglass.onemorethink.dev).
 */
fun Modifier.liquidGlassSurface(
    cornerRadius: Dp = 24.dp,
    material: GlassMaterial = GlassMaterial.Frosted,
    pressed: Boolean = false,
): Modifier = composed {
    val p = LiquidGlassTheme.palette
    val shape = RoundedCornerShape(cornerRadius)
    val specularBoost by animateFloatAsState(
        targetValue = if (pressed) 1.35f else 1f,
        animationSpec = LiquidGlassMotion.PressSpring,
        label = "glassSpecularBoost",
    )

    val (topFill, bottomFill, rimHighlight) = when (material) {
        GlassMaterial.Frosted -> Triple(p.glassFillTop, p.glassFillBottom, p.glassRimBright)
        GlassMaterial.Clear -> Triple(p.glassClearTop, p.glassClearBottom, p.glassRimBright)
        GlassMaterial.Elevated -> Triple(p.glassElevatedTop, p.glassElevatedBottom, p.glassRimBright)
        GlassMaterial.Tinted -> Triple(
            p.accent.copy(alpha = if (p.isDark) 0.84f else 0.90f),
            p.accentSecondary.copy(alpha = if (p.isDark) 0.72f else 0.80f),
            Color.White.copy(alpha = 0.72f),
        )
        GlassMaterial.Success -> Triple(
            p.okTint,
            p.ok.copy(alpha = 0.10f),
            p.ok.copy(alpha = 0.65f),
        )
        GlassMaterial.Danger -> Triple(
            p.errorTint,
            p.error.copy(alpha = 0.10f),
            p.error.copy(alpha = 0.65f),
        )
    }

    this
        .clip(shape)
        .drawBehind {
            val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())

            // 1. Translucent vertical glass fill
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topFill, bottomFill),
                ),
                cornerRadius = cr,
            )

            // 2. Convex inner top specular catch-light sheen
            val sheenHeight = (size.height * 0.44f).coerceAtMost(36.dp.toPx())
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        p.specularSheen.copy(alpha = (p.specularSheen.alpha * specularBoost).coerceAtMost(0.85f)),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = sheenHeight,
                ),
                cornerRadius = cr,
            )

            // 3. Subtle bottom internal depth shadow
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        p.innerShadow,
                    ),
                    startY = size.height * 0.72f,
                    endY = size.height,
                ),
                cornerRadius = cr,
            )

            // 4. Chromatic refracting outer rim stroke
            val strokePx = 1.25.dp.toPx()
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        rimHighlight.copy(alpha = (rimHighlight.alpha * specularBoost).coerceAtMost(1f)),
                        p.glassRimChromatic,
                        p.glassRimSoft,
                        rimHighlight.copy(alpha = (rimHighlight.alpha * 0.45f).coerceAtMost(0.75f)),
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                ),
                cornerRadius = cr,
                style = Stroke(width = strokePx),
            )
        }
}

/**
 * Hold — Frosted glass card whose rim catches ambient light.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    material: GlassMaterial = GlassMaterial.Frosted,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .liquidGlassSurface(cornerRadius = cornerRadius, material = material)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * Press — Clear or tinted glass button that swells smoothly with spring physics when pressed.
 */
@Composable
fun GlassButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    material: GlassMaterial = GlassMaterial.Clear,
    enabled: Boolean = true,
    height: Dp = 44.dp,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val swellScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1.045f else 1f,
        animationSpec = LiquidGlassMotion.PressSpring,
        label = "glassBtnSwell",
    )

    val fg = when (material) {
        GlassMaterial.Tinted -> p.onAccent
        GlassMaterial.Danger -> p.error
        GlassMaterial.Success -> p.ok
        else -> p.inkPrimary
    }.let { if (enabled) it else it.copy(alpha = 0.45f) }

    Row(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = swellScale
                scaleY = swellScale
                alpha = if (enabled) 1f else 0.62f
            }
            .liquidGlassSurface(
                cornerRadius = 999.dp,
                material = material,
                pressed = isPressed && enabled,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        BasicText(
            text = label,
            style = typo.button.copy(color = fg),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Circular refracting glass lens button that swells on press.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    material: GlassMaterial = GlassMaterial.Clear,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    enabled: Boolean = true,
    badgeDot: Boolean = false,
) {
    val p = LiquidGlassTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val swellScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1.07f else 1f,
        animationSpec = LiquidGlassMotion.PressSpring,
        label = "glassIconSwell",
    )
    val tint = when (material) {
        GlassMaterial.Tinted -> p.onAccent
        GlassMaterial.Danger -> p.error
        GlassMaterial.Success -> p.ok
        else -> p.inkPrimary
    }.let { if (enabled) it else it.copy(alpha = 0.45f) }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = swellScale
                scaleY = swellScale
            }
            .liquidGlassSurface(
                cornerRadius = 999.dp,
                material = material,
                pressed = isPressed && enabled,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(p.accent),
            )
        }
    }
}

data class GlassTabItem(
    val label: String,
    val icon: ImageVector? = null,
    val showDot: Boolean = false,
)

/**
 * Travel — Segmented control whose active selection glides across the track as a refracting glass lens.
 */
@Composable
fun GlassTabs(
    items: List<GlassTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp,
    tintedLens: Boolean = false,
) {
    if (items.isEmpty()) return
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Frosted)
            .padding(4.dp),
    ) {
        val itemWidth = maxWidth / items.size
        val lensOffset by animateDpAsState(
            targetValue = itemWidth * safeIndex,
            animationSpec = LiquidGlassMotion.LensSpringDp,
            label = "glassTabLensOffset",
        )

        // Traveling Glass Lens Indicator
        Box(
            modifier = Modifier
                .offset(x = lensOffset)
                .width(itemWidth)
                .fillMaxHeight()
                .liquidGlassSurface(
                    cornerRadius = 999.dp,
                    material = if (tintedLens) GlassMaterial.Tinted else GlassMaterial.Elevated,
                    pressed = true,
                ),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { idx, item ->
                val active = idx == safeIndex
                val fg by animateColorAsState(
                    targetValue = when {
                        active && tintedLens -> p.onAccent
                        active -> p.inkPrimary
                        else -> p.inkSecondary
                    },
                    animationSpec = tween(220),
                    label = "glassTabFg_$idx",
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(idx) },
                        )
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (item.icon != null) {
                        Box {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = fg,
                                modifier = Modifier.size(17.dp),
                            )
                            if (item.showDot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-2).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(p.accent),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    BasicText(
                        text = item.label,
                        style = typo.button.copy(
                            color = fg,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Flow — Translucent glass status badge pill.
 */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    material: GlassMaterial = GlassMaterial.Clear,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val fg = when (material) {
        GlassMaterial.Tinted -> p.onAccent
        GlassMaterial.Success -> p.ok
        GlassMaterial.Danger -> p.error
        else -> p.inkPrimary
    }

    Box(
        modifier = modifier
            .liquidGlassSurface(cornerRadius = 999.dp, material = material)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = typo.label.copy(color = fg),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Flip — Liquid Glass toggle switch whose knob swells into clear glass as it crosses the track.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LiquidGlassTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = LiquidGlassMotion.LensSpringDp,
        label = "glassSwitchThumb",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isPressed) 1.18f else if (checked) 1.05f else 0.96f,
        animationSpec = LiquidGlassMotion.PressSpring,
        label = "glassSwitchSwell",
    )

    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .liquidGlassSurface(
                cornerRadius = 999.dp,
                material = if (checked) GlassMaterial.Tinted else GlassMaterial.Clear,
                pressed = isPressed,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .liquidGlassSurface(
                    cornerRadius = 999.dp,
                    material = GlassMaterial.Elevated,
                    pressed = checked || isPressed,
                ),
        )
    }
}

/**
 * Slide — Liquid Glass slider whose pill thumb opens into a wide refracting lens while dragged.
 */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
) {
    val p = LiquidGlassTheme.palette
    val fillTint = accentColor ?: p.accent
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
        .coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 36.dp else 24.dp,
        animationSpec = LiquidGlassMotion.LensSpringDp,
        label = "glassSliderThumbW",
    )
    val thumbHeight by animateDpAsState(
        targetValue = if (isDragging) 26.dp else 22.dp,
        animationSpec = LiquidGlassMotion.LensSpringDp,
        label = "glassSliderThumbH",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val mapped = valueRange.start + ratio * (valueRange.endInclusive - valueRange.start)
                    onValueChange(mapped)
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                ) { change, _ ->
                    change.consume()
                    val ratio = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val mapped = valueRange.start + ratio * (valueRange.endInclusive - valueRange.start)
                    onValueChange(mapped)
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val thumbWPx = with(LocalDensity.current) { thumbWidth.toPx() }
        val usablePx = (trackWidthPx - thumbWPx).coerceAtLeast(1f)
        val thumbOffsetX = (usablePx * fraction).roundToInt()

        // Frosted Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Clear),
        ) {
            // Active Liquid Fill
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(fillTint.copy(alpha = 0.75f), fillTint),
                        )
                    ),
            )
        }

        // Refracting Glass Lens Thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetX, 0) }
                .width(thumbWidth)
                .height(thumbHeight)
                .liquidGlassSurface(
                    cornerRadius = 999.dp,
                    material = GlassMaterial.Elevated,
                    pressed = isDragging,
                ),
        )
    }
}

/**
 * Drag — Slide-to-confirm frosted glass track: drag the lens thumb to the end to execute a deliberate action,
 * or let go early to spring back smoothly.
 */
@Composable
fun GlassSlideToConfirm(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    material: GlassMaterial = GlassMaterial.Danger,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    var rawDragFraction by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf(false) }

    val animatedFraction by animateFloatAsState(
        targetValue = if (isDragging) rawDragFraction else if (confirmed) 1f else 0f,
        animationSpec = LiquidGlassMotion.LensSpringFloat,
        label = "slideConfirmFraction",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .liquidGlassSurface(cornerRadius = 999.dp, material = material)
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val density = LocalDensity.current
        val thumbSize = 42.dp
        val maxTravelPx = with(density) { (maxWidth - thumbSize).toPx().coerceAtLeast(1f) }

        // Label fades as thumb slides
        BasicText(
            text = if (confirmed) "已確認" else label,
            style = typo.button.copy(
                color = (if (material == GlassMaterial.Danger) p.error else p.inkPrimary)
                    .copy(alpha = (1f - animatedFraction * 1.1f).coerceIn(0.25f, 0.92f)),
                fontSize = 13.sp,
            ),
            modifier = Modifier.align(Alignment.Center),
        )

        // Draggable Convex Glass Thumb
        Box(
            modifier = Modifier
                .offset { IntOffset((maxTravelPx * animatedFraction).roundToInt(), 0) }
                .size(thumbSize)
                .liquidGlassSurface(
                    cornerRadius = 999.dp,
                    material = GlassMaterial.Elevated,
                    pressed = isDragging,
                )
                .pointerInput(maxTravelPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            confirmed = false
                        },
                        onDragEnd = {
                            if (rawDragFraction >= 0.82f) {
                                confirmed = true
                                onConfirmed()
                                rawDragFraction = 0f
                                confirmed = false
                            } else {
                                rawDragFraction = 0f
                            }
                            isDragging = false
                        },
                        onDragCancel = {
                            rawDragFraction = 0f
                            isDragging = false
                        },
                    ) { change, dragAmount ->
                        change.consume()
                        rawDragFraction = (rawDragFraction + dragAmount / maxTravelPx).coerceIn(0f, 1f)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (animatedFraction > 0.8f) Icons.Rounded.Check else Icons.Rounded.ArrowForward,
                contentDescription = label,
                tint = if (material == GlassMaterial.Danger) p.error else p.inkPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Refracting Liquid Progress Bar with animated travelling specular light wave.
 */
@Composable
fun GlassProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
) {
    val p = LiquidGlassTheme.palette
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(220),
        label = "glassProgVal",
    )
    val infinite = rememberInfiniteTransition(label = "glassProgWave")
    val shimmer by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "glassProgShimmer",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Clear),
    ) {
        val fillW = size.width * animatedProgress.coerceAtLeast(0.03f)
        val cr = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(p.accent, p.accentSecondary, p.orbTertiary),
                startX = 0f,
                endX = size.width.coerceAtLeast(1f),
            ),
            size = Size(fillW, size.height),
            cornerRadius = cr,
        )
        // Specular light highlight gliding across the filled tube
        val glowCenter = fillW * shimmer
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.65f), Color.Transparent),
                startX = glowCenter - size.height * 3f,
                endX = glowCenter + size.height * 3f,
            ),
            size = Size(fillW, size.height),
            cornerRadius = cr,
        )
    }
}

/**
 * Rise — Floating glass dialog container.
 */
@Composable
fun GlassDialogSurface(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val p = LiquidGlassTheme.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(p.scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            content = content,
        )
    }
}
