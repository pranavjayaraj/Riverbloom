package com.base.feature.insights.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.base.core.designsystem.RiverbloomColors
import com.base.core.designsystem.RiverbloomShapes
import com.base.core.designsystem.RiverbloomType
import com.base.feature.insights.InsightsConstants
import com.base.model.domain.model.Trend
import com.base.model.domain.model.TrendBar
import com.base.model.domain.model.TrendPeriod

/** The live Week / Month / Year segmented toggle. */
@Composable
fun SegmentedToggle(
    selected: TrendPeriod,
    onSelect: (TrendPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RiverbloomShapes.toggleTrack)
            .background(RiverbloomColors.SageMist)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ToggleTab("Week", TrendPeriod.WEEK, selected, onSelect, Modifier.weight(1f))
        ToggleTab("Month", TrendPeriod.MONTH, selected, onSelect, Modifier.weight(1f))
        ToggleTab("Year", TrendPeriod.YEAR, selected, onSelect, Modifier.weight(1f))
    }
}

@Composable
private fun ToggleTab(
    label: String,
    period: TrendPeriod,
    selected: TrendPeriod,
    onSelect: (TrendPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val on = period == selected
    Box(
        modifier
            .height(38.dp)
            .clip(RiverbloomShapes.toggleThumb)
            .background(if (on) RiverbloomColors.DeepTeal else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onSelect(period) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (on) RiverbloomType.toggleOn else RiverbloomType.toggleOff,
            color = if (on) RiverbloomColors.WarmOffWhite else RiverbloomColors.InkFaint,
        )
    }
}

/** The hero trend card: headline + delta pill + animated bar chart + unit caption. */
@Composable
fun TrendCard(trend: Trend, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(InsightsConstants.cardRadius))
            .background(RiverbloomColors.DeepTeal)
            .padding(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(trend.headline, style = RiverbloomType.heroNumber, color = RiverbloomColors.WarmOffWhite)
                Text(
                    trend.headlineSub,
                    style = RiverbloomType.statSub,
                    color = RiverbloomColors.SoftSage,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    Modifier
                        .clip(RiverbloomShapes.pill)
                        .background(RiverbloomColors.SoftSage.copy(alpha = 0.22f))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                ) {
                    Text(trend.delta, style = RiverbloomType.deltaPill, color = RiverbloomColors.BarLight)
                }
                Text(
                    trend.deltaLabel,
                    style = RiverbloomType.statSub,
                    color = RiverbloomColors.WarmOffWhite.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
        }

        BarChart(trend.bars)

        Text(
            text = trend.unit.uppercase(),
            style = RiverbloomType.barLabel,
            color = RiverbloomColors.WarmOffWhite.copy(alpha = 0.55f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
    }
}

@Composable
private fun BarChart(bars: List<TrendBar>) {
    val barBrush = Brush.verticalGradient(listOf(RiverbloomColors.BarLight, RiverbloomColors.SoftSage))
    Row(
        Modifier
            .fillMaxWidth()
            .height(InsightsConstants.chartHeight),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        bars.forEach { bar ->
            val pct by animateFloatAsState(
                targetValue = bar.pct / 100f,
                animationSpec = tween(500),
                label = "bar-${bar.label}",
            )
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(
                    Modifier
                        .widthIn(max = InsightsConstants.barMaxWidth)
                        .fillMaxWidth()
                        .fillMaxHeight(pct.coerceIn(0.05f, 1f))
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                        .background(barBrush),
                )
                Text(
                    bar.label,
                    style = RiverbloomType.barLabel,
                    color = RiverbloomColors.WarmOffWhite.copy(alpha = 0.65f),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

/**
 * A "What's improving" / "Room to grow" signal card: an icon square, a tracked label, and the
 * body. [icon] is drawn by the caller so the two cards can use different glyphs and colors.
 */
@Composable
fun SignalCard(
    label: String,
    labelColor: Color,
    iconBackground: Color,
    background: Color,
    body: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(InsightsConstants.cardRadius))
            .background(background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) { icon() }
            Text(
                text = label.uppercase(),
                style = RiverbloomType.tag,
                color = labelColor,
                modifier = Modifier.padding(start = 9.dp),
            )
        }
        Text(body, style = RiverbloomType.cardBody, color = RiverbloomColors.InkSoft)
    }
}
