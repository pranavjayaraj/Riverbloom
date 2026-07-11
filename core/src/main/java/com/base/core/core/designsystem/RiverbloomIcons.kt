package com.base.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Canvas icons mirroring the inline SVGs in the Riverbloom design doc — kept
 * dependency-free (no material-icons) and tinted per-usage.
 */

private const val G = 24f

private inline fun DrawScope.grid(block: (unit: Float, p: (Float, Float) -> Offset) -> Unit) {
    val unit = size.minDimension / G
    block(unit) { x, y -> Offset(x * unit, y * unit) }
}

/**
 * The Riverbloom wave mark — two stacked ripple lines. On a 40×34 grid,
 * rendered here across the full width with two tinted strokes.
 */
@Composable
fun RbWaveMark(
    modifier: Modifier = Modifier,
    topTint: Color = RbColors.sage,
    bottomTint: Color = RbColors.surface,
    strokeWidthFactor: Float = 0.09f,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * strokeWidthFactor
        fun wave(baseY: Float): Path = Path().apply {
            val amp = h * 0.11f
            moveTo(w * 0.05f, baseY)
            var x = 0.05f
            var up = true
            while (x < 0.95f) {
                val nx = (x + 0.30f).coerceAtMost(1.0f)
                val midX = (x + nx) / 2f
                val cy = baseY + (if (up) -amp else amp) * 2f
                cubicTo(
                    w * ((x + midX) / 2f), baseY + (if (up) -amp else amp) * 2f,
                    w * ((midX + nx) / 2f), baseY + (if (up) -amp else amp) * 2f,
                    w * nx, baseY,
                )
                x = nx
                up = !up
            }
        }
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(wave(h * 0.36f), topTint, style = stroke)
        drawPath(wave(h * 0.68f), bottomTint, style = stroke)
    }
}

/** Shield — "Why usage access?" explainer. */
@Composable
fun RbShieldIcon(modifier: Modifier = Modifier, tint: Color = RbColors.primary) {
    Canvas(modifier) {
        grid { unit, p ->
            val path = Path().apply {
                moveTo(p(12f, 3f).x, p(12f, 3f).y)
                lineTo(p(4f, 7f).x, p(4f, 7f).y)
                lineTo(p(4f, 12f).x, p(4f, 12f).y)
                cubicTo(p(4f, 17f).x, p(4f, 17f).y, p(7.4f, 20.4f).x, p(7.4f, 20.4f).y, p(12f, 21f).x, p(12f, 21f).y)
                cubicTo(p(16.6f, 20.4f).x, p(16.6f, 20.4f).y, p(20f, 17f).x, p(20f, 17f).y, p(20f, 12f).x, p(20f, 12f).y)
                lineTo(p(20f, 7f).x, p(20f, 7f).y)
                close()
            }
            drawPath(path, tint, style = Stroke(2f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** Hamburger menu. */
@Composable
fun RbMenuIcon(modifier: Modifier = Modifier, tint: Color = RbColors.surface) {
    Canvas(modifier) {
        grid { unit, p ->
            val sw = 2.2f * unit
            drawLine(tint, p(4f, 7f), p(20f, 7f), sw, StrokeCap.Round)
            drawLine(tint, p(4f, 12f), p(20f, 12f), sw, StrokeCap.Round)
            drawLine(tint, p(4f, 17f), p(20f, 17f), sw, StrokeCap.Round)
        }
    }
}

/** Circular refresh arrow — "reflect again". */
@Composable
fun RbRefreshIcon(modifier: Modifier = Modifier, tint: Color = RbColors.primary) {
    Canvas(modifier) {
        grid { unit, p ->
            val sw = 2.2f * unit
            val arc = Path().apply {
                // M21 12 a9 9 0 1 1 -2.6 -6.4  (open ring)
                moveTo(p(21f, 12f).x, p(21f, 12f).y)
                cubicTo(p(21f, 6.5f).x, p(21f, 6.5f).y, p(16.5f, 3f).x, p(16.5f, 3f).y, p(12f, 3f).x, p(12f, 3f).y)
                cubicTo(p(7f, 3f).x, p(7f, 3f).y, p(3f, 7f).x, p(3f, 7f).y, p(3f, 12f).x, p(3f, 12f).y)
                cubicTo(p(3f, 17f).x, p(3f, 17f).y, p(7f, 21f).x, p(7f, 21f).y, p(12f, 21f).x, p(12f, 21f).y)
                cubicTo(p(15.5f, 21f).x, p(15.5f, 21f).y, p(18.4f, 19f).x, p(18.4f, 19f).y, p(19.8f, 16f).x, p(19.8f, 16f).y)
            }
            drawPath(arc, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // arrow head: M21 3v6h-6
            val head = Path().apply {
                moveTo(p(21f, 3f).x, p(21f, 3f).y)
                lineTo(p(21f, 9f).x, p(21f, 9f).y)
                lineTo(p(15f, 9f).x, p(15f, 9f).y)
            }
            drawPath(head, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** Bottom-nav "Today" — document with lines. */
@Composable
fun RbTodayIcon(modifier: Modifier = Modifier, tint: Color = RbColors.navIdle) {
    Canvas(modifier) {
        grid { unit, p ->
            val sw = 1.9f * unit
            val body = Path().apply {
                moveTo(p(5f, 3f).x, p(5f, 3f).y)
                lineTo(p(15f, 3f).x, p(15f, 3f).y)
                lineTo(p(20f, 8f).x, p(20f, 8f).y)
                lineTo(p(20f, 21f).x, p(20f, 21f).y)
                lineTo(p(5f, 21f).x, p(5f, 21f).y)
                close()
            }
            drawPath(body, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(tint, p(9f, 8f), p(14f, 8f), sw, StrokeCap.Round)
            drawLine(tint, p(9f, 12f), p(15f, 12f), sw, StrokeCap.Round)
            drawLine(tint, p(9f, 16f), p(13f, 16f), sw, StrokeCap.Round)
        }
    }
}

/** Bottom-nav "Insights" — three rising bars. */
@Composable
fun RbInsightsNavIcon(modifier: Modifier = Modifier, tint: Color = RbColors.navIdle) {
    Canvas(modifier) {
        grid { unit, p ->
            val sw = 2.1f * unit
            drawLine(tint, p(7f, 18f), p(7f, 15f), sw, StrokeCap.Round)
            drawLine(tint, p(12f, 18f), p(12f, 10f), sw, StrokeCap.Round)
            drawLine(tint, p(17f, 18f), p(17f, 6f), sw, StrokeCap.Round)
        }
    }
}

/** Bottom-nav "Trends" — two soft waves. */
@Composable
fun RbTrendsIcon(modifier: Modifier = Modifier, tint: Color = RbColors.navIdle) {
    Canvas(modifier) {
        grid { unit, p ->
            val sw = 1.9f * unit
            fun wave(baseY: Float, alpha: Float) {
                val path = Path().apply {
                    moveTo(p(3f, baseY).x, p(3f, baseY).y)
                    cubicTo(p(6f, baseY - 5f).x, p(6f, baseY - 5f).y, p(9f, baseY - 5f).x, p(9f, baseY - 5f).y, p(12f, baseY).x, p(12f, baseY).y)
                    cubicTo(p(15f, baseY + 5f).x, p(15f, baseY + 5f).y, p(18f, baseY + 5f).x, p(18f, baseY + 5f).y, p(21f, baseY).x, p(21f, baseY).y)
                }
                drawPath(path, tint.copy(alpha = alpha), style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            wave(14f, 1f)
            wave(8f, 0.5f)
        }
    }
}
