package com.base.feature.reflect.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.base.core.designsystem.RefreshIcon
import com.base.core.designsystem.RiverbloomColors
import com.base.core.designsystem.RiverbloomShapes
import com.base.core.designsystem.RiverbloomType
import com.base.core.designsystem.SectionEyebrow
import com.base.core.designsystem.WaveBadge
import com.base.feature.reflect.ReflectConstants
import com.base.feature.reflect.ReflectStrings
import com.base.feature.reflect.ui.components.FooterNote
import com.base.feature.reflect.ui.components.InsightCard
import com.base.feature.reflect.ui.components.StatTile
import com.base.model.domain.model.DayReflection

/**
 * Stateless "Your day, reflected" screen. Renders the stat row and the reflection cards from
 * [reflection]; [onReflectAgain] re-runs the analysis and [onSeeTrends] opens Stats.
 */
@Composable
fun InsightsScreen(
    reflection: DayReflection,
    useOnDeviceAi: Boolean,
    onReflectAgain: () -> Unit,
    onSeeTrends: () -> Unit,
    onOpenStories: () -> Unit,
    onToggleAi: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier
            .fillMaxSize()
            .background(RiverbloomColors.WarmOffWhite)
            .systemBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 24.dp, end = 24.dp, top = 26.dp, bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(ReflectConstants.sectionGap),
    ) {
        item { Header(reflection, onReflectAgain) }
        item { StatRow(reflection) }
        item {
            Text(
                text = ReflectStrings.STORY_HIGHLIGHTS,
                style = RiverbloomType.textButton,
                color = RiverbloomColors.WarmOffWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RiverbloomShapes.pill)
                    .background(RiverbloomColors.DeepTeal)
                    .clickable(onClick = onOpenStories)
                    .padding(vertical = 14.dp),
            )
        }
        if (reflection.insights.isEmpty()) {
            item { EmptyInsights(useOnDeviceAi = useOnDeviceAi) }
        } else {
            itemsIndexed(reflection.insights) { index, insight ->
                InsightCard(
                    insight = insight,
                    background = if (index % 2 == 1) RiverbloomColors.SageMist else RiverbloomColors.Surface,
                )
            }
        }
        item {
            Text(
                text = ReflectStrings.SEE_TRENDS,
                style = RiverbloomType.textButton,
                color = RiverbloomColors.DeepTeal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RiverbloomShapes.pill)
                    .clickable(onClick = onSeeTrends)
                    .padding(vertical = 12.dp),
            )
        }
        item { AiToggleRow(useOnDeviceAi = useOnDeviceAi, onToggle = onToggleAi) }
        item { FooterNote(ReflectStrings.INSIGHTS_FOOTER) }
    }
}

@Composable
private fun EmptyInsights(useOnDeviceAi: Boolean) {
    val title = if (useOnDeviceAi) ReflectStrings.EMPTY_UNAVAILABLE_TITLE else ReflectStrings.EMPTY_OFF_TITLE
    val body = if (useOnDeviceAi) ReflectStrings.EMPTY_UNAVAILABLE_BODY else ReflectStrings.EMPTY_OFF_BODY
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RiverbloomShapes.card)
            .background(RiverbloomColors.Surface)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = title, style = RiverbloomType.cardTitle, color = RiverbloomColors.DeepTeal)
        Text(text = body, style = RiverbloomType.cardBody, color = RiverbloomColors.InkFaint)
    }
}

@Composable
private fun AiToggleRow(useOnDeviceAi: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RiverbloomShapes.card)
            .background(RiverbloomColors.SageMist)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = ReflectStrings.AI_TOGGLE_LABEL,
                style = RiverbloomType.cardTitle,
                color = RiverbloomColors.DeepTeal,
            )
            Text(
                text = if (useOnDeviceAi) ReflectStrings.AI_TOGGLE_ON_HINT else ReflectStrings.AI_TOGGLE_OFF_HINT,
                style = RiverbloomType.caption,
                color = RiverbloomColors.InkFaint,
            )
        }
        Switch(
            checked = useOnDeviceAi,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = RiverbloomColors.WarmOffWhite,
                checkedTrackColor = RiverbloomColors.DeepTeal,
                uncheckedThumbColor = RiverbloomColors.WarmOffWhite,
                uncheckedTrackColor = RiverbloomColors.Outline,
            ),
        )
    }
}

@Composable
private fun Header(reflection: DayReflection, onReflectAgain: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column {
            WaveBadge(size = ReflectConstants.headerBadgeSize)
            SectionEyebrow(
                text = reflection.dateLabel,
                color = RiverbloomColors.InkFaint,
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
            )
            Text(
                text = ReflectStrings.INSIGHTS_TITLE,
                style = RiverbloomType.headerTitle,
                color = RiverbloomColors.DeepTeal,
            )
        }
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(RiverbloomColors.SageMist)
                .clickable(onClick = onReflectAgain)
                .semantics { contentDescription = ReflectStrings.REFLECT_AGAIN_DESC },
            contentAlignment = Alignment.Center,
        ) {
            RefreshIcon(Modifier.size(19.dp), tint = RiverbloomColors.DeepTeal)
        }
    }
}

@Composable
private fun StatRow(reflection: DayReflection) {
    val topApp = reflection.topApp
    Row(horizontalArrangement = Arrangement.spacedBy(ReflectConstants.statTileGap)) {
        StatTile(
            value = reflection.screenTime,
            label = ReflectStrings.STAT_SCREEN_TIME,
            background = RiverbloomColors.DeepTeal,
            valueColor = RiverbloomColors.WarmOffWhite,
            labelColor = RiverbloomColors.SoftSage,
            modifier = Modifier.weight(1f),
        )
        StatTile(
            value = reflection.unlocks.toString(),
            label = ReflectStrings.STAT_UNLOCKS,
            background = RiverbloomColors.SoftSage,
            valueColor = RiverbloomColors.DeepTealDark,
            labelColor = RiverbloomColors.SageStatInk,
            modifier = Modifier.weight(1f),
        )
        StatTile(
            value = if (topApp != null) formatMinutes(topApp.totalMinutes) else "—",
            label = if (topApp != null) "${topApp.appName} · ${ReflectStrings.STAT_TOP_APP_SUFFIX}" else ReflectStrings.STAT_TOP_APP_SUFFIX,
            background = RiverbloomColors.Surface,
            valueColor = RiverbloomColors.DeepTeal,
            labelColor = RiverbloomColors.InkFaint,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun formatMinutes(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}
