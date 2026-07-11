package com.base.feature.stories.ui

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.base.feature.stories.StoriesConstants
import com.base.feature.stories.StoriesLoadStatus
import com.base.feature.stories.StoriesState
import com.base.feature.stories.StoriesStrings
import com.base.feature.stories.navigation.StoriesIntent
import com.base.model.domain.model.UsageStory

/**
 * Stateless Story Highlights reel. A full-bleed [ProceduralBananaArt] backdrop with tap-to-
 * navigate zones, segmented progress at the top, and the day's AI headline + real usage stats
 * over a scrim at the bottom. All events flow up through [onIntent].
 */
@Composable
fun StoriesScreen(
    state: StoriesState,
    onIntent: (StoriesIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(Color(0xFF0A0A0E))) {
        when (state.loadStatus) {
            StoriesLoadStatus.Loading -> CenterStatus { CircularProgressIndicator(color = Color.White) }
            is StoriesLoadStatus.Error -> ErrorState(
                message = (state.loadStatus as StoriesLoadStatus.Error).message,
                onRetry = { onIntent(StoriesIntent.Retry) },
                onClose = { onIntent(StoriesIntent.Close) },
            )
            StoriesLoadStatus.Ready -> {
                val story = state.current
                if (story == null) {
                    ErrorState(message = StoriesStrings.EMPTY, onRetry = null, onClose = { onIntent(StoriesIntent.Close) })
                } else {
                    Reel(state = state, story = story, onIntent = onIntent)
                }
            }
        }
    }
}

@Composable
private fun Reel(
    state: StoriesState,
    story: UsageStory,
    onIntent: (StoriesIntent) -> Unit,
) {
    val imageBitmap = rememberStoryImage(story.imageBase64)

    Box(Modifier.fillMaxSize()) {
        // 1. Full-bleed animated art (its own gradient fills the whole screen).
        ProceduralBananaArt(
            vibe = story.vibe,
            dateString = story.dateString,
            imageBitmap = imageBitmap,
            isAnalyzing = state.isGeneratingCurrent,
            modifier = Modifier.fillMaxSize(),
        )

        // 2. Tap zones: left third → previous, right → next.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(state.currentIndex, state.stories.size) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width * 0.33f) onIntent(StoriesIntent.Previous)
                        else onIntent(StoriesIntent.Next)
                    }
                },
        )

        // 3. Bottom scrim + day narrative and stats.
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.82f)),
                    ),
                )
                .systemBarsPadding()
                .padding(horizontal = StoriesConstants.screenPadding, vertical = 22.dp),
        ) {
            Text(
                text = story.dayLabel.uppercase(),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = story.headline ?: if (state.isGeneratingCurrent) StoriesStrings.ANALYZING else defaultHeadline(story),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp,
            )
            Spacer(Modifier.height(StoriesConstants.headlineTopGap))
            StatRow(story)
            Spacer(Modifier.height(16.dp))
            Text(
                text = StoriesStrings.ATTRIBUTION,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 4. Top overlay: progress segments + close, drawn last so their taps win.
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            ProgressSegments(
                count = state.stories.size,
                currentIndex = state.currentIndex,
                onSelect = { onIntent(StoriesIntent.Select(it)) },
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = StoriesStrings.TITLE,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "✕",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onIntent(StoriesIntent.Close) }
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun ProgressSegments(count: Int, currentIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StoriesConstants.progressBarGap),
    ) {
        repeat(count) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(StoriesConstants.progressBarHeight)
                    .clip(RoundedCornerShape(50))
                    .background(if (i <= currentIndex) Color.White else Color.White.copy(alpha = 0.3f))
                    .clickable { onSelect(i) },
            )
        }
    }
}

@Composable
private fun StatRow(story: UsageStory) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StoriesConstants.statGap),
    ) {
        Stat(StoriesStrings.STAT_SCREEN, formatMinutes(story.screenTimeMinutes), Modifier.weight(1f))
        Stat(StoriesStrings.STAT_UNLOCKS, story.unlockCount.toString(), Modifier.weight(1f))
        Stat(StoriesStrings.STAT_OPENS, story.appOpens.toString(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StoriesConstants.statGap),
    ) {
        Stat("${StoriesStrings.STAT_TOP} · ${story.topApp}", formatMinutes(story.topAppMinutes), Modifier.weight(1f))
        if (story.lateNightMinutes > 0) {
            Stat(StoriesStrings.STAT_LATE_NIGHT, formatMinutes(story.lateNightMinutes), Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun CenterStatus(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun ErrorState(message: String, onRetry: (() -> Unit)?, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().systemBarsPadding()) {
        Text(
            text = "✕",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .clip(CircleShape)
                .clickable { onClose() }
                .padding(8.dp),
        )
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = message,
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )
            if (onRetry != null) {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = StoriesStrings.RETRY,
                    color = Color(0xFF0A0A0E),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable { onRetry() }
                        .padding(horizontal = 28.dp, vertical = 12.dp),
                )
            }
        }
    }
}

/** Decodes the cached base64 PNG into an [ImageBitmap], or null if absent/undecodable. */
@Composable
private fun rememberStoryImage(base64: String?): ImageBitmap? = remember(base64) {
    if (base64.isNullOrBlank()) return@remember null
    runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

private fun defaultHeadline(story: UsageStory): String =
    "${formatMinutes(story.screenTimeMinutes)} of screen time across ${story.appOpens} app opens."

private fun formatMinutes(minutes: Int): String {
    if (minutes <= 0) return "0m"
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}
