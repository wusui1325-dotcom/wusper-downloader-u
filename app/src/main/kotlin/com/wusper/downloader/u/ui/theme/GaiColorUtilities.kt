package com.wusper.downloader.u.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class GaiHueTint {
    Blue,
    Red,
    Yellow,
    Green,
}

@Immutable
data class GaiTintColors(
    val background: Color,
    val ink: Color,
    val dot: Color,
)

fun GaiColorTokens.tint(hue: GaiHueTint): GaiTintColors = when (hue) {
    GaiHueTint.Blue -> GaiTintColors(hueBlueBg, hueBlueInk, GaiEnergySpectrum.Blue)
    GaiHueTint.Red -> GaiTintColors(hueRedBg, hueRedInk, GaiEnergySpectrum.Coral)
    GaiHueTint.Yellow -> GaiTintColors(hueYellowBg, hueYellowInk, GaiEnergySpectrum.Yellow)
    GaiHueTint.Green -> GaiTintColors(hueGreenBg, hueGreenInk, GaiEnergySpectrum.Mint)
}

enum class GaiBadgeVariant {
    Ok,
    Warn,
    Error,
    Blue,
}

@Immutable
data class GaiBadgeColors(
    val background: Color,
    val ink: Color,
)

fun GaiColorTokens.badgeColors(variant: GaiBadgeVariant): GaiBadgeColors = when (variant) {
    GaiBadgeVariant.Ok -> GaiBadgeColors(okBg, ok)
    GaiBadgeVariant.Warn -> GaiBadgeColors(warnBg, warn)
    GaiBadgeVariant.Error -> GaiBadgeColors(errorBg, error)
    GaiBadgeVariant.Blue -> GaiBadgeColors(hueBlueBg, hueBlueInk)
}

object GaiSignatureGradients {
    fun sparkBrand(start: Offset = Offset.Zero, end: Offset = Offset.Infinite): Brush =
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to GaiEnergySpectrum.Blue,
                0.5f to GaiEnergySpectrum.Sky,
                1.0f to GaiEnergySpectrum.Periwinkle,
            ),
            start = start,
            end = end,
        )

    fun energyLinear(): Brush = Brush.horizontalGradient(
        colorStops = GaiEnergySpectrum.linearStops,
    )
}

@Composable
fun GaiStatusBadge(
    text: String,
    variant: GaiBadgeVariant,
    modifier: Modifier = Modifier,
) {
    val palette = GaiTheme.colors.badgeColors(variant)
    Row(
        modifier = modifier
            .height(28.dp)
            .clip(GaiRadii.PillShape)
            .background(palette.background)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(
            text = text,
            style = GaiTheme.typography.badge.copy(color = palette.ink),
        )
    }
}

@Composable
fun GaiEnergyDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
fun GaiEnergyBar(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(GaiRadii.PillShape)
            .background(GaiSignatureGradients.energyLinear()),
    )
}
