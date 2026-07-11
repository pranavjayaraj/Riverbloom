package com.base.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

/**
 * Riverbloom design tokens + atoms used by the Reflect feature. Palette, shapes and the type
 * scale mirror the Riverbloom design exactly; the type scale is wired to this module's real
 * Lora ([RbFonts.Serif]) and Karla ([RbFonts.Sans]) variable fonts rather than system-font
 * stand-ins. Coral is reserved for the "try tonight" nudges and the "room to grow" accent.
 *
 * These live alongside the [RbColors]/[RbType] tokens (used by the Insights feature); both name
 * the same palette, kept as separate surfaces so each feature's screens read against the exact
 * token names their design was authored with.
 */

// ── Colours ───────────────────────────────────────────────────
object RiverbloomColors {
    val DeepTeal = Color(0xFF0F5257)
    val DeepTealDark = Color(0xFF0A3A3E)
    val SoftSage = Color(0xFF9FC0A9)
    val SageMist = Color(0xFFDCE8DF)
    val WarmOffWhite = Color(0xFFF7F5F0)
    val MutedCoral = Color(0xFFE8998D)
    val CoralWash = Color(0xFFF9E9E5)
    val InkSoft = Color(0xFF3B4A48)
    val InkFaint = Color(0xFF7A8A87)
    val Outline = Color(0xFFC9D4CD)
    val CoralText = Color(0xFFB25B4C)
    val CoralInk = Color(0xFF6E3A32)
    val SageStatInk = Color(0xFF265B54)
    val BarLight = Color(0xFFBFE0C6)
    val Surface = Color(0xFFFFFFFF)
    val OnTealSoft = Color(0xFFDCE8DF)
}

// ── Shapes ────────────────────────────────────────────────────
object RiverbloomShapes {
    val chip = RoundedCornerShape(percent = 50)
    val statTile = RoundedCornerShape(20.dp)
    val nudge = RoundedCornerShape(16.dp)
    val card = RoundedCornerShape(24.dp)
    val toggleTrack = RoundedCornerShape(23.dp)
    val toggleThumb = RoundedCornerShape(19.dp)
    val pill = RoundedCornerShape(percent = 50)
}

// ── Type scale ────────────────────────────────────────────────
object RiverbloomType {
    private val Serif = RbFonts.Serif   // Lora
    private val Sans = RbFonts.Sans     // Karla

    // Serif display / headline (Lora)
    val displayTitle = TextStyle(
        fontFamily = Serif, fontWeight = FontWeight.Medium,
        fontSize = 40.sp, lineHeight = 45.sp, letterSpacing = (-0.5).sp,
    )
    val headerTitle = TextStyle(
        fontFamily = Serif, fontWeight = FontWeight.Medium,
        fontSize = 30.sp, lineHeight = 34.5.sp,
    )
    val insightHeadline = TextStyle(
        fontFamily = Serif, fontWeight = FontWeight.Medium,
        fontSize = 22.sp, lineHeight = 27.5.sp,
    )
    val statusLine = TextStyle(
        fontFamily = Serif, fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Normal, fontSize = 22.sp,
    )

    // Sans (Karla)
    val brandEyebrow = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, letterSpacing = 2.4.sp,
    )
    val eyebrow = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, letterSpacing = 1.8.sp,
    )
    val body = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Normal,
        fontSize = 16.5.sp, lineHeight = 25.5.sp,
    )
    val cardBody = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 24.sp,
    )
    val nudgeBody = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 21.sp,
    )
    val caption = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp, lineHeight = 18.75.sp,
    )
    val tag = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold,
        fontSize = 12.sp, letterSpacing = 1.0.sp,
    )
    val statNumber = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 22.sp,
    )
    val statSub = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.5.sp,
    )
    val heroNumber = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 34.sp,
    )
    val cta = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = 0.2.sp,
    )
    val toggleOn = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 14.sp,
    )
    val toggleOff = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
    )
    val cardTitle = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 15.sp,
    )
    val deltaPill = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 15.sp,
    )
    val textButton = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
    )
    val barLabel = TextStyle(
        fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp,
    )
}

// ── Atoms ─────────────────────────────────────────────────────

/** A filled disc carrying the wave mark — the header badge on Welcome / Insights / Stats. */
@Composable
fun WaveBadge(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    discColor: Color = RiverbloomColors.DeepTeal,
    topColor: Color = RiverbloomColors.SoftSage,
    bottomColor: Color = RiverbloomColors.WarmOffWhite,
) {
    Box(
        modifier.size(size).clip(CircleShape).background(discColor),
        contentAlignment = Alignment.Center,
    ) {
        RiverbloomWave(
            modifier = Modifier.size(size * 0.5f),
            topColor = topColor,
            bottomColor = bottomColor,
        )
    }
}

/** A tracked, upper-case section eyebrow (e.g. "TUESDAY, JULY 7", "YOUR PROGRESS"). */
@Composable
fun SectionEyebrow(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = RiverbloomType.eyebrow,
) {
    BasicText(text = text.uppercase(), modifier = modifier, style = style.copy(color = color))
}

/** A rounded pill chip — the insight tag ("Compulsive checking"). */
@Composable
fun PillChip(
    text: String,
    textColor: Color,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .clip(RiverbloomShapes.chip)
            .background(background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        BasicText(
            text = text.uppercase(),
            style = RiverbloomType.tag.copy(color = textColor),
        )
    }
}

// ── Canvas icons ──────────────────────────────────────────────

private const val RB_GRID = 24f
private fun DrawScope.rbUnit(): Float = size.minDimension / RB_GRID

/**
 * The Riverbloom wave mark — two stacked sine strokes (sage over off-white by default),
 * drawn on the design's 40×34 aspect. Sampled from an actual sine so it reads cleanly at any
 * size.
 */
@Composable
fun RiverbloomWave(
    modifier: Modifier = Modifier,
    topColor: Color = RiverbloomColors.SoftSage,
    bottomColor: Color = RiverbloomColors.WarmOffWhite,
) {
    Canvas(modifier) {
        val stroke = Stroke(size.height * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        wavePath(size, baselineFraction = 0.34f).let { drawPath(it, topColor, style = stroke) }
        wavePath(size, baselineFraction = 0.66f).let { drawPath(it, bottomColor, style = stroke) }
    }
}

private fun wavePath(size: Size, baselineFraction: Float): Path {
    val baseline = size.height * baselineFraction
    val amplitude = size.height * 0.13f
    val inset = size.width * 0.05f
    val span = size.width - inset * 2
    val k = (2 * Math.PI * 2 / span).toFloat() // two full humps across the width
    return Path().apply {
        var x = 0f
        val step = span / 48f
        while (x <= span) {
            val y = baseline + amplitude * sin(x * k)
            if (x == 0f) moveTo(inset + x, y) else lineTo(inset + x, y)
            x += step
        }
    }
}

/** Shield — the "why usage access?" mark. */
@Composable
fun ShieldIcon(modifier: Modifier = Modifier, tint: Color = RiverbloomColors.DeepTeal) {
    Canvas(modifier) {
        val u = rbUnit()
        val stroke = Stroke(2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(12f * u, 3f * u)
            lineTo(4f * u, 7f * u)
            lineTo(4f * u, 12f * u)
            cubicTo(4f * u, 17f * u, 7.4f * u, 20.4f * u, 12f * u, 21f * u)
            cubicTo(16.6f * u, 20.4f * u, 20f * u, 17f * u, 20f * u, 12f * u)
            lineTo(20f * u, 7f * u)
            close()
        }
        drawPath(path, tint, style = stroke)
    }
}

/** Rotate-counter-clockwise — "reflect again". */
@Composable
fun RefreshIcon(modifier: Modifier = Modifier, tint: Color = RiverbloomColors.DeepTeal) {
    Canvas(modifier) {
        val u = rbUnit()
        val stroke = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val arc = Path().apply {
            // ~300° arc leaving a gap at the top-right, matching the mockup's rotate glyph.
            addArc(
                Rect(left = 3f * u, top = 3f * u, right = 21f * u, bottom = 21f * u),
                startAngleDegrees = -60f, sweepAngleDegrees = 300f,
            )
        }
        drawPath(arc, tint, style = stroke)
        // Arrow head at the arc's open end (top).
        val head = Path().apply {
            moveTo(21f * u, 3f * u)
            lineTo(21f * u, 9f * u)
            lineTo(15f * u, 9f * u)
        }
        drawPath(head, tint, style = stroke)
    }
}

/** Trending-up — "what's improving". */
@Composable
fun TrendingUpIcon(modifier: Modifier = Modifier, tint: Color = RiverbloomColors.DeepTealDark) {
    Canvas(modifier) {
        val u = rbUnit()
        val stroke = Stroke(2.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val line = Path().apply {
            moveTo(3f * u, 17f * u)
            lineTo(9f * u, 11f * u)
            lineTo(13f * u, 15f * u)
            lineTo(21f * u, 7f * u)
        }
        drawPath(line, tint, style = stroke)
        val head = Path().apply {
            moveTo(15f * u, 7f * u)
            lineTo(21f * u, 7f * u)
            lineTo(21f * u, 13f * u)
        }
        drawPath(head, tint, style = stroke)
    }
}

/** Clock — "room to grow". (`Rb` prefix avoids clashing with the App/Pausible [ClockIcon].) */
@Composable
fun RbClockIcon(modifier: Modifier = Modifier, tint: Color = RiverbloomColors.CoralText) {
    Canvas(modifier) {
        val u = rbUnit()
        val stroke = Stroke(2.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(tint, radius = 8f * u, center = Offset(12f * u, 13f * u), style = stroke)
        val hands = Path().apply {
            moveTo(12f * u, 8f * u)
            lineTo(12f * u, 13f * u)
            lineTo(15.5f * u, 15f * u)
        }
        drawPath(hands, tint, style = stroke)
    }
}
