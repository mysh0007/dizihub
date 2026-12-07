package com.mysh.dizihub.ui.components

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

enum class AppIcon {
    HOME, LATEST, SERIES, FAVORITE, HISTORY, SEARCH, SETTINGS,
    PLAY, INFO, PLUS, CHECK, CLOSE, BACK, TV
}

/** أيقونات خطية مرسومة بـ Canvas (بدون أي اعتماد خارجي) تدعم RTL وتعمل على التلفاز. */
@Composable
fun AppGlyph(
    icon: AppIcon,
    tint: Color,
    modifier: Modifier = Modifier,
    dimension: Dp = 22.dp,
    strokeWidth: Dp = 1.8.dp
) {
    Canvas(modifier.size(dimension)) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        val sw = strokeWidth.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun p(x: Float, y: Float) = Offset(w * x, h * y)

        when (icon) {
            AppIcon.HOME -> {
                val path = Path().apply {
                    moveTo(w * 0.12f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.88f, h * 0.50f)
                    moveTo(w * 0.22f, h * 0.46f)
                    lineTo(w * 0.22f, h * 0.86f)
                    lineTo(w * 0.78f, h * 0.86f)
                    lineTo(w * 0.78f, h * 0.46f)
                }
                drawPath(path, tint, style = stroke)
                drawRect(tint, topLeft = p(0.42f, 0.62f), size = Size(w * 0.16f, h * 0.24f), style = stroke)
            }

            AppIcon.LATEST -> {
                drawRoundRect(
                    color = tint,
                    topLeft = p(0.10f, 0.18f),
                    size = Size(w * 0.80f, h * 0.64f),
                    cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                    style = stroke
                )
                val tri = Path().apply {
                    moveTo(w * 0.42f, h * 0.36f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.42f, h * 0.64f)
                    close()
                }
                drawPath(tri, tint)
            }

            AppIcon.SERIES -> {
                val cell = Size(w * 0.32f, h * 0.32f)
                val r = CornerRadius(s * 0.10f, s * 0.10f)
                drawRoundRect(tint, p(0.12f, 0.14f), cell, r)
                drawRoundRect(tint, p(0.56f, 0.14f), cell, r)
                drawRoundRect(tint, p(0.12f, 0.56f), cell, r)
                drawRoundRect(tint, p(0.56f, 0.56f), cell, r, style = stroke)
            }

            AppIcon.FAVORITE -> {
                val path = Path().apply {
                    moveTo(w * 0.50f, h * 0.86f)
                    cubicTo(w * 0.06f, h * 0.56f, w * 0.14f, h * 0.14f, w * 0.50f, h * 0.32f)
                    cubicTo(w * 0.86f, h * 0.14f, w * 0.94f, h * 0.56f, w * 0.50f, h * 0.86f)
                    close()
                }
                drawPath(path, tint)
            }

            AppIcon.HISTORY -> {
                drawCircle(tint, radius = s * 0.38f, center = center, style = stroke)
                drawLine(tint, p(0.50f, 0.30f), p(0.50f, 0.52f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, p(0.50f, 0.52f), p(0.66f, 0.63f), strokeWidth = sw, cap = StrokeCap.Round)
            }

            AppIcon.SEARCH -> {
                drawCircle(tint, radius = s * 0.27f, center = p(0.44f, 0.44f), style = stroke)
                drawLine(tint, p(0.64f, 0.64f), p(0.86f, 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
            }

            AppIcon.SETTINGS -> {
                drawCircle(tint, radius = s * 0.16f, center = center, style = stroke)
                for (i in 0 until 8) {
                    val angle = Math.toRadians((i * 45).toDouble())
                    val cos = kotlin.math.cos(angle).toFloat()
                    val sin = kotlin.math.sin(angle).toFloat()
                    drawLine(
                        tint,
                        Offset(center.x + cos * s * 0.29f, center.y + sin * s * 0.29f),
                        Offset(center.x + cos * s * 0.41f, center.y + sin * s * 0.41f),
                        strokeWidth = sw,
                        cap = StrokeCap.Round
                    )
                }
            }

            AppIcon.PLAY -> {
                val tri = Path().apply {
                    moveTo(w * 0.32f, h * 0.20f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.32f, h * 0.80f)
                    close()
                }
                drawPath(tri, tint)
            }

            AppIcon.INFO -> {
                drawCircle(tint, radius = s * 0.38f, center = center, style = stroke)
                drawCircle(tint, radius = s * 0.05f, center = p(0.50f, 0.32f))
                drawLine(tint, p(0.50f, 0.46f), p(0.50f, 0.70f), strokeWidth = sw, cap = StrokeCap.Round)
            }

            AppIcon.PLUS -> {
                drawLine(tint, p(0.50f, 0.20f), p(0.50f, 0.80f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, p(0.20f, 0.50f), p(0.80f, 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
            }

            AppIcon.CHECK -> {
                val path = Path().apply {
                    moveTo(w * 0.20f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.74f)
                    lineTo(w * 0.80f, h * 0.28f)
                }
                drawPath(path, tint, style = stroke)
            }

            AppIcon.CLOSE -> {
                drawLine(tint, p(0.26f, 0.26f), p(0.74f, 0.74f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, p(0.74f, 0.26f), p(0.26f, 0.74f), strokeWidth = sw, cap = StrokeCap.Round)
            }

            AppIcon.BACK -> {
                drawLine(tint, p(0.82f, 0.50f), p(0.20f, 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, p(0.20f, 0.50f), p(0.44f, 0.26f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, p(0.20f, 0.50f), p(0.44f, 0.74f), strokeWidth = sw, cap = StrokeCap.Round)
            }

            AppIcon.TV -> {
                drawRoundRect(
                    color = tint,
                    topLeft = p(0.08f, 0.18f),
                    size = Size(w * 0.84f, h * 0.56f),
                    cornerRadius = CornerRadius(s * 0.12f, s * 0.12f),
                    style = stroke
                )
                drawLine(tint, p(0.36f, 0.86f), p(0.64f, 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, p(0.50f, 0.74f), p(0.50f, 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
            }
        }
    }
}
