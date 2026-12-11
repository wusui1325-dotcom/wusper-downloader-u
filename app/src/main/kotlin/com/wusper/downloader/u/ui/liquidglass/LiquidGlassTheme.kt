package com.wusper.downloader.u.ui.liquidglass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wusper.downloader.u.model.CustomThemeColors
import com.wusper.downloader.u.ui.theme.GaiEnergyState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class LiquidGlassPalette(
    val isDark: Boolean,
    val backdropBase: Color,
    val backdropDeep: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val orbAccent: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassClearTop: Color,
    val glassClearBottom: Color,
    val glassElevatedTop: Color,
    val glassElevatedBottom: Color,
    val glassRimBright: Color,
    val glassRimChromatic: Color,
    val glassRimSoft: Color,
    val specularSheen: Color,
    val innerShadow: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val ok: Color,
    val okTint: Color,
    val error: Color,
    val errorTint: Color,
    val scrim: Color,
)

val LiquidGlassLightPalette = LiquidGlassPalette(
    isDark = false,
    backdropBase = Color(0xFFEAF2FA),
    backdropDeep = Color(0xFFDCE7F6),
    orbPrimary = Color(0xFF38BDF8),
    orbSecondary = Color(0xFF818CF8),
    orbTertiary = Color(0xFF34D399),
    orbAccent = Color(0xFFF472B6),
    glassFillTop = Color(0xFFFFFFFF).copy(alpha = 0.68f),
    glassFillBottom = Color(0xFFF1F7FF).copy(alpha = 0.42f),
    glassClearTop = Color(0xFFFFFFFF).copy(alpha = 0.46f),
    glassClearBottom = Color(0xFFEFF6FF).copy(alpha = 0.24f),
    glassElevatedTop = Color(0xFFFFFFFF).copy(alpha = 0.84f),
    glassElevatedBottom = Color(0xFFF4F8FF).copy(alpha = 0.64f),
    glassRimBright = Color(0xFFFFFFFF).copy(alpha = 0.94f),
    glassRimChromatic = Color(0xFF7DD3FC).copy(alpha = 0.58f),
    glassRimSoft = Color(0xFF94A3B8).copy(alpha = 0.28f),
    specularSheen = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    innerShadow = Color(0xFF0F172A).copy(alpha = 0.06f),
    accent = Color(0xFF0EA5E9),
    accentSecondary = Color(0xFF6366F1),
    onAccent = Color(0xFFFFFFFF),
    inkPrimary = Color(0xFF0B1220),
    inkSecondary = Color(0xFF475569),
    inkTertiary = Color(0xFF64748B),
    ok = Color(0xFF059669),
    okTint = Color(0xFF10B981).copy(alpha = 0.20f),
    error = Color(0xFFDC2626),
    errorTint = Color(0xFFEF4444).copy(alpha = 0.18f),
    scrim = Color(0xFF0B1220).copy(alpha = 0.34f),
)

val LiquidGlassDarkPalette = LiquidGlassPalette(
    isDark = true,
    backdropBase = Color(0xFF060A14),
    backdropDeep = Color(0xFF0C1426),
    orbPrimary = Color(0xFF0284C7),
    orbSecondary = Color(0xFF6D28D9),
    orbTertiary = Color(0xFF0D9488),
    orbAccent = Color(0xFFDB2777),
    glassFillTop = Color(0xFF1E293B).copy(alpha = 0.58f),
    glassFillBottom = Color(0xFF0F172A).copy(alpha = 0.38f),
    glassClearTop = Color(0xFFFFFFFF).copy(alpha = 0.14f),
    glassClearBottom = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    glassElevatedTop = Color(0xFF1E293B).copy(alpha = 0.80f),
    glassElevatedBottom = Color(0xFF0F172A).copy(alpha = 0.66f),
    glassRimBright = Color(0xFFFFFFFF).copy(alpha = 0.38f),
    glassRimChromatic = Color(0xFF38BDF8).copy(alpha = 0.36f),
    glassRimSoft = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    specularSheen = Color(0xFFFFFFFF).copy(alpha = 0.18f),
    innerShadow = Color(0xFF000000).copy(alpha = 0.34f),
    accent = Color(0xFF38BDF8),
    accentSecondary = Color(0xFF818CF8),
    onAccent = Color(0xFF041320),
    inkPrimary = Color(0xFFF8FAFC),
    inkSecondary = Color(0xFFCBD5E1),
    inkTertiary = Color(0xFF94A3B8),
    ok = Color(0xFF34D399),
    okTint = Color(0xFF10B981).copy(alpha = 0.24f),
    error = Color(0xFFF87171),
    errorTint = Color(0xFFEF4444).copy(alpha = 0.24f),
    scrim = Color(0xFF020617).copy(alpha = 0.60f),
)

@Immutable
data class LiquidGlassTypography(
    val display: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.03).em,
    ),
    val title: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.02).em,
    ),
    val section: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.015).em,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    val button: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = (-0.01).em,
    ),
    val label: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    val mono: TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
    ),
)

object LiquidGlassMotion {
    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    val LensSpringDp = spring<androidx.compose.ui.unit.Dp>(
        dampingRatio = 0.74f,
        stiffness = 380f,
    )
    val LensSpringFloat = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = 380f,
    )
    val DialogSpring = spring<Float>(
        dampingRatio = 0.80f,
        stiffness = 320f,
    )
}

val LocalLiquidGlassPalette = staticCompositionLocalOf { LiquidGlassLightPalette }
val LocalLiquidGlassTypography = staticCompositionLocalOf { LiquidGlassTypography() }

object LiquidGlassTheme {
    val palette: LiquidGlassPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidGlassPalette.current

    val typography: LiquidGlassTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidGlassTypography.current
}

fun applyCustomColorsToLiquidGlass(
    base: LiquidGlassPalette,
    custom: CustomThemeColors,
): LiquidGlassPalette {
    val accent = custom.accentBlue?.let { Color(it) } ?: base.accent
    val onAccent = if (custom.accentBlue != null) {
        if (accent.luminance() > 0.52f) Color(0xFF061523) else Color(0xFFFFFFFF)
    } else base.onAccent
    val backdrop = custom.bgApp?.let { Color(it) } ?: base.backdropBase
    val orbPrimary = custom.haloPrimary?.let { Color(it) } ?: base.orbPrimary
    val inkPrimary = custom.inkPrimary?.let { Color(it) } ?: base.inkPrimary
    val inkSecondary = custom.inkSecondary?.let { Color(it) } ?: base.inkSecondary

    return base.copy(
        backdropBase = backdrop,
        orbPrimary = orbPrimary,
        accent = accent,
        onAccent = onAccent,
        inkPrimary = inkPrimary,
        inkSecondary = inkSecondary,
        glassRimChromatic = accent.copy(alpha = if (base.isDark) 0.40f else 0.55f),
    )
}

@Composable
fun LiquidGlassThemeProvider(
    isDark: Boolean,
    customColors: CustomThemeColors = CustomThemeColors(),
    content: @Composable () -> Unit,
) {
    val base = if (isDark) LiquidGlassDarkPalette else LiquidGlassLightPalette
    val target = applyCustomColorsToLiquidGlass(base, customColors)
    val animSpec = tween<Color>(durationMillis = 380)

    val animatedBackdrop by animateColorAsState(target.backdropBase, animSpec, label = "lgBackdrop")
    val animatedInk by animateColorAsState(target.inkPrimary, animSpec, label = "lgInk")
    val animatedAccent by animateColorAsState(target.accent, animSpec, label = "lgAccent")

    val resolved = target.copy(
        backdropBase = animatedBackdrop,
        inkPrimary = animatedInk,
        accent = animatedAccent,
    )

    CompositionLocalProvider(
        LocalLiquidGlassPalette provides resolved,
        LocalLiquidGlassTypography provides LiquidGlassTypography(),
        content = content,
    )
}

/**
 * Live luminous aurora mesh backdrop behind all Liquid Glass lenses.
 * Gives every translucent card, pill, and lens real chromatic light to bend and catch.
 */
@Composable
fun LiquidGlassBackdrop(
    energyState: GaiEnergyState,
    modifier: Modifier = Modifier,
) {
    val p = LiquidGlassTheme.palette
    val infinite = rememberInfiniteTransition(label = "lgAuroraMesh")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "lgAuroraPhase",
    )

    val intensity = when (energyState) {
        GaiEnergyState.Idle -> 0.85f
        GaiEnergyState.Listening -> 1.0f
        GaiEnergyState.Thinking -> 1.18f
        GaiEnergyState.Responding -> 1.12f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val maxDim = maxOf(w, h)

        // Base atmospheric gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(p.backdropBase, p.backdropDeep, p.backdropBase),
            ),
        )

        val alphaScale = (if (p.isDark) 0.42f else 0.34f) * intensity

        // Orb 1: Primary sky/cobalt lens light (top-left drift)
        val c1 = Offset(
            x = w * (0.22f + 0.14f * cos(phase)),
            y = h * (0.18f + 0.08f * sin(phase * 0.9f)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    p.orbPrimary.copy(alpha = (alphaScale * 1.15f).coerceAtMost(0.75f)),
                    p.orbPrimary.copy(alpha = alphaScale * 0.35f),
                    Color.Transparent,
                ),
                center = c1,
                radius = maxDim * 0.56f,
            ),
            radius = maxDim * 0.56f,
            center = c1,
        )

        // Orb 2: Secondary iris/violet prism (upper-right drift)
        val c2 = Offset(
            x = w * (0.82f + 0.12f * sin(phase * 1.1f)),
            y = h * (0.34f + 0.10f * cos(phase)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    p.orbSecondary.copy(alpha = (alphaScale * 1.05f).coerceAtMost(0.70f)),
                    p.orbSecondary.copy(alpha = alphaScale * 0.30f),
                    Color.Transparent,
                ),
                center = c2,
                radius = maxDim * 0.52f,
            ),
            radius = maxDim * 0.52f,
            center = c2,
        )

        // Orb 3: Tertiary emerald/teal caustic (lower-left drift)
        val c3 = Offset(
            x = w * (0.26f + 0.15f * sin(phase * 0.8f + 1.4f)),
            y = h * (0.78f + 0.08f * cos(phase * 1.2f)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    p.orbTertiary.copy(alpha = (alphaScale * 0.92f).coerceAtMost(0.60f)),
                    p.orbTertiary.copy(alpha = alphaScale * 0.22f),
                    Color.Transparent,
                ),
                center = c3,
                radius = maxDim * 0.48f,
            ),
            radius = maxDim * 0.48f,
            center = c3,
        )

        // Orb 4: Warm rose/accent specular bounce (lower-right drift)
        val c4 = Offset(
            x = w * (0.78f + 0.10f * cos(phase * 1.3f + 2.1f)),
            y = h * (0.84f + 0.07f * sin(phase * 0.7f)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    p.orbAccent.copy(alpha = (alphaScale * 0.70f).coerceAtMost(0.50f)),
                    Color.Transparent,
                ),
                center = c4,
                radius = maxDim * 0.40f,
            ),
            radius = maxDim * 0.40f,
            center = c4,
        )
    }
}
