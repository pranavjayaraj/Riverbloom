package com.base.feature.stories.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A Spotify-Wrapped-style animated illustration for one day of the reel. Renders a pulsing halo,
 * a month dial highlighting the story's month, and a central vibe illustration — either the
 * AI-generated [imageBitmap] when available, or a procedural cartoon keyed off [vibe].
 */
@Composable
fun ProceduralBananaArt(
    vibe: String,
    modifier: Modifier = Modifier,
    dateString: String? = null,
    imageBitmap: ImageBitmap? = null,
    isAnalyzing: Boolean = false,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wrapped_banana_art")

    val rotationState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slow_rotation",
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float",
    )

    val highlightMonth = remember(dateString) {
        try {
            if (dateString.isNullOrBlank()) {
                "JUL"
            } else {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val parsedDate = parser.parse(dateString)
                if (parsedDate != null) {
                    val cal = Calendar.getInstance()
                    cal.time = parsedDate
                    when (cal.get(Calendar.MONTH)) {
                        Calendar.JANUARY -> "JAN"
                        Calendar.FEBRUARY -> "FEB"
                        Calendar.MARCH -> "MAR"
                        Calendar.APRIL -> "APR"
                        Calendar.MAY -> "MAY"
                        Calendar.JUNE -> "JUN"
                        Calendar.JULY -> "JUL"
                        Calendar.AUGUST -> "AUG"
                        Calendar.SEPTEMBER -> "SEP"
                        Calendar.OCTOBER -> "OCT"
                        Calendar.NOVEMBER -> "NOV"
                        Calendar.DECEMBER -> "DEC"
                        else -> "JUL"
                    }
                } else {
                    "JUL"
                }
            }
        } catch (e: Exception) {
            "JUL"
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f
        val baseRadius = size.minDimension * 0.38f

        val (bgBrush, haloColors, dialAccent) = when (vibe) {
            "rocket" -> Triple(
                Brush.verticalGradient(listOf(Color(0xFFFF3D68), Color(0xFFFF5E3A), Color(0xFFFF8E53))),
                listOf(Color(0xFF8E24AA), Color(0xFFFFEB3B), Color(0xFF00E5FF), Color(0xFF8E24AA)),
                Color(0xFFFFF176),
            )
            "sleep_moon" -> Triple(
                Brush.verticalGradient(listOf(Color(0xFF8C9EFF), Color(0xFF536DFE), Color(0xFF3F51B5))),
                listOf(Color(0xFFE040FB), Color(0xFF00E5FF), Color(0xFFFFEB3B), Color(0xFFE040FB)),
                Color(0xFFFFE082),
            )
            "brain_glow" -> Triple(
                Brush.verticalGradient(listOf(Color(0xFF1E0034), Color(0xFF3A006F), Color(0xFF120024))),
                listOf(Color(0xFFFF5252), Color(0xFFFFD700), Color(0xFFFF5252)),
                Color(0xFFFFF176),
            )
            "party_confetti" -> Triple(
                Brush.verticalGradient(listOf(Color(0xFFEAA200), Color(0xFFFFD54F), Color(0xFFFBC02D))),
                listOf(Color(0xFF00E5FF), Color(0xFFE040FB), Color(0xFFFF5252), Color(0xFF00E5FF)),
                Color(0xFF3E2723),
            )
            "zen_lotus" -> Triple(
                Brush.verticalGradient(listOf(Color(0xFF00BFA5), Color(0xFF1DE9B6), Color(0xFF004D40))),
                listOf(Color(0xFFE040FB), Color(0xFFFFEB3B), Color(0xFF00E5FF), Color(0xFFE040FB)),
                Color(0xFFE0F2F1),
            )
            "storm_cloud" -> Triple(
                Brush.verticalGradient(listOf(Color(0xFF202030), Color(0xFF11111E), Color(0xFF0A0A0E))),
                listOf(Color(0xFF00E5FF), Color(0xFFE040FB), Color(0xFF00E5FF)),
                Color(0xFF81D4FA),
            )
            else -> Triple(
                Brush.verticalGradient(listOf(Color(0xFF121212), Color(0xFF282828))),
                listOf(Color(0xFF00E5FF), Color(0xFFE040FB), Color(0xFF00E5FF)),
                Color.White,
            )
        }

        drawRect(brush = bgBrush)

        val numBlobPoints = 72
        val radStep = (2 * PI) / numBlobPoints

        val outerBlobPath = Path().apply {
            for (i in 0 until numBlobPoints) {
                val angle = i * radStep
                val displacement = sin(angle * 4 + (rotationState * PI / 180f)) * 42f * pulse +
                    cos(angle * 7 - (rotationState * PI / 90f)) * 24f
                val r = baseRadius * 1.05f + displacement
                val x = (centerX + cos(angle) * r).toFloat()
                val y = (centerY + sin(angle) * r).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = outerBlobPath,
            brush = Brush.sweepGradient(colors = haloColors, center = Offset(centerX, centerY)),
            alpha = 0.55f,
        )

        val innerBlobPath = Path().apply {
            for (i in 0 until numBlobPoints) {
                val angle = i * radStep
                val displacement = cos(angle * 5 - (rotationState * PI / 180f)) * 32f * pulse +
                    sin(angle * 8 + (rotationState * PI / 120f)) * 18f
                val r = baseRadius * 0.9f + displacement
                val x = (centerX + cos(angle) * r).toFloat()
                val y = (centerY + sin(angle) * r).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = innerBlobPath,
            brush = Brush.sweepGradient(colors = haloColors.asReversed(), center = Offset(centerX, centerY)),
            alpha = 0.7f,
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = baseRadius * 0.84f,
            style = Stroke(width = 2.5f),
        )

        val months = listOf("DEC", "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV")

        drawIntoCanvas { canvas ->
            val tickPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.argb(160, 255, 255, 255)
                strokeWidth = 3f
                style = android.graphics.Paint.Style.STROKE
            }

            val textPaint = android.graphics.Paint().apply {
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
            }

            for (i in 0 until 12) {
                val monthName = months[i]
                val angle = -PI / 2 + i * (2 * PI / 12)

                val tickStart = baseRadius * 0.81f
                val tickEnd = baseRadius * 0.87f
                val tsX = centerX + cos(angle) * tickStart
                val tsY = centerY + sin(angle) * tickStart
                val teX = centerX + cos(angle) * tickEnd
                val teY = centerY + sin(angle) * tickEnd

                canvas.nativeCanvas.drawLine(tsX.toFloat(), tsY.toFloat(), teX.toFloat(), teY.toFloat(), tickPaint)

                val textDistance = baseRadius * 0.70f
                val tX = centerX + cos(angle) * textDistance
                val tY = centerY + sin(angle) * textDistance

                if (monthName == highlightMonth) {
                    val highlightBackglow = android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(140, 255, 255, 255)
                        isAntiAlias = true
                    }
                    canvas.nativeCanvas.drawCircle(tX.toFloat(), tY.toFloat(), 34f, highlightBackglow)
                    textPaint.color = android.graphics.Color.BLACK
                    textPaint.textSize = 24f
                } else {
                    textPaint.color = android.graphics.Color.argb(150, 255, 255, 255)
                    textPaint.textSize = 21f
                }

                val baselineY = tY + 8f
                canvas.nativeCanvas.drawText(monthName, tX.toFloat(), baselineY.toFloat(), textPaint)
            }
        }

        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = baseRadius * 0.56f,
            style = Stroke(width = 3.5f),
        )

        if (isAnalyzing) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(centerX, centerY),
                    radius = baseRadius * 0.54f * pulse,
                ),
            )
        }

        val innerCirclePath = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    centerX - baseRadius * 0.54f,
                    centerY - baseRadius * 0.54f,
                    centerX + baseRadius * 0.54f,
                    centerY + baseRadius * 0.54f,
                ),
            )
        }

        clipPath(innerCirclePath) {
            drawRect(color = Color(0xFFFFFDE7))

            if (imageBitmap != null) {
                val dstSizePx = (baseRadius * 1.08f).toInt()
                drawImage(
                    image = imageBitmap,
                    dstOffset = androidx.compose.ui.unit.IntOffset(
                        (centerX - baseRadius * 0.54f).toInt(),
                        (centerY - baseRadius * 0.54f).toInt(),
                    ),
                    dstSize = androidx.compose.ui.unit.IntSize(dstSizePx, dstSizePx),
                )
            } else {
                scale(scale = baseRadius / 340f, pivot = Offset(centerX, centerY)) {
                    translate(top = floatOffset * 0.4f) {
                        when (vibe) {
                            "rocket" -> {
                                val firePath = Path().apply {
                                    moveTo(centerX - 40f, centerY + 80f)
                                    quadraticTo(centerX, centerY + 240f, centerX - 60f, centerY + 180f)
                                    quadraticTo(centerX, centerY + 300f, centerX + 20f, centerY + 200f)
                                    quadraticTo(centerX, centerY + 220f, centerX + 40f, centerY + 80f)
                                    close()
                                }
                                drawPath(
                                    path = firePath,
                                    brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF5722), Color(0x00FF5722))),
                                )

                                val bodyPath = Path().apply {
                                    moveTo(centerX, centerY - 150f)
                                    cubicTo(centerX - 50f, centerY - 50f, centerX - 50f, centerY + 80f, centerX - 40f, centerY + 80f)
                                    lineTo(centerX + 40f, centerY + 80f)
                                    cubicTo(centerX + 50f, centerY + 80f, centerX + 50f, centerY - 50f, centerX, centerY - 150f)
                                    close()
                                }
                                drawPath(
                                    path = bodyPath,
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFFFFF176), Color(0xFFFBC02D)),
                                        center = Offset(centerX, centerY),
                                        radius = 180f,
                                    ),
                                )

                                val nosePath = Path().apply {
                                    moveTo(centerX, centerY - 150f)
                                    cubicTo(centerX - 25f, centerY - 100f, centerX - 35f, centerY - 60f, centerX - 37f, centerY - 60f)
                                    lineTo(centerX + 37f, centerY - 60f)
                                    cubicTo(centerX + 35f, centerY - 100f, centerX + 25f, centerY - 100f, centerX, centerY - 150f)
                                    close()
                                }
                                drawPath(path = nosePath, color = Color(0xFFE65100))

                                val leftFin = Path().apply {
                                    moveTo(centerX - 45f, centerY + 20f)
                                    lineTo(centerX - 90f, centerY + 90f)
                                    lineTo(centerX - 42f, centerY + 80f)
                                    close()
                                }
                                drawPath(path = leftFin, color = Color(0xFFE65100))

                                val rightFin = Path().apply {
                                    moveTo(centerX + 45f, centerY + 20f)
                                    lineTo(centerX + 90f, centerY + 90f)
                                    lineTo(centerX + 42f, centerY + 80f)
                                    close()
                                }
                                drawPath(path = rightFin, color = Color(0xFFE65100))

                                drawCircle(Color(0xFFE0F7FA), 25f, Offset(centerX, centerY - 10f))
                                drawCircle(Color(0xFF00ACC1), 25f, Offset(centerX, centerY - 10f), style = Stroke(width = 6f))
                            }
                            "sleep_moon" -> {
                                val moonPath = Path().apply {
                                    moveTo(centerX - 30f, centerY - 130f)
                                    cubicTo(centerX + 120f, centerY - 120f, centerX + 120f, centerY + 120f, centerX - 30f, centerY + 130f)
                                    cubicTo(centerX + 40f, centerY + 70f, centerX + 40f, centerY - 70f, centerX - 30f, centerY - 130f)
                                    close()
                                }
                                drawPath(
                                    path = moonPath,
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFFEB3B), Color(0xFFFF9800)),
                                        start = Offset(centerX, centerY - 100f),
                                        end = Offset(centerX, centerY + 100f),
                                    ),
                                )

                                val eyePath = Path().apply {
                                    moveTo(centerX + 45f, centerY - 15f)
                                    quadraticTo(centerX + 55f, centerY, centerX + 65f, centerY - 15f)
                                }
                                drawPath(path = eyePath, color = Color(0xFF5D4037), style = Stroke(width = 4f))

                                drawLine(Color(0xFF5D4037), Offset(centerX + 55f, centerY - 5f), Offset(centerX + 53f, centerY + 2f), strokeWidth = 4f)
                                drawLine(Color(0xFF5D4037), Offset(centerX + 62f, centerY - 10f), Offset(centerX + 66f, centerY - 3f), strokeWidth = 4f)

                                val cloudPath = Path().apply {
                                    moveTo(centerX - 120f, centerY + 110f)
                                    cubicTo(centerX - 150f, centerY + 50f, centerX - 70f, centerY + 20f, centerX - 40f, centerY + 60f)
                                    cubicTo(centerX, centerY + 10f, centerX + 100f, centerY + 10f, centerX + 120f, centerY + 70f)
                                    cubicTo(centerX + 180f, centerY + 80f, centerX + 150f, centerY + 150f, centerX - 120f, centerY + 150f)
                                    close()
                                }
                                drawPath(path = cloudPath, brush = Brush.verticalGradient(listOf(Color(0xE6ECEFF1), Color(0xCCCFD8DC))))
                            }
                            "brain_glow" -> {
                                val leftBracketPath = Path().apply {
                                    moveTo(centerX - 110f, centerY - 70f)
                                    quadraticTo(centerX - 150f, centerY - 70f, centerX - 150f, centerY - 30f)
                                    quadraticTo(centerX - 150f, centerY, centerX - 170f, centerY)
                                    quadraticTo(centerX - 150f, centerY, centerX - 150f, centerY + 30f)
                                    quadraticTo(centerX - 150f, centerY + 70f, centerX - 110f, centerY + 70f)
                                }
                                drawPath(leftBracketPath, Color(0xFF00E5FF), style = Stroke(width = 6f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

                                val rightBracketPath = Path().apply {
                                    moveTo(centerX + 110f, centerY - 70f)
                                    quadraticTo(centerX + 150f, centerY - 70f, centerX + 150f, centerY - 30f)
                                    quadraticTo(centerX + 150f, centerY, centerX + 170f, centerY)
                                    quadraticTo(centerX + 150f, centerY, centerX + 150f, centerY + 30f)
                                    quadraticTo(centerX + 150f, centerY + 70f, centerX + 110f, centerY + 70f)
                                }
                                drawPath(rightBracketPath, Color(0xFF00E5FF), style = Stroke(width = 6f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

                                drawCircle(
                                    brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFD54F))),
                                    radius = 70f,
                                    center = Offset(centerX, centerY),
                                )

                                val baseRect = Path().apply {
                                    val cy = centerY + 45f
                                    moveTo(centerX - 25f, cy)
                                    lineTo(centerX + 25f, cy)
                                    lineTo(centerX + 18f, cy + 22f)
                                    lineTo(centerX - 18f, cy + 22f)
                                    close()
                                }
                                drawPath(baseRect, Color(0xFF90A4AE))
                                drawCircle(Color(0xFF37474F), 9f, Offset(centerX, centerY + 76f))
                            }
                            "party_confetti" -> {
                                for (j in 0..11) {
                                    val angle = (j * 2 * PI / 12).toFloat()
                                    val distStart = 50f
                                    val distEnd = 140f
                                    val sX = centerX + cos(angle) * distStart
                                    val sY = centerY + sin(angle) * distStart
                                    val eX = centerX + cos(angle) * distEnd
                                    val eY = centerY + sin(angle) * distEnd

                                    val color = when (j % 3) {
                                        0 -> Color(0xFFFFE082)
                                        1 -> Color(0xFF81D4FA)
                                        else -> Color(0xFFF48FB1)
                                    }
                                    drawLine(color, Offset(sX, sY), Offset(eX, eY), strokeWidth = 5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                }

                                val starPath = Path().apply {
                                    val numPoints = 5
                                    val outerRadius = 80f
                                    val innerRadius = 35f
                                    var angle = -PI / 2
                                    val angleStep = PI / numPoints

                                    moveTo(
                                        (centerX + cos(angle) * outerRadius).toFloat(),
                                        (centerY + sin(angle) * outerRadius).toFloat(),
                                    )
                                    for (k in 0 until numPoints * 2) {
                                        angle += angleStep
                                        val r = if (k % 2 == 0) innerRadius else outerRadius
                                        lineTo(
                                            (centerX + cos(angle) * r).toFloat(),
                                            (centerY + sin(angle) * r).toFloat(),
                                        )
                                    }
                                    close()
                                }
                                drawPath(
                                    path = starPath,
                                    brush = Brush.radialGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300))),
                                )

                                drawCircle(Color(0xFF3E2723), 7f, Offset(centerX - 20f, centerY - 10f))
                                drawCircle(Color(0xFF3E2723), 7f, Offset(centerX + 20f, centerY - 10f))

                                val mouthPath = Path().apply {
                                    moveTo(centerX - 15f, centerY + 12f)
                                    quadraticTo(centerX, centerY + 32f, centerX + 15f, centerY + 12f)
                                }
                                drawPath(mouthPath, Color(0xFF3E2723), style = Stroke(width = 4f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                            }
                            "zen_lotus" -> {
                                val ly = centerY + 30f
                                val backPetal = Path().apply {
                                    moveTo(centerX, ly - 100f)
                                    quadraticTo(centerX - 70f, ly, centerX, ly + 15f)
                                    quadraticTo(centerX + 70f, ly, centerX, ly - 100f)
                                }
                                drawPath(backPetal, Color(0xFFF48FB1))

                                val leftPetal = Path().apply {
                                    moveTo(centerX - 15f, ly)
                                    cubicTo(centerX - 100f, ly - 50f, centerX - 80f, ly + 25f, centerX - 15f, ly + 15f)
                                }
                                drawPath(leftPetal, Color(0xFFEC407A))

                                val rightPetal = Path().apply {
                                    moveTo(centerX + 15f, ly)
                                    cubicTo(centerX + 100f, ly - 50f, centerX + 80f, ly + 25f, centerX + 15f, ly + 15f)
                                }
                                drawPath(rightPetal, Color(0xFFEC407A))

                                drawCircle(Color(0xFFFFD54F), 20f, Offset(centerX, ly - 10f))
                            }
                            else -> {
                                for (j in 1..6) {
                                    val rx = centerX + sin(j * 1.5) * 80f
                                    val ry = centerY + 30f + ((floatOffset * 2.5f + j * 30f) % 90f)
                                    drawLine(
                                        color = Color(0x994FC3F7),
                                        start = Offset(rx.toFloat(), ry),
                                        end = Offset(rx.toFloat(), ry + 20f),
                                        strokeWidth = 3f,
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    )
                                }

                                val cloudPath = Path().apply {
                                    moveTo(centerX - 100f, centerY - 10f)
                                    cubicTo(centerX - 130f, centerY - 60f, centerX - 60f, centerY - 90f, centerX - 30f, centerY - 50f)
                                    cubicTo(centerX, centerY - 100f, centerX + 70f, centerY - 90f, centerX + 80f, centerY - 40f)
                                    cubicTo(centerX + 120f, centerY - 30f, centerX + 110f, centerY + 30f, centerX - 100f, centerY + 20f)
                                    close()
                                }
                                drawPath(cloudPath, Brush.verticalGradient(listOf(Color(0xFF90A4AE), Color(0xFF546E7A))))

                                val boltPath = Path().apply {
                                    moveTo(centerX - 5f, centerY + 10f)
                                    lineTo(centerX - 35f, centerY + 60f)
                                    lineTo(centerX - 10f, centerY + 60f)
                                    lineTo(centerX - 25f, centerY + 110f)
                                    lineTo(centerX + 15f, centerY + 50f)
                                    lineTo(centerX - 5f, centerY + 50f)
                                    close()
                                }
                                drawPath(boltPath, Color(0xFFFFEE58))
                            }
                        }
                    }
                }
            }
        }
    }
}
