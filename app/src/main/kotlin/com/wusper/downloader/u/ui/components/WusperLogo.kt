package com.wusper.downloader.u.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale

/**
 * Vector implementation of the uploaded Wusper Downloader App Logo (1000121732.jpg)
 * in a 108x108 normalized coordinate space, with separable Play Triangle and Downward Arrow.
 */
@Composable
fun WusperLogo(
    color: Color,
    modifier: Modifier = Modifier,
    arrowAlpha: Float = 1f,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 108f
        val sy = size.height / 108f
        val s = minOf(sx, sy)
        val dx = (size.width - 108f * s) * 0.5f
        val dy = (size.height - 108f * s) * 0.5f

        drawPlayTriangle(color = color, scale = s, offsetX = dx, offsetY = dy)
        if (arrowAlpha > 0.01f) {
            drawDownloadArrow(
                color = color.copy(alpha = color.alpha * arrowAlpha),
                scale = s,
                offsetX = dx,
                offsetY = dy,
            )
        }
    }
}

/**
 * Renders ONLY the downward arrow portion of the Wusper Logo,
 * used when the arrow detaches from the top-left logo and flies down to morph into the capsule.
 */
@Composable
fun WusperLogoArrowOnly(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        // Normalize arrow bounding box (x: 41.8..65.8 -> w=24, y: 49.4..81.7 -> h=32.3)
        val arrowW = 24f
        val arrowH = 32.3f
        val s = minOf(size.width / arrowW, size.height / arrowH)
        val dx = (size.width - arrowW * s) * 0.5f - 41.8f * s
        val dy = (size.height - arrowH * s) * 0.5f - 49.4f * s
        drawDownloadArrow(color = color, scale = s, offsetX = dx, offsetY = dy)
    }
}

private fun DrawScope.drawPlayTriangle(
    color: Color,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
) {
    fun x(v: Float) = offsetX + v * scale
    fun y(v: Float) = offsetY + v * scale

    val path = Path().apply {
        moveTo(x(37.5f), y(28.8f))
        cubicTo(x(37.5f), y(25.2f), x(41.3f), y(23.0f), x(44.4f), y(24.8f))
        lineTo(x(70.2f), y(40.0f))
        cubicTo(x(73.2f), y(41.8f), x(73.2f), y(46.2f), x(70.2f), y(48.0f))
        lineTo(x(59.4f), y(54.4f))
        lineTo(x(59.4f), y(44.6f))
        lineTo(x(48.2f), y(51.2f))
        lineTo(x(48.2f), y(61.0f))
        lineTo(x(44.4f), y(63.2f))
        cubicTo(x(41.3f), y(65.0f), x(37.5f), y(62.8f), x(37.5f), y(59.2f))
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawDownloadArrow(
    color: Color,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
) {
    fun x(v: Float) = offsetX + v * scale
    fun y(v: Float) = offsetY + v * scale

    val path = Path().apply {
        moveTo(x(50.9f), y(52.8f))
        lineTo(x(56.7f), y(49.4f))
        lineTo(x(56.7f), y(71.2f))
        lineTo(x(62.0f), y(65.9f))
        lineTo(x(65.8f), y(69.7f))
        lineTo(x(53.8f), y(81.7f))
        lineTo(x(41.8f), y(69.7f))
        lineTo(x(45.6f), y(65.9f))
        lineTo(x(50.9f), y(71.2f))
        close()
    }
    drawPath(path = path, color = color)
}
