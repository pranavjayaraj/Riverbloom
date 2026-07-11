package com.base.feature.insights.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.base.core.designsystem.RbClockIcon
import com.base.core.designsystem.RiverbloomColors
import com.base.core.designsystem.RiverbloomType
import com.base.core.designsystem.SectionEyebrow
import com.base.core.designsystem.TrendingUpIcon
import com.base.core.designsystem.WaveBadge
import com.base.feature.insights.InsightsConstants
import com.base.feature.insights.InsightsState
import com.base.feature.insights.InsightsStrings
import com.base.feature.insights.ui.components.SegmentedToggle
import com.base.feature.insights.ui.components.SignalCard
import com.base.feature.insights.ui.components.TrendCard
import com.base.model.domain.model.TrendPeriod

/**
 * 
 * Stateless "Gently downstream" screen. Renders the live period toggle, the hero trend card,
 * and the improving / room-to-grow signals from [state]. Events flow up through [onPeriod].
 */
@Composable
fun InsightsScreen(
    state: InsightsState,
    onPeriod: (TrendPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier
            .fillMaxSize()
            .background(RiverbloomColors.WarmOffWhite)
            .systemBarsPadding(),
        contentPadding = PaddingValues(
            start = InsightsConstants.screenPaddingH,
            end = InsightsConstants.screenPaddingH,
            top = 26.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(InsightsConstants.sectionGap),
    ) {
        item { Header() }
        
        item { SegmentedToggle(selected = state.period, onSelect = onPeriod) }

        val trend = state.trend
        if (trend != null) {
            item { TrendCard(trend) }
            if (trend.improving.isNotBlank()) {
                item {
                    SignalCard(
                        label = InsightsStrings.IMPROVING,
                        labelColor = RiverbloomColors.DeepTeal,
                        iconBackground = RiverbloomColors.SoftSage,
                        background = RiverbloomColors.SageMist,
                        body = trend.improving,
                        icon = { TrendingUpIcon(Modifier.size(16.dp), tint = RiverbloomColors.DeepTealDark) },
                    )
                }
            }
            if (trend.roomToGrow.isNotBlank()) {
                item {
                    SignalCard(
                        label = InsightsStrings.ROOM_TO_GROW,
                        labelColor = RiverbloomColors.CoralText,
                        iconBackground = RiverbloomColors.CoralWash,
                        background = RiverbloomColors.Surface,
                        body = trend.roomToGrow,
                        icon = { RbClockIcon(Modifier.size(16.dp), tint = RiverbloomColors.CoralText) },
                    )
                }
            }
        }

        item {
            Text(
                text = InsightsStrings.FOOTER,
                style = RiverbloomType.caption,
                color = RiverbloomColors.InkFaint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Header() {
    Column {
        WaveBadge(size = InsightsConstants.badgeSize)
        SectionEyebrow(
            text = InsightsStrings.EYEBROW,
            color = RiverbloomColors.InkFaint,
            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
        )
        Text(
            text = InsightsStrings.TITLE,
            style = RiverbloomType.headerTitle,
            color = RiverbloomColors.DeepTeal,
        )
    }
}
