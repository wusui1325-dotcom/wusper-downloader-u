package com.wusper.downloader.u.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wusper.downloader.u.model.CustomThemeColors

enum class GaiThemeMode(val value: String) {
    Light("light"),
    Dark("dark"),
}

@Immutable
data class GaiComposerShadowSpec(
    val offsetX: Dp,
    val offsetY: Dp,
    val blurRadius: Dp,
    val color: Color,
)

@Immutable
data class GaiHaloTokens(
    val opacityIdle: Float,
    val opacityListen: Float,
    val opacityThink: Float,
    val blur: Dp,
    val shadowComposer: GaiComposerShadowSpec,
)

@Immutable
data class GaiLobeGradientSpec(
    val centerColor: Color,
    val midColor: Color,
    val midStop: Float,
    val edgeStop: Float,
)

@Immutable
data class GaiEnergyLobeColors(
    val blue: GaiLobeGradientSpec,
    val violet: GaiLobeGradientSpec,
    val warm: GaiLobeGradientSpec,
)

@Immutable
data class GaiColorTokens(
    val bgApp: Color,
    val bgSidebar: Color,
    val bgSurface: Color,
    val bgSurfaceHover: Color,
    val bgInput: Color,
    val bgUserBubble: Color,
    val bgTray: Color,
    val bgTrayCard: Color,
    val bgPanel: Color,

    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val inkOnAccent: Color,
    val blueInk: Color,

    val lineWhisper: Color,
    val outline: Color,
    val outlineStrong: Color,

    val accentBlue: Color,
    val accentBlueHover: Color,
    val cobaltBg: Color,
    val cobaltInk: Color,

    val ok: Color,
    val okBg: Color,
    val warn: Color,
    val warnBg: Color,
    val error: Color,
    val errorBg: Color,

    val hueBlueBg: Color,
    val hueBlueInk: Color,
    val hueRedBg: Color,
    val hueRedInk: Color,
    val hueYellowBg: Color,
    val hueYellowInk: Color,
    val hueGreenBg: Color,
    val hueGreenInk: Color,
)

object GaiEnergySpectrum {
    val Blue: Color = Color(0xFF2B7FFF)
    val Sky: Color = Color(0xFF3CC8FF)
    val Mint: Color = Color(0xFF32D583)
    val Yellow: Color = Color(0xFFFEC802)
    val Coral: Color = Color(0xFFFC4C4E)
    val Rose: Color = Color(0xFFFE649D)
    val Periwinkle: Color = Color(0xFF8296FF)

    val conicStops: Array<Pair<Float, Color>> = arrayOf(
        0f / 360f to Blue,
        65f / 360f to Sky,
        120f / 360f to Mint,
        175f / 360f to Yellow,
        228f / 360f to Coral,
        272f / 360f to Rose,
        318f / 360f to Periwinkle,
        1f to Blue,
    )

    val linearStops: Array<Pair<Float, Color>> = arrayOf(
        0.00f to Blue,
        0.18f to Sky,
        0.34f to Mint,
        0.50f to Yellow,
        0.66f to Coral,
        0.82f to Rose,
        1.00f to Periwinkle,
    )
}

val CreamWhiteCanvas = Color(0xFFFAF6EE)
val ColdFirGreyCanvas = Color(0xFF1B2120)

val GaiLightColors = GaiColorTokens(
    bgApp = CreamWhiteCanvas,
    bgSidebar = Color(0xFFF3EFE6),
    bgSurface = Color(0xFFEDE8DE),
    bgSurfaceHover = Color(0xFFE3DDD1),
    bgInput = Color(0xFFFFFDF9),
    bgUserBubble = Color(0xFFEEEAE0),
    bgTray = Color(0xFFF4F0E7).copy(alpha = 0.90f),
    bgTrayCard = Color(0xFFFFFDF9),
    bgPanel = Color(0xFFF6F2EA),

    inkPrimary = Color(0xFF1F1F1F),
    inkSecondary = Color(0xFF5F6368),
    inkTertiary = Color(0xFF8C919B),
    inkOnAccent = Color(0xFF07223A),
    blueInk = Color(0xFF0A4B78),

    lineWhisper = Color(0xFF1F1F1F).copy(alpha = 0.06f),
    outline = Color(0xFF1F1F1F).copy(alpha = 0.14f),
    outlineStrong = Color(0xFF1F1F1F).copy(alpha = 0.18f),

    accentBlue = Color(0xFFDBF1FF),
    accentBlueHover = Color(0xFFC6E8FF),
    cobaltBg = Color(0xFFDBF1FF),
    cobaltInk = Color(0xFF07223A),

    ok = Color(0xFF1B8F53),
    okBg = Color(0xFF1B8F53).copy(alpha = 0.12f),
    warn = Color(0xFFB45309),
    warnBg = Color(0xFFFEC802).copy(alpha = 0.16f),
    error = Color(0xFFE53935),
    errorBg = Color(0xFFE53935).copy(alpha = 0.10f),

    hueBlueBg = Color(0xFFDBF1FF),
    hueBlueInk = Color(0xFF07223A),
    hueRedBg = Color(0xFFFC4C4E).copy(alpha = 0.10f),
    hueRedInk = Color(0xFFC8282B),
    hueYellowBg = Color(0xFFFEC802).copy(alpha = 0.16f),
    hueYellowInk = Color(0xFF9A6700),
    hueGreenBg = Color(0xFF32D583).copy(alpha = 0.13f),
    hueGreenInk = Color(0xFF137A47),
)

val GaiDarkColors = GaiColorTokens(
    bgApp = ColdFirGreyCanvas,
    bgSidebar = Color(0xFF151A19),
    bgSurface = Color(0xFF252D2C),
    bgSurfaceHover = Color(0xFF2F3938),
    bgInput = Color(0xFF171D1C),
    bgUserBubble = Color(0xFF232B2A),
    bgTray = Color(0xFF212827).copy(alpha = 0.88f),
    bgTrayCard = Color(0xFF181E1D),
    bgPanel = Color(0xFF1F2625),

    inkPrimary = Color(0xFFF2F3F5),
    inkSecondary = Color(0xFF9CA3AF),
    inkTertiary = Color(0xFF6B7280),
    inkOnAccent = Color(0xFFD9E0F2),
    blueInk = Color(0xFFB8D2FF),

    lineWhisper = Color(0xFFFFFFFF).copy(alpha = 0.07f),
    outline = Color(0xFFFFFFFF).copy(alpha = 0.14f),
    outlineStrong = Color(0xFFFFFFFF).copy(alpha = 0.20f),

    accentBlue = Color(0xFF192967),
    accentBlueHover = Color(0xFF25397D),
    cobaltBg = Color(0xFF192967),
    cobaltInk = Color(0xFFD9E0F2),

    ok = Color(0xFF32D583),
    okBg = Color(0xFF32D583).copy(alpha = 0.15f),
    warn = Color(0xFFFCD34D),
    warnBg = Color(0xFFFCD34D).copy(alpha = 0.15f),
    error = Color(0xFFFF6B6B),
    errorBg = Color(0xFFFF6B6B).copy(alpha = 0.15f),

    hueBlueBg = Color(0xFF192967),
    hueBlueInk = Color(0xFFD9E0F2),
    hueRedBg = Color(0xFFFE649D).copy(alpha = 0.15f),
    hueRedInk = Color(0xFFFF9EC2),
    hueYellowBg = Color(0xFFFEC802).copy(alpha = 0.15f),
    hueYellowInk = Color(0xFFFFD859),
    hueGreenBg = Color(0xFF32D583).copy(alpha = 0.15f),
    hueGreenInk = Color(0xFF6CE9A6),
)

val GaiLightHalo = GaiHaloTokens(
    opacityIdle = 0.52f,
    opacityListen = 0.74f,
    opacityThink = 0.94f,
    blur = 30.dp,
    shadowComposer = GaiComposerShadowSpec(
        offsetX = 0.dp,
        offsetY = 2.dp,
        blurRadius = 12.dp,
        color = Color(0xFF1F1F1F).copy(alpha = 0.045f),
    ),
)

val GaiDarkHalo = GaiHaloTokens(
    opacityIdle = 0.62f,
    opacityListen = 0.84f,
    opacityThink = 1.0f,
    blur = 34.dp,
    shadowComposer = GaiComposerShadowSpec(
        offsetX = 0.dp,
        offsetY = 10.dp,
        blurRadius = 34.dp,
        color = Color(0xFF000000).copy(alpha = 0.68f),
    ),
)

val GaiLightLobes = GaiEnergyLobeColors(
    blue = GaiLobeGradientSpec(
        centerColor = Color(0xFF3CC8FF).copy(alpha = 0.52f),
        midColor = Color(0xFF2B7FFF).copy(alpha = 0.30f),
        midStop = 0.48f,
        edgeStop = 0.74f,
    ),
    violet = GaiLobeGradientSpec(
        centerColor = Color(0xFF8296FF).copy(alpha = 0.50f),
        midColor = Color(0xFFFE649D).copy(alpha = 0.26f),
        midStop = 0.52f,
        edgeStop = 0.74f,
    ),
    warm = GaiLobeGradientSpec(
        centerColor = Color(0xFF32D583).copy(alpha = 0.36f),
        midColor = Color(0xFFFEC802).copy(alpha = 0.24f),
        midStop = 0.48f,
        edgeStop = 0.72f,
    ),
)

val GaiDarkLobes = GaiEnergyLobeColors(
    blue = GaiLobeGradientSpec(
        centerColor = Color(0xFF32B9FF).copy(alpha = 0.36f),
        midColor = Color(0xFF2B7FFF).copy(alpha = 0.22f),
        midStop = 0.50f,
        edgeStop = 0.74f,
    ),
    violet = GaiLobeGradientSpec(
        centerColor = Color(0xFF8291FF).copy(alpha = 0.32f),
        midColor = Color(0xFFFE5F95).copy(alpha = 0.24f),
        midStop = 0.52f,
        edgeStop = 0.74f,
    ),
    warm = GaiLobeGradientSpec(
        centerColor = Color(0xFF2ED57D).copy(alpha = 0.28f),
        midColor = Color(0xFFFEC414).copy(alpha = 0.20f),
        midStop = 0.50f,
        edgeStop = 0.74f,
    ),
)

object GaiRadii {
    val SwatchInner: Dp = 12.dp
    val IconBadge: Dp = 14.dp
    val Input: Dp = 16.dp
    val SourceCard: Dp = 16.dp
    val StatCell: Dp = 16.dp
    val MonoOut: Dp = 16.dp
    val TrayItem: Dp = 18.dp
    val HueCard: Dp = 18.dp
    val Md: Dp = 22.dp
    val Card: Dp = 22.dp
    val Panel: Dp = 24.dp
    val SourceTray: Dp = 24.dp
    val Tray: Dp = 26.dp
    val Lg: Dp = 28.dp
    val Composer: Dp = 28.dp
    val HaloInner: Dp = 30.dp
    val HaloOuter: Dp = 36.dp
    val Pill: Dp = 9999.dp

    val InputShape = RoundedCornerShape(Input)
    val IconBadgeShape = RoundedCornerShape(IconBadge)
    val TrayItemShape = RoundedCornerShape(TrayItem)
    val PanelShape = RoundedCornerShape(Panel)
    val TrayShape = RoundedCornerShape(Tray)
    val ComposerShape = RoundedCornerShape(Composer)
    val PillShape = RoundedCornerShape(Pill)
}

object GaiMotion {
    val EaseCalm = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val EaseSpring = CubicBezierEasing(0.34f, 1.35f, 0.64f, 1.0f)

    const val ThemeTransitionMs = 420
    const val FieldStateTransitionMs = 700
    const val HaloOuterTransitionMs = 500
    const val HaloInnerTransitionMs = 420
    const val SidebarCollapseMs = 320
}

@Immutable
data class GaiTypography(
    val fontFamily: FontFamily = FontFamily.SansSerif,
    val monoFontFamily: FontFamily = FontFamily.Monospace,
) {
    val heroTitle: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            letterSpacing = (-0.028).em,
            lineHeight = 44.sp,
        )

    val heading1: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 30.sp,
            letterSpacing = (-0.024).em,
            lineHeight = 38.sp,
        )

    val heading2: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.4.sp,
            letterSpacing = (-0.02).em,
            lineHeight = 26.sp,
        )

    val heading3: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            letterSpacing = (-0.024).em,
            lineHeight = 24.sp,
        )

    val kicker: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.48.sp,
            letterSpacing = 0.08.em,
        )

    val lead: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.2.sp,
            lineHeight = 24.32.sp,
        )

    val body: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        )

    val button: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.4.sp,
        )

    val chip: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.12.sp,
        )

    val label: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.8.sp,
        )

    val badge: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.48.sp,
        )

    val monoOut: TextStyle
        get() = TextStyle(
            fontFamily = monoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.2.sp,
            lineHeight = 20.sp,
        )

    val statCaption: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.16.sp,
        )

    val toast: TextStyle
        get() = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.6.sp,
        )
}

val LocalGaiColors = staticCompositionLocalOf { GaiLightColors }
val LocalGaiHalo = staticCompositionLocalOf { GaiLightHalo }
val LocalGaiLobes = staticCompositionLocalOf { GaiLightLobes }
val LocalGaiTypography = staticCompositionLocalOf { GaiTypography() }
val LocalGaiThemeMode = staticCompositionLocalOf { GaiThemeMode.Light }
val LocalGaiReducedMotion = staticCompositionLocalOf { false }
val LocalGaiCustomHaloTint = staticCompositionLocalOf<Color?> { null }

object GaiTheme {
    val colors: GaiColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiColors.current

    val halo: GaiHaloTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiHalo.current

    val lobes: GaiEnergyLobeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiLobes.current

    val typography: GaiTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiTypography.current

    val themeMode: GaiThemeMode
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiThemeMode.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiReducedMotion.current

    val customHaloTint: Color?
        @Composable
        @ReadOnlyComposable
        get() = LocalGaiCustomHaloTint.current
}

fun applyCustomThemeColors(base: GaiColorTokens, custom: CustomThemeColors): GaiColorTokens {
    val bgSidebar = custom.bgSidebar?.let { Color(it) } ?: base.bgSidebar
    val bgSurface = custom.bgSurface?.let { Color(it) } ?: base.bgSurface
    val bgInput = custom.bgInput?.let { Color(it) } ?: base.bgInput
    val bgPanel = custom.bgPanel?.let { Color(it) } ?: base.bgPanel
    val accentBlue = custom.accentBlue?.let { Color(it) } ?: base.accentBlue
    val inkPrimary = custom.inkPrimary?.let { Color(it) } ?: base.inkPrimary
    val inkSecondary = custom.inkSecondary?.let { Color(it) } ?: base.inkSecondary

    val resolvedBgApp = custom.bgApp?.let { Color(it) } ?: base.bgApp
    val resolvedInkOnAccent = if (custom.accentBlue != null) {
        if (accentBlue.luminance() > 0.5f) Color(0xFF0A1C2E) else Color(0xFFF2F6FF)
    } else base.inkOnAccent

    return base.copy(
        bgApp = resolvedBgApp,
        bgSidebar = bgSidebar,
        bgSurface = bgSurface,
        bgSurfaceHover = if (custom.bgSurface != null) bgSurface.copy(alpha = 0.85f) else base.bgSurfaceHover,
        bgInput = bgInput,
        bgTrayCard = if (custom.bgInput != null) bgInput else base.bgTrayCard,
        bgPanel = bgPanel,
        accentBlue = accentBlue,
        accentBlueHover = if (custom.accentBlue != null) accentBlue.copy(alpha = 0.88f) else base.accentBlueHover,
        cobaltBg = accentBlue,
        cobaltInk = resolvedInkOnAccent,
        inkOnAccent = resolvedInkOnAccent,
        inkPrimary = inkPrimary,
        inkSecondary = inkSecondary,
        hueBlueBg = accentBlue,
        hueBlueInk = resolvedInkOnAccent,
    )
}

@Composable
fun GaiTheme(
    themeMode: GaiThemeMode = GaiThemeMode.Light,
    customColors: CustomThemeColors = CustomThemeColors(),
    fontFamily: FontFamily = FontFamily.SansSerif,
    monoFontFamily: FontFamily = FontFamily.Monospace,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseColors = if (themeMode == GaiThemeMode.Dark) GaiDarkColors else GaiLightColors
    val targetColors = applyCustomThemeColors(baseColors, customColors)
    val halo = if (themeMode == GaiThemeMode.Dark) GaiDarkHalo else GaiLightHalo
    val lobes = if (themeMode == GaiThemeMode.Dark) GaiDarkLobes else GaiLightLobes
    val customHaloTint = customColors.haloPrimary?.let { Color(it) }

    val animSpec = tween<Color>(
        durationMillis = if (reducedMotion) 0 else GaiMotion.ThemeTransitionMs,
        easing = GaiMotion.EaseCalm,
    )
    val animatedBgApp = animateColorAsState(targetColors.bgApp, animSpec, label = "gaiBgApp").value
    val animatedInkPrimary = animateColorAsState(targetColors.inkPrimary, animSpec, label = "gaiInkPrimary").value
    val animatedBgSidebar = animateColorAsState(targetColors.bgSidebar, animSpec, label = "gaiBgSidebar").value

    val resolvedColors = targetColors.copy(
        bgApp = animatedBgApp,
        inkPrimary = animatedInkPrimary,
        bgSidebar = animatedBgSidebar,
    )

    val typography = GaiTypography(
        fontFamily = fontFamily,
        monoFontFamily = monoFontFamily,
    )

    CompositionLocalProvider(
        LocalGaiColors provides resolvedColors,
        LocalGaiHalo provides halo,
        LocalGaiLobes provides lobes,
        LocalGaiTypography provides typography,
        LocalGaiThemeMode provides themeMode,
        LocalGaiReducedMotion provides reducedMotion,
        LocalGaiCustomHaloTint provides customHaloTint,
        content = content,
    )
}
