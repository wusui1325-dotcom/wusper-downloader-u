package com.wusper.downloader.u.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wusper.downloader.u.model.LoginPlatform

/**
 * Crisp custom vector logos for major video platforms in the Login section of Settings.
 */
@Composable
fun PlatformBrandLogo(
    platform: LoginPlatform,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        when (platform) {
            LoginPlatform.YOUTUBE -> {
                // Rounded red play rectangle + white triangle
                drawRoundRect(
                    color = Color(0xFFFF0000),
                    topLeft = Offset(w * 0.06f, h * 0.17f),
                    size = Size(w * 0.88f, h * 0.66f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                )
                val tri = Path().apply {
                    moveTo(w * 0.41f, h * 0.34f)
                    lineTo(w * 0.41f, h * 0.66f)
                    lineTo(w * 0.67f, h * 0.50f)
                    close()
                }
                drawPath(tri, color = Color.White)
            }

            LoginPlatform.BILIBILI -> {
                // Iconic pink Bilibili TV frame + antennae + eyes
                val pink = Color(0xFFFB7299)
                val strokeW = w * 0.085f
                drawLine(
                    color = pink,
                    start = Offset(w * 0.30f, h * 0.14f),
                    end = Offset(w * 0.42f, h * 0.28f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = pink,
                    start = Offset(w * 0.70f, h * 0.14f),
                    end = Offset(w * 0.58f, h * 0.28f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round,
                )
                drawRoundRect(
                    color = pink,
                    topLeft = Offset(w * 0.12f, h * 0.28f),
                    size = Size(w * 0.76f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = Stroke(width = strokeW),
                )
                // Eyes
                drawLine(
                    color = pink,
                    start = Offset(w * 0.32f, h * 0.52f),
                    end = Offset(w * 0.40f, h * 0.60f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = pink,
                    start = Offset(w * 0.68f, h * 0.52f),
                    end = Offset(w * 0.60f, h * 0.60f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round,
                )
            }

            LoginPlatform.X_TWITTER -> {
                // Dark rounded badge + crisp X monogram
                drawRoundRect(
                    color = Color(0xFF141414),
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                )
                val sw = w * 0.08f
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.28f, h * 0.28f),
                    end = Offset(w * 0.72f, h * 0.72f),
                    strokeWidth = sw,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.72f, h * 0.28f),
                    end = Offset(w * 0.28f, h * 0.72f),
                    strokeWidth = sw,
                    cap = StrokeCap.Round,
                )
            }

            LoginPlatform.TIKTOK -> {
                // Dark badge + cyan/pink offset musical note
                drawRoundRect(
                    color = Color(0xFF111111),
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                )
                fun drawNote(dx: Float, dy: Float, color: Color) {
                    val sw = w * 0.085f
                    drawCircle(
                        color = color,
                        radius = w * 0.13f,
                        center = Offset(w * 0.42f + dx, h * 0.64f + dy),
                        style = Stroke(width = sw),
                    )
                    drawLine(
                        color = color,
                        start = Offset(w * 0.55f + dx, h * 0.64f + dy),
                        end = Offset(w * 0.55f + dx, h * 0.27f + dy),
                        strokeWidth = sw,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = color,
                        start = Offset(w * 0.55f + dx, h * 0.28f + dy),
                        end = Offset(w * 0.72f + dx, h * 0.36f + dy),
                        strokeWidth = sw,
                        cap = StrokeCap.Round,
                    )
                }
                drawNote(-w * 0.025f, -h * 0.02f, Color(0xFF25F4EE))
                drawNote(w * 0.025f, h * 0.02f, Color(0xFFFE2C55))
                drawNote(0f, 0f, Color.White)
            }

            LoginPlatform.INSTAGRAM -> {
                // Gradient-inspired vibrant magenta rounded camera frame
                val igColor = Color(0xFFE1306C)
                val sw = w * 0.08f
                drawRoundRect(
                    color = igColor,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                    style = Stroke(width = sw),
                )
                drawCircle(
                    color = igColor,
                    radius = w * 0.18f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = sw),
                )
                drawCircle(
                    color = igColor,
                    radius = w * 0.048f,
                    center = Offset(w * 0.70f, h * 0.30f),
                )
            }

            LoginPlatform.TWITCH -> {
                // Iconic purple speech-bubble polygon + two eyes
                val purple = Color(0xFF9146FF)
                val bubble = Path().apply {
                    moveTo(w * 0.20f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.62f)
                    lineTo(w * 0.68f, h * 0.78f)
                    lineTo(w * 0.52f, h * 0.78f)
                    lineTo(w * 0.38f, h * 0.88f)
                    lineTo(w * 0.38f, h * 0.78f)
                    lineTo(w * 0.20f, h * 0.78f)
                    close()
                }
                drawPath(bubble, color = purple)
                val sw = w * 0.075f
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.48f, h * 0.32f),
                    end = Offset(w * 0.48f, h * 0.52f),
                    strokeWidth = sw,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.66f, h * 0.32f),
                    end = Offset(w * 0.66f, h * 0.52f),
                    strokeWidth = sw,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
