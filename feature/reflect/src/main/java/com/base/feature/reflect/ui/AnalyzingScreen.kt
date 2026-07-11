package com.base.feature.reflect.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.base.core.designsystem.RiverbloomColors
import com.base.core.designsystem.RiverbloomType
import com.base.core.designsystem.RiverbloomWave
import com.base.feature.reflect.ReflectStrings
import kotlinx.coroutines.delay

private const val RIPPLE_MS = 3600

/**
 * Stateless full-bleed "reading your day" screen. Concentric ripples pulse from a breathing
 * core while the italic status line rotates. Purely visual — the ViewModel advances to Insights
 * when analysis completes (respecting the minimum dwell).
 */
@Composable
fun AnalyzingScreen(modifier: Modifier = Modifier, streamedChars: Int = 0) {
    val transition = rememberInfiniteTransition(label = "analyzing")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(RIPPLE_MS, easing = LinearEasing)),
        label = "ripple",
    )
    val breathe by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(RIPPLE_MS / 2, easing = LinearEasing), RepeatMode.Reverse),
        label = "breathe",
    )

    Box(
        modifier
            .fillMaxSize()
            .background(RiverbloomColors.DeepTeal)
            .systemBarsPadding(),
    ) {
        RippleField(
            progress = progress,
            breathe = breathe,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 120.dp)
                .size(240.dp),
        )

        StatusColumn(
            streamedChars = streamedChars,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 96.dp),
        )
    }
}

@Composable
private fun RippleField(progress: Float, breathe: Float, modifier: Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val baseR = size.minDimension * 0.46f

        // Three expanding rings, staggered by a third of the cycle.
        val ringColors = listOf(
            RiverbloomColors.SoftSage.copy(alpha = 0.55f),
            RiverbloomColors.SoftSage.copy(alpha = 0.45f),
            RiverbloomColors.WarmOffWhite.copy(alpha = 0.35f),
        )
        ringColors.forEachIndexed { i, color ->
            val phase = (progress + i / 3f) % 1f
            val radius = baseR * (0.28f + phase * 0.72f)
            val alpha = (1f - phase).coerceIn(0f, 1f)
            drawCircle(
                color = color.copy(alpha = color.alpha * alpha),
                radius = radius,
                center = center,
                style = Stroke(width = size.minDimension * 0.006f),
            )
        }

        // Soft radial glow behind the core.
        drawCircle(
            color = RiverbloomColors.SoftSage.copy(alpha = 0.18f),
            radius = baseR * 0.32f * breathe,
            center = center,
        )
        // Sage core disc.
        drawCircle(
            color = RiverbloomColors.SoftSage.copy(alpha = 0.9f),
            radius = baseR * 0.16f * breathe,
            center = center,
        )
        // Coral heart.
        drawCircle(
            color = RiverbloomColors.MutedCoral,
            radius = size.minDimension * 0.014f * breathe,
            center = center,
        )
    }
}

@Composable
private fun StatusColumn(streamedChars: Int, modifier: Modifier = Modifier) {
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            index = (index + 1) % ReflectStrings.ANALYZING_LINES.size
        }
    }

    // Once the model starts streaming, show a steady "writing" line with a live word count;
    // before then, cycle the ambient status lines.
    val streaming = streamedChars > 0
    val words = streamedChars / CHARS_PER_WORD

    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(
            Modifier.size(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            RiverbloomWave(Modifier.size(22.dp))
        }
        Crossfade(targetState = if (streaming) -1 else index, label = "status") { i ->
            androidx.compose.material3.Text(
                text = if (i == -1) ReflectStrings.ANALYZING_WRITING else ReflectStrings.ANALYZING_LINES[i],
                style = RiverbloomType.statusLine,
                color = RiverbloomColors.WarmOffWhite,
                textAlign = TextAlign.Center,
            )
        }
        androidx.compose.material3.Text(
            text = if (streaming && words > 0) {
                "$words ${ReflectStrings.ANALYZING_WORDS_SUFFIX}"
            } else {
                ReflectStrings.ANALYZING_CAPTION.uppercase()
            },
            style = RiverbloomType.eyebrow,
            color = RiverbloomColors.WarmOffWhite.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
        )
    }
}

/** Rough characters-per-word, to turn the streamed char count into a friendly word count. */
private const val CHARS_PER_WORD = 6
